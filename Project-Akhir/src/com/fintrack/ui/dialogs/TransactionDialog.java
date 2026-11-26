package com.fintrack.ui.dialogs;

import com.fintrack.model.Category;
import com.fintrack.model.Transaction;
import com.fintrack.model.TransactionType;
import com.fintrack.ui.components.ModernButton;
import com.fintrack.ui.theme.AppTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.GroupLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.plaf.DimensionUIResource;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.Optional;

public class TransactionDialog extends JDialog {
    private final JTextField titleField = new JTextField(20);
    private final JTextField amountField = new JTextField(20);
    private final JComboBox<TransactionType> typeCombo = new JComboBox<>(TransactionType.values());
    private final JComboBox<Category> categoryCombo = new JComboBox<>();
    private final JTextField dateField = new JTextField(20);
    private final JTextField notesField = new JTextField(20);

    private Transaction result;
    private final Transaction existing;

    public TransactionDialog(JFrame owner, Transaction existing) {
        super(owner, existing == null ? "Tambah Transaksi Baru" : "Edit Transaksi", true);
        this.existing = existing;

        setSize(440, 390);
        setLocationRelativeTo(owner);
        setResizable(false);
        getContentPane().setBackground(AppTheme.BG_CARD);

        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBackground(AppTheme.BG_CARD);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 12, 24));

        JLabel l1 = makeLabel("Judul Transaksi");
        JLabel l2 = makeLabel("Nominal (Rp)");
        JLabel l3 = makeLabel("Tipe");
        JLabel l4 = makeLabel("Kategori");
        JLabel l5 = makeLabel("Tanggal (YYYY-MM-DD)");
        JLabel l6 = makeLabel("Catatan");

        styleField(titleField);
        styleField(amountField);
        styleField(typeCombo);
        styleField(categoryCombo);
        styleField(dateField);
        styleField(notesField);

        GroupLayout layout = new GroupLayout(form);
        form.setLayout(layout);
        layout.setAutoCreateGaps(true);
        layout.setAutoCreateContainerGaps(false);

        layout.setHorizontalGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addComponent(l1).addComponent(l2).addComponent(l3)
                        .addComponent(l4).addComponent(l5).addComponent(l6))
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addComponent(titleField).addComponent(amountField).addComponent(typeCombo)
                        .addComponent(categoryCombo).addComponent(dateField).addComponent(notesField)));

        layout.setVerticalGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE).addComponent(l1).addComponent(titleField))
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE).addComponent(l2).addComponent(amountField))
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE).addComponent(l3).addComponent(typeCombo))
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE).addComponent(l4).addComponent(categoryCombo))
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE).addComponent(l5).addComponent(dateField))
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE).addComponent(l6).addComponent(notesField)));

        typeCombo.addActionListener(e -> refreshCategories());

        if (existing != null) {
            titleField.setText(existing.getTitle());
            amountField.setText(String.format("%.0f", existing.getAmount()));
            typeCombo.setSelectedItem(existing.getType());
            refreshCategories();
            categoryCombo.setSelectedItem(existing.getCategory());
            dateField.setText(existing.getDate().toString());
            notesField.setText(existing.getNotes());
        } else {
            typeCombo.setSelectedItem(TransactionType.EXPENSE);
            refreshCategories();
            dateField.setText(LocalDate.now().toString());
        }

        JPanel actions = new JPanel();
        actions.setLayout(new BoxLayout(actions, BoxLayout.X_AXIS));
        actions.setOpaque(false);
        actions.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, AppTheme.BORDER_SUBTLE),
                BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));

        ModernButton cancelBtn = ModernButton.secondary("Batal");
        cancelBtn.setPreferredSize(new DimensionUIResource(90, 34));
        cancelBtn.setMaximumSize(new DimensionUIResource(90, 34));
        cancelBtn.addActionListener(e -> dispose());

        ModernButton saveBtn = ModernButton.primary("Simpan");
        saveBtn.setPreferredSize(new DimensionUIResource(110, 34));
        saveBtn.setMaximumSize(new DimensionUIResource(110, 34));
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

    private void styleField(JComponent field) {
        field.setFont(AppTheme.FONT_BODY);
    }

    private void refreshCategories() {
        TransactionType selectedType = (TransactionType) typeCombo.getSelectedItem();
        Category[] filtered = Arrays.stream(Category.values())
                .filter(c -> c.getDefaultType() == selectedType || c == Category.OTHER)
                .toArray(Category[]::new);
        categoryCombo.setModel(new DefaultComboBoxModel<>(filtered));
    }

    private void onSave() {
        String title = titleField.getText().trim();
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Judul transaksi tidak boleh kosong.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountField.getText().trim().replace(",", "").replace(".", ""));
            if (amount <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Nominal harus berupa angka positif.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate date;
        try {
            date = LocalDate.parse(dateField.getText().trim());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal harus YYYY-MM-DD (contoh: 2026-11-17).", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        TransactionType type = (TransactionType) typeCombo.getSelectedItem();
        Category category = (Category) categoryCombo.getSelectedItem();
        String notes = notesField.getText().trim();

        if (existing != null) {
            existing.setTitle(title);
            existing.setAmount(amount);
            existing.setType(type);
            existing.setCategory(category);
            existing.setDate(date);
            existing.setNotes(notes);
            result = existing;
        } else {
            result = new Transaction(title, amount, type, category, date, notes);
        }
        dispose();
    }

    public Optional<Transaction> showDialog() {
        setVisible(true);
        return Optional.ofNullable(result);
    }
}
