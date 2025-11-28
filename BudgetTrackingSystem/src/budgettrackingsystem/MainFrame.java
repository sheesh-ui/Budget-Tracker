package budgettrackingsystem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.util.List;

public class MainFrame extends JFrame {

    private User user;
    private JTable table;
    private DefaultTableModel model;
    private JLabel lblIncome, lblExpense, lblBalance;

    public MainFrame(User user) {
        this.user = user;
        setTitle("Budget Tracker - " + user.getFullname());
        setSize(900, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        initComponents();
        loadData();
    }

    private void initComponents() {

        // ===== SUMMARY PANEL =====
        JPanel summaryPanel = new JPanel(new GridLayout(1, 3, 20, 0));

        lblIncome = new JLabel("Total Income: 0.00");
        lblExpense = new JLabel("Total Expenses: 0.00");
        lblBalance = new JLabel("Balance: 0.00");

        lblIncome.setFont(new Font("Arial", Font.BOLD, 14));
        lblExpense.setFont(new Font("Arial", Font.BOLD, 14));
        lblBalance.setFont(new Font("Arial", Font.BOLD, 14));

        summaryPanel.add(lblIncome);
        summaryPanel.add(lblExpense);
        summaryPanel.add(lblBalance);

        add(summaryPanel, BorderLayout.NORTH);

        // ===== TABLE =====
        model = new DefaultTableModel(new Object[]{"ID","Date","Category","Description","Amount","Type"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane sp = new JScrollPane(table);
        add(sp, BorderLayout.CENTER);

        // ===== BUTTON PANEL =====
        JPanel btnPanel = new JPanel();
        JButton btnAdd = new JButton("Add");
        JButton btnEdit = new JButton("Edit");
        JButton btnDelete = new JButton("Delete");
        JButton btnRefresh = new JButton("Refresh");

        btnPanel.add(btnAdd);
        btnPanel.add(btnEdit);
        btnPanel.add(btnDelete);
        btnPanel.add(btnRefresh);

        add(btnPanel, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> showAddDialog());
        btnEdit.addActionListener(e -> showEditDialog());
        btnDelete.addActionListener(e -> deleteSelected());
        btnRefresh.addActionListener(e -> loadData());
    }

    private void loadData() {
        try {
            List<Budget> list = BudgetDAO.getBudgetsForUser(user.getId());
            model.setRowCount(0);

            double totalIncome = 0;
            double totalExpense = 0;

            for (Budget b : list) {
                model.addRow(new Object[]{
                        b.getId(),
                        b.getDate(),
                        b.getCategory(),
                        b.getDescription(),
                        b.getAmount(),
                        b.getType()
                });

                // Auto-calculate totals
                if (b.getType().equalsIgnoreCase("Income")) {
                    totalIncome += b.getAmount();
                } else if (b.getType().equalsIgnoreCase("Expense")) {
                    totalExpense += b.getAmount();
                }
            }
            
            lblIncome.setText(String.format("Total Income: %.2f", totalIncome));
            lblExpense.setText(String.format("Total Expenses: %.2f", totalExpense));
            lblBalance.setText(String.format("Balance: %.2f", (totalIncome - totalExpense)));

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Failed to load data: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showAddDialog() {
        BudgetFormDialog dlg = new BudgetFormDialog(this, null, user.getId());
        dlg.setVisible(true);
        if (dlg.isSaved()) loadData();
    }

    private void showEditDialog() {
        int sel = table.getSelectedRow();
        if (sel == -1) {
            JOptionPane.showMessageDialog(this, "Select row to edit");
            return;
        }

        int id = (int) model.getValueAt(sel, 0);
        Date date = (Date) model.getValueAt(sel, 1);
        String cat = (String) model.getValueAt(sel, 2);
        String desc = (String) model.getValueAt(sel, 3);
        double amt = ((Number) model.getValueAt(sel, 4)).doubleValue();
        String type = (String) model.getValueAt(sel, 5);

        Budget b = new Budget(id, user.getId(), date, cat, desc, amt, type);
        BudgetFormDialog dlg = new BudgetFormDialog(this, b, user.getId());
        dlg.setVisible(true);

        if (dlg.isSaved()) loadData();
    }

    private void deleteSelected() {
        int sel = table.getSelectedRow();
        if (sel == -1) {
            JOptionPane.showMessageDialog(this, "Select row to delete");
            return;
        }

        int id = (int) model.getValueAt(sel, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete selected entry?", "Confirm", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                BudgetDAO.deleteBudget(id);
                loadData();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Delete failed: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}