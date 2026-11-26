package com.fintrack.ui.dialogs;

import com.fintrack.model.SavingsGoal;
import com.fintrack.ui.components.ModernButton;
import com.fintrack.ui.theme.AppTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.GroupLayout;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.plaf.DimensionUIResource;
import java.time.LocalDate;
import java.util.Optional;

public class GoalDepositDialog extends JDialog {
    private final JTextField nameField = new JTextField(18);
    private final JTextField targetField = new JTextField(18);
    private final JTextField initialField = new JTextField("0", 18);
    private SavingsGoal createdGoal;

    public GoalDepositDialog(JFrame owner) {
        super(owner, "Tambah Target Tabungan", true);
        setSize(400, 260);
        setLocationRelativeTo(owner);
        setResizable(false);
        getContentPane().setBackground(AppTheme.BG_CARD);

        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBackground(AppTheme.BG_CARD);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setBorder(BorderFactory.createEmptyBorder(18, 22, 10, 22));

        JLabel l1 = makeLabel("Nama Target");
        JLabel l2 = makeLabel("Target Dana (Rp)");
        JLabel l3 = makeLabel("Saldo Awal (Rp)");

        nameField.setFont(AppTheme.FONT_BODY);
        targetField.setFont(AppTheme.FONT_BODY);
        initialField.setFont(AppTheme.FONT_BODY);

        GroupLayout layout = new GroupLayout(form);
        form.setLayout(layout);
        layout.setAutoCreateGaps(true);
        layout.setAutoCreateContainerGaps(false);

        layout.setHorizontalGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addComponent(l1).addComponent(l2).addComponent(l3))
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addComponent(nameField).addComponent(targetField).addComponent(initialField)));

        layout.setVerticalGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE).addComponent(l1).addComponent(nameField))
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE).addComponent(l2).addComponent(targetField))
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE).addComponent(l3).addComponent(initialField)));

        JPanel actions = new JPanel();
        actions.setLayout(new BoxLayout(actions, BoxLayout.X_AXIS));
        actions.setOpaque(false);
        actions.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, AppTheme.BORDER_SUBTLE),
                BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));

        ModernButton cancelBtn = ModernButton.secondary("Batal");
        cancelBtn.setPreferredSize(new DimensionUIResource(85, 32));
        cancelBtn.setMaximumSize(new DimensionUIResource(85, 32));
        cancelBtn.addActionListener(e -> dispose());

        ModernButton saveBtn = ModernButton.primary("Simpan");
        saveBtn.setPreferredSize(new DimensionUIResource(100, 32));
        saveBtn.setMaximumSize(new DimensionUIResource(100, 32));
        saveBtn.addActionListener(e -> onSave());

        actions.add(Box.createHorizontalGlue());
        actions.add(cancelBtn);
        actions.add(Box.createHorizontalStrut(10));
        actions.add(saveBtn);

        root.add(form);
        root.add(Box.createVerticalGlue());
        root.add(actions);
        setContentPane(root);
    }

    private JLabel makeLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(AppTheme.FONT_BODY_BOLD);
        label.setForeground(AppTheme.TEXT_PRIMARY);
        return label;
    }

    private void onSave() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama target tidak boleh kosong.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            double target = Double.parseDouble(targetField.getText().trim().replace(",", "").replace(".", ""));
            double initial = Double.parseDouble(initialField.getText().trim().replace(",", "").replace(".", ""));
            if (target <= 0 || initial < 0) {
                throw new NumberFormatException();
            }
            createdGoal = new SavingsGoal(name, target, initial, LocalDate.now().plusMonths(6));
            dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Pastikan nominal target & saldo awal valid.", "Validasi", JOptionPane.WARNING_MESSAGE);
        }
    }

    public Optional<SavingsGoal> showDialog() {
        setVisible(true);
        return Optional.ofNullable(createdGoal);
    }
}
