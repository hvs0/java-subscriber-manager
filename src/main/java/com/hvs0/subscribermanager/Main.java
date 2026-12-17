package com.hvs0.subscribermanager;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * Swing window for {@link SubscriberStore}. Data is saved to subscribers.csv in
 * the directory the program is started from.
 */
public class Main extends JFrame {

    private final JTextField nameField = new JTextField(14);
    private final JTextField planField = new JTextField(10);
    private final JTextField feeField = new JTextField(6);
    private final JLabel revenue = new JLabel();
    private final DefaultTableModel model =
            new DefaultTableModel(new Object[] {"ID", "Name", "Plan", "Monthly fee"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
    private final JTable table = new JTable(model);
    private final SubscriberStore store;

    public Main(SubscriberStore store) {
        super("Subscriber Manager");
        this.store = store;
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Name:"));
        form.add(nameField);
        form.add(new JLabel("Plan:"));
        form.add(planField);
        form.add(new JLabel("Fee:"));
        form.add(feeField);
        JButton add = new JButton("Add");
        add.addActionListener(e -> addSubscriber());
        JButton remove = new JButton("Remove selected");
        remove.addActionListener(e -> removeSelected());
        form.add(add);
        form.add(remove);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        root.add(form, BorderLayout.NORTH);
        root.add(new JScrollPane(table), BorderLayout.CENTER);
        root.add(revenue, BorderLayout.SOUTH);
        setContentPane(root);
        setSize(640, 400);
        setLocationRelativeTo(null);
        refresh();
    }

    private void addSubscriber() {
        try {
            store.add(nameField.getText().trim(), planField.getText().trim(),
                    Integer.parseInt(feeField.getText().trim()));
            nameField.setText("");
            planField.setText("");
            feeField.setText("");
            refresh();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "The fee must be a whole number.");
        } catch (IllegalArgumentException | IOException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void removeSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a subscriber first.");
            return;
        }
        int id = (Integer) model.getValueAt(table.convertRowIndexToModel(row), 0);
        try {
            store.remove(id);
            refresh();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void refresh() {
        model.setRowCount(0);
        List<SubscriberStore.Subscriber> all = store.all();
        for (SubscriberStore.Subscriber s : all) {
            model.addRow(new Object[] {s.id(), s.name(), s.plan(), s.monthlyFee()});
        }
        revenue.setText("Monthly revenue: " + store.monthlyRevenue());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                new Main(new SubscriberStore(Path.of("subscribers.csv"))).setVisible(true);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(null, "Could not open subscribers.csv: " + ex.getMessage());
            }
        });
    }
}
