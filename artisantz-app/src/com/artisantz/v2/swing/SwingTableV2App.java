package com.artisantz.v2.swing;

import com.artisantz.config.AppContainer;
import com.artisantz.model.CartItem;
import com.artisantz.model.Category;
import com.artisantz.model.MenuItem;
import com.artisantz.model.OrderReceipt;
import com.artisantz.model.OrderSummary;
import com.artisantz.model.PaymentMethod;
import com.artisantz.service.CartService;
import com.artisantz.service.MenuFilterService;
import com.artisantz.service.OrderService;
import com.artisantz.util.CurrencyFormatter;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class SwingTableV2App extends JFrame {
    private final CartService cartService;
    private final MenuFilterService filterService;
    private final OrderService orderService;

    private final List<MenuItem> allItems;
    private List<MenuItem> displayedItems = new ArrayList<>();

    private final DefaultTableModel menuModel = new DefaultTableModel(
            new Object[]{"ID", "Kategori", "Nama Menu", "Harga"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable menuTable = new JTable(menuModel);

    private final DefaultTableModel cartModel = new DefaultTableModel(
            new Object[]{"Nama Menu", "Harga", "Qty", "Catatan", "Subtotal"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable cartTable = new JTable(cartModel);

    private final JTextField searchField = new JTextField(14);
    private final JComboBox<String> categoryBox = new JComboBox<>();

    private final JLabel summaryLabel = new JLabel("Subtotal: Rp 0 | Pajak 11%: Rp 0 | Total: Rp 0");
    private final JTextField namaField = new JTextField(12);
    private final JTextField hpField = new JTextField(12);
    private final JTextField mejaField = new JTextField(6);
    private final JComboBox<PaymentMethod> methodBox = new JComboBox<>(PaymentMethod.values());
    private final JTextField cashField = new JTextField("0", 10);

    public SwingTableV2App(AppContainer container) {
        super("Artisantz POS - Versi 2 (Swing Pure Table)");
        this.cartService = container.getCartService();
        this.filterService = container.getMenuFilterService();
        this.orderService = container.getOrderService();

        List<Category> categories = container.getMenuRepository().findAllCategories();
        this.allItems = container.getMenuRepository().findActiveMenuItems();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 840);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(6, 6));

        categoryBox.addItem("Semua");
        for (Category c : categories) {
            categoryBox.addItem(c.name());
        }

        menuTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel topFilter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton filterBtn = new JButton("Filter");
        JButton addBtn = new JButton("+ Keranjang");
        topFilter.add(new JLabel("Cari:"));
        topFilter.add(searchField);
        topFilter.add(categoryBox);
        topFilter.add(filterBtn);
        topFilter.add(addBtn);

        filterBtn.addActionListener(e -> refreshMenuTable());
        searchField.addActionListener(e -> refreshMenuTable());
        categoryBox.addActionListener(e -> refreshMenuTable());
        addBtn.addActionListener(e -> addSelectedMenu());

        JPanel menuSection = new JPanel(new BorderLayout());
        menuSection.add(topFilter, BorderLayout.NORTH);
        menuSection.add(new JScrollPane(menuTable), BorderLayout.CENTER);

        JPanel cartActions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton plusBtn = new JButton("+ Qty");
        JButton minusBtn = new JButton("- Qty");
        JButton noteBtn = new JButton("Catatan");
        JButton clearBtn = new JButton("Kosongkan");
        cartActions.add(plusBtn);
        cartActions.add(minusBtn);
        cartActions.add(noteBtn);
        cartActions.add(clearBtn);

        plusBtn.addActionListener(e -> adjustSelectedCart(1));
        minusBtn.addActionListener(e -> adjustSelectedCart(-1));
        noteBtn.addActionListener(e -> editSelectedNote());
        clearBtn.addActionListener(e -> cartService.clear());

        JPanel cartSection = new JPanel(new BorderLayout());
        cartSection.add(cartActions, BorderLayout.NORTH);
        cartSection.add(new JScrollPane(cartTable), BorderLayout.CENTER);
        cartSection.add(summaryLabel, BorderLayout.SOUTH);

        JSplitPane splitTables = new JSplitPane(JSplitPane.VERTICAL_SPLIT, menuSection, cartSection);
        splitTables.setResizeWeight(0.55);

        JPanel paymentPanel = new JPanel(new GridLayout(0, 2, 4, 4));
        paymentPanel.add(new JLabel("Nama:"));
        paymentPanel.add(namaField);
        paymentPanel.add(new JLabel("No HP (opsional):"));
        paymentPanel.add(hpField);
        paymentPanel.add(new JLabel("No Meja:"));
        paymentPanel.add(mejaField);
        paymentPanel.add(new JLabel("Metode:"));
        paymentPanel.add(methodBox);
        paymentPanel.add(new JLabel("Tunai (jika Split):"));
        paymentPanel.add(cashField);

        JButton payBtn = new JButton("Bayar & Simpan");
        payBtn.addActionListener(e -> submitOrder());

        JPanel bottomPanel = new JPanel(new BorderLayout(4, 4));
        bottomPanel.add(paymentPanel, BorderLayout.CENTER);
        bottomPanel.add(payBtn, BorderLayout.SOUTH);

        add(splitTables, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        cartService.addListener(this::refreshCartTable);
        refreshMenuTable();
    }

    private void refreshMenuTable() {
        String query = searchField.getText();
        String selectedCat = (String) categoryBox.getSelectedItem();
        List<MenuItem> filtered = filterService.filter(allItems, query);

        displayedItems = new ArrayList<>();
        menuModel.setRowCount(0);
        for (MenuItem item : filtered) {
            if ("Semua".equals(selectedCat) || item.categoryName().equals(selectedCat)) {
                displayedItems.add(item);
                menuModel.addRow(new Object[]{
                        item.id(),
                        item.categoryName(),
                        item.name(),
                        CurrencyFormatter.formatRupiah(item.price())
                });
            }
        }
    }

    private void addSelectedMenu() {
        int row = menuTable.getSelectedRow();
        if (row < 0 || row >= displayedItems.size()) {
            JOptionPane.showMessageDialog(this, "Pilih baris menu terlebih dahulu.");
            return;
        }
        MenuItem item = displayedItems.get(row);
        cartService.addOrIncrement(item, 1);
    }

    private void adjustSelectedCart(int delta) {
        int row = cartTable.getSelectedRow();
        List<CartItem> items = cartService.getItems();
        if (row < 0 || row >= items.size()) {
            JOptionPane.showMessageDialog(this, "Pilih baris keranjang terlebih dahulu.");
            return;
        }
        MenuItem item = items.get(row).getMenuItem();
        if (delta > 0) {
            cartService.addOrIncrement(item, 1);
        } else {
            cartService.decrement(item.id());
        }
    }

    private void editSelectedNote() {
        int row = cartTable.getSelectedRow();
        List<CartItem> items = cartService.getItems();
        if (row < 0 || row >= items.size()) {
            JOptionPane.showMessageDialog(this, "Pilih baris keranjang terlebih dahulu.");
            return;
        }
        CartItem current = items.get(row);
        String note = JOptionPane.showInputDialog(this, "Catatan:", current.getNote());
        if (note != null) {
            cartService.updateNote(current.getMenuItem().id(), note);
            refreshCartTable();
        }
    }

    private void refreshCartTable() {
        cartModel.setRowCount(0);
        for (CartItem item : cartService.getItems()) {
            cartModel.addRow(new Object[]{
                    item.getMenuItem().name(),
                    CurrencyFormatter.formatRupiah(item.getMenuItem().price()),
                    item.getQuantity(),
                    item.getNote(),
                    CurrencyFormatter.formatRupiah(item.getLineTotal())
            });
        }
        OrderSummary s = cartService.getSummary();
        summaryLabel.setText("Subtotal: " + CurrencyFormatter.formatRupiah(s.subtotal())
                + " | Pajak 11%: " + CurrencyFormatter.formatRupiah(s.tax())
                + " | Total: " + CurrencyFormatter.formatRupiah(s.total()));
    }

    private void submitOrder() {
        try {
            OrderSummary summary = cartService.getSummary();
            String rawCash = cashField.getText().replaceAll("[^0-9]", "");
            BigDecimal cash = rawCash.isEmpty() ? BigDecimal.ZERO : new BigDecimal(rawCash);
            PaymentMethod method = (PaymentMethod) methodBox.getSelectedItem();

            OrderReceipt receipt = orderService.submitOrder(
                    namaField.getText(),
                    hpField.getText(),
                    mejaField.getText(),
                    method,
                    cash,
                    cartService.getItems(),
                    summary
            );
            JOptionPane.showMessageDialog(
                    this,
                    "Transaksi #" + receipt.transactionId() + " tersimpan.\n"
                            + "Total: " + CurrencyFormatter.formatRupiah(receipt.total())
                            + " | Status: " + receipt.transactionStatus()
            );
            cartService.clear();
            namaField.setText("");
            hpField.setText("");
            mejaField.setText("");
            cashField.setText("0");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AppContainer container = new AppContainer();
            new SwingTableV2App(container).setVisible(true);
        });
    }
}
