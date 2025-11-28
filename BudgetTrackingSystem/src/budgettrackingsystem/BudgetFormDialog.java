package budgettrackingsystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.Date;
import java.time.LocalDate;

public class BudgetFormDialog extends JDialog {
    private boolean saved = false;
    private JTextField txtDate, txtCategory, txtDesc, txtAmount;
    private JComboBox<String> cbType;
    private final Budget editing;
    private int userId;

    public BudgetFormDialog(Frame owner, Budget editing, int userId) {
        super(owner, true);
        this.editing = editing;
        this.userId = userId;
        setTitle(editing == null ? "Add Budget" : "Edit Budget");
        setSize(400, 300);
        setLocationRelativeTo(owner);
        init();
    }

    private void init() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6,6,6,6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx=0; gbc.gridy=0; p.add(new JLabel("Date (yyyy-mm-dd):"), gbc);
        gbc.gridx=1; txtDate = new JTextField(15); p.add(txtDate, gbc);

        gbc.gridx=0; gbc.gridy=1; p.add(new JLabel("Category:"), gbc);
        gbc.gridx=1; txtCategory = new JTextField(15); p.add(txtCategory, gbc);

        gbc.gridx=0; gbc.gridy=2; p.add(new JLabel("Description:"), gbc);
        gbc.gridx=1; txtDesc = new JTextField(15); p.add(txtDesc, gbc);

        gbc.gridx=0; gbc.gridy=3; p.add(new JLabel("Amount:"), gbc);
        gbc.gridx=1; txtAmount = new JTextField(15); p.add(txtAmount, gbc);

        gbc.gridx=0; gbc.gridy=4; p.add(new JLabel("Type:"), gbc);
        gbc.gridx=1; cbType = new JComboBox<>(new String[]{"INCOME","EXPENSE"}); p.add(cbType, gbc);

        JButton btnSave = new JButton("Save");
        gbc.gridx=0; gbc.gridy=5; gbc.gridwidth=2; p.add(btnSave, gbc);

        btnSave.addActionListener(e -> onSave());

        if (editing != null) {
            txtDate.setText(editing.getDate().toString());
            txtCategory.setText(editing.getCategory());
            txtDesc.setText(editing.getDescription());
            txtAmount.setText(String.valueOf(editing.getAmount()));
            cbType.setSelectedItem(editing.getType());
        } else {
            txtDate.setText(LocalDate.now().toString());
        }

        add(p);
    }

    private void onSave() {
        try {
            Date date = Date.valueOf(txtDate.getText().trim());
            String cat = txtCategory.getText().trim();
            String desc = txtDesc.getText().trim();
            double amt = Double.parseDouble(txtAmount.getText().trim());
            String type = (String) cbType.getSelectedItem();

            if (editing == null) {
                Budget b = new Budget(0, userId, date, cat, desc, amt, type);
                BudgetDAO.addBudget(b);
            } else {
                Budget b = new Budget(editing.getId(), userId, date, cat, desc, amt, type);
                BudgetDAO.updateBudget(b);
            }
            saved = true;
            dispose();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isSaved() { return saved; }
}