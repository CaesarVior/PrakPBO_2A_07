package com.fintrack.ui.panels;

import com.fintrack.model.Category;
import com.fintrack.model.Transaction;
import com.fintrack.model.TransactionType;
import com.fintrack.service.TransactionService;
import com.fintrack.service.export.ReportExporter;
import com.fintrack.service.filter.CategoryFilter;
import com.fintrack.service.filter.CompositeFilter;
import com.fintrack.service.filter.SearchTextFilter;
import com.fintrack.service.filter.TypeFilter;
import com.fintrack.ui.components.ModernButton;
import com.fintrack.ui.components.RoundedPanel;
import com.fintrack.ui.dialogs.TransactionDialog;
import com.fintrack.ui.theme.AppTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.DimensionUIResource;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class TransactionsPanel extends ViewPanel {
    private final TransactionService transactionService;
    private final ReportExporter reportExporter;

    private final JTextField searchField = new JTextField(18);
    private final JComboBox<Object> typeFilterCombo = new JComboBox<>();
    private final JComboBox<Object> categoryFilterCombo = new JComboBox<>();

    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<Transaction> currentRows = new ArrayList<>();

    public TransactionsPanel(TransactionService transactionService, ReportExporter reportExporter) {
        this.transactionService = transactionService;
        this.reportExporter = reportExporter;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(24, 26, 24, 26));

        JPanel topBar = createTopBar();
        topBar.setAlignmentX(LEFT_ALIGNMENT);
        add(topBar);
        add(Box.createVerticalStrut(16));

        String[] columns = {"Tanggal", "Judul", "Kategori", "Tipe", "Nominal", "Catatan"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        styleTable();

        RoundedPanel tableCard = new RoundedPanel(16);
        tableCard.setLayout(new BoxLayout(tableCard, BoxLayout.Y_AXIS));
        tableCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        tableCard.setAlignmentX(LEFT_ALIGNMENT);

        JPanel filterBar = createFilterBar();
        filterBar.setAlignmentX(LEFT_ALIGNMENT);
        tableCard.add(filterBar);
        tableCard.add(Box.createVerticalStrut(12));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER_SUBTLE));
        scroll.getViewport().setBackground(AppTheme.BG_CARD);
        scroll.setAlignmentX(LEFT_ALIGNMENT);
        tableCard.add(scroll);

        add(tableCard);
        refreshData();
    }

    private JPanel createTopBar() {
        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.X_AXIS));
        top.setOpaque(false);
        top.setMaximumSize(new DimensionUIResource(Integer.MAX_VALUE, 42));

        JLabel h1 = new JLabel("Manajemen Transaksi");
        h1.setFont(AppTheme.FONT_H1);
        h1.setForeground(AppTheme.TEXT_PRIMARY);

        ModernButton exportBtn = ModernButton.secondary("Ekspor CSV");
        exportBtn.setPreferredSize(new DimensionUIResource(115, 36));
        exportBtn.setMaximumSize(new DimensionUIResource(115, 36));
        exportBtn.addActionListener(e -> onExportCsv());

        ModernButton deleteBtn = ModernButton.danger("Hapus");
        deleteBtn.setPreferredSize(new DimensionUIResource(90, 36));
        deleteBtn.setMaximumSize(new DimensionUIResource(90, 36));
        deleteBtn.addActionListener(e -> onDeleteSelected());

        ModernButton editBtn = ModernButton.secondary("Edit");
        editBtn.setPreferredSize(new DimensionUIResource(80, 36));
        editBtn.setMaximumSize(new DimensionUIResource(80, 36));
        editBtn.addActionListener(e -> onEditSelected());

        ModernButton addBtn = ModernButton.primary("+ Tambah");
        addBtn.setPreferredSize(new DimensionUIResource(110, 36));
        addBtn.setMaximumSize(new DimensionUIResource(110, 36));
        addBtn.addActionListener(e -> onAdd());

        top.add(h1);
        top.add(Box.createHorizontalGlue());
        top.add(exportBtn);
        top.add(Box.createHorizontalStrut(8));
        top.add(deleteBtn);
        top.add(Box.createHorizontalStrut(8));
        top.add(editBtn);
        top.add(Box.createHorizontalStrut(8));
        top.add(addBtn);
        return top;
    }

    private JPanel createFilterBar() {
        JPanel bar = new JPanel();
        bar.setLayout(new BoxLayout(bar, BoxLayout.X_AXIS));
        bar.setOpaque(false);
        bar.setMaximumSize(new DimensionUIResource(Integer.MAX_VALUE, 36));

        JLabel searchLbl = new JLabel("Cari:");
        searchLbl.setFont(AppTheme.FONT_BODY_BOLD);
        searchField.setFont(AppTheme.FONT_BODY);
        searchField.setPreferredSize(new DimensionUIResource(200, 32));
        searchField.setMaximumSize(new DimensionUIResource(220, 32));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { applyFilters(); }
            public void removeUpdate(DocumentEvent e) { applyFilters(); }
            public void changedUpdate(DocumentEvent e) { applyFilters(); }
        });

        DefaultComboBoxModel<Object> typeModel = new DefaultComboBoxModel<>();
        typeModel.addElement("Semua Tipe");
        for (TransactionType t : TransactionType.values()) {
            typeModel.addElement(t);
        }
        typeFilterCombo.setModel(typeModel);
        typeFilterCombo.setFont(AppTheme.FONT_BODY);
        typeFilterCombo.setPreferredSize(new DimensionUIResource(140, 32));
        typeFilterCombo.setMaximumSize(new DimensionUIResource(150, 32));
        typeFilterCombo.addActionListener(e -> applyFilters());

        DefaultComboBoxModel<Object> catModel = new DefaultComboBoxModel<>();
        catModel.addElement("Semua Kategori");
        for (Category c : Category.values()) {
            catModel.addElement(c);
        }
        categoryFilterCombo.setModel(catModel);
        categoryFilterCombo.setFont(AppTheme.FONT_BODY);
        categoryFilterCombo.setPreferredSize(new DimensionUIResource(175, 32));
        categoryFilterCombo.setMaximumSize(new DimensionUIResource(185, 32));
        categoryFilterCombo.addActionListener(e -> applyFilters());

        bar.add(searchLbl);
        bar.add(Box.createHorizontalStrut(8));
        bar.add(searchField);
        bar.add(Box.createHorizontalStrut(10));
        bar.add(typeFilterCombo);
        bar.add(Box.createHorizontalStrut(10));
        bar.add(categoryFilterCombo);
        bar.add(Box.createHorizontalGlue());
        return bar;
    }

    private void styleTable() {
        table.setRowHeight(38);
        table.setFont(AppTheme.FONT_BODY);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowVerticalLines(false);
        table.setGridColor(new ColorUIResource(241, 245, 249));
        table.setSelectionBackground(AppTheme.PRIMARY_SOFT);
        table.setSelectionForeground(AppTheme.TEXT_PRIMARY);
        table.getTableHeader().setFont(AppTheme.FONT_BODY_BOLD);
        table.getTableHeader().setBackground(new ColorUIResource(248, 250, 252));
        table.getTableHeader().setForeground(AppTheme.TEXT_SECONDARY);
        table.getTableHeader().setPreferredSize(new DimensionUIResource(0, 38));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public JComponent getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                            boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (!isSelected) {
                    setBackground(row % 2 == 0 ? AppTheme.BG_CARD : new ColorUIResource(250, 251, 253));
                    setForeground(AppTheme.TEXT_PRIMARY);
                }
                if (col == 3 || col == 4) {
                    Transaction tx = currentRows.get(row);
                    boolean isIncome = tx.getType() == TransactionType.INCOME;
                    setForeground(isIncome ? AppTheme.SUCCESS : AppTheme.DANGER);
                    setFont(AppTheme.FONT_BODY_BOLD);
                } else {
                    setFont(AppTheme.FONT_BODY);
                }
                setHorizontalAlignment(col == 4 ? SwingConstants.RIGHT : SwingConstants.LEFT);
                return this;
            }
        });
    }

    private void applyFilters() {
        TransactionType selectedType = typeFilterCombo.getSelectedItem() instanceof TransactionType t ? t : null;
        Category selectedCat = categoryFilterCombo.getSelectedItem() instanceof Category c ? c : null;

        CompositeFilter filter = new CompositeFilter()
                .add(new SearchTextFilter(searchField.getText()))
                .add(new TypeFilter(selectedType))
                .add(new CategoryFilter(selectedCat));

        currentRows = transactionService.search(filter);
        tableModel.setRowCount(0);
        for (Transaction tx : currentRows) {
            String sign = tx.getType() == TransactionType.INCOME ? "+ " : "- ";
            tableModel.addRow(new Object[]{
                    tx.getDate().toString(),
                    tx.getTitle(),
                    tx.getCategory().getDisplayName(),
                    tx.getType().getLabel(),
                    sign + AppTheme.formatIdr(tx.getAmount()),
                    tx.getNotes()
            });
        }
    }

    private void onAdd() {
        JFrame owner = (JFrame) SwingUtilities.getWindowAncestor(this);
        new TransactionDialog(owner, null).showDialog().ifPresent(transactionService::save);
    }

    private void onEditSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi yang ingin diubah.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Transaction selected = currentRows.get(row);
        JFrame owner = (JFrame) SwingUtilities.getWindowAncestor(this);
        new TransactionDialog(owner, selected).showDialog().ifPresent(transactionService::save);
    }

    private void onDeleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi yang ingin dihapus.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Transaction selected = currentRows.get(row);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Hapus transaksi \"" + selected.getTitle() + "\"?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            transactionService.delete(selected.getId());
        }
    }

    private void onExportCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("laporan-transaksi-fintrack.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                reportExporter.export(currentRows, chooser.getSelectedFile());
                JOptionPane.showMessageDialog(this, "Laporan CSV berhasil diekspor!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Gagal mengekspor: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    @Override
    public void refreshData() {
        applyFilters();
    }
}
