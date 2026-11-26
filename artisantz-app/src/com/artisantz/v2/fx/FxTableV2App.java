package com.artisantz.v2.fx;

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
import javafx.application.Application;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.util.List;

public class FxTableV2App extends Application {
    private CartService cartService;
    private MenuFilterService filterService;
    private OrderService orderService;
    private List<MenuItem> allItems;

    private final ObservableList<MenuItem> menuRows = FXCollections.observableArrayList();
    private final ObservableList<CartItem> cartRows = FXCollections.observableArrayList();

    private final TableView<MenuItem> menuTable = new TableView<>(menuRows);
    private final TableView<CartItem> cartTable = new TableView<>(cartRows);

    private final TextField searchField = new TextField();
    private final ComboBox<String> categoryBox = new ComboBox<>();
    private final Label summaryLabel = new Label("Subtotal: Rp 0 | Pajak 11%: Rp 0 | Total: Rp 0");

    private final TextField namaField = new TextField();
    private final TextField hpField = new TextField();
    private final TextField mejaField = new TextField();
    private final ComboBox<PaymentMethod> methodBox = new ComboBox<>(
            FXCollections.observableArrayList(PaymentMethod.values()));
    private final TextField cashField = new TextField("0");

    @Override
    public void start(Stage stage) {
        AppContainer container = new AppContainer();
        this.cartService = container.getCartService();
        this.filterService = container.getMenuFilterService();
        this.orderService = container.getOrderService();

        List<Category> categories = container.getMenuRepository().findAllCategories();
        this.allItems = container.getMenuRepository().findActiveMenuItems();

        categoryBox.getItems().add("Semua");
        for (Category c : categories) {
            categoryBox.getItems().add(c.name());
        }
        categoryBox.setValue("Semua");
        methodBox.setValue(PaymentMethod.TRANSFER_BCA);

        setupMenuTable();
        setupCartTable();

        searchField.setPromptText("Cari menu...");
        searchField.textProperty().addListener((obs, o, n) -> refreshMenuTable());
        categoryBox.setOnAction(e -> refreshMenuTable());

        Button addBtn = new Button("+ Keranjang");
        addBtn.setOnAction(e -> addSelectedMenu());
        HBox menuToolbar = new HBox(6, new Label("Cari:"), searchField, categoryBox, addBtn);

        Button plusBtn = new Button("+ Qty");
        Button minusBtn = new Button("- Qty");
        Button noteBtn = new Button("Catatan");
        Button clearBtn = new Button("Kosongkan");
        plusBtn.setOnAction(e -> adjustSelectedCart(1));
        minusBtn.setOnAction(e -> adjustSelectedCart(-1));
        noteBtn.setOnAction(e -> editSelectedNote());
        clearBtn.setOnAction(e -> cartService.clear());
        HBox cartToolbar = new HBox(6, plusBtn, minusBtn, noteBtn, clearBtn);

        GridPane form = new GridPane();
        form.setHgap(6);
        form.setVgap(4);
        form.addRow(0, new Label("Nama:"), namaField);
        form.addRow(1, new Label("No HP (opsional):"), hpField);
        form.addRow(2, new Label("No Meja:"), mejaField);
        form.addRow(3, new Label("Metode:"), methodBox);
        form.addRow(4, new Label("Tunai (jika Split):"), cashField);

        Button payBtn = new Button("Bayar & Simpan");
        payBtn.setMaxWidth(Double.MAX_VALUE);
        payBtn.setOnAction(e -> submitOrder());

        VBox.setVgrow(menuTable, Priority.ALWAYS);
        VBox.setVgrow(cartTable, Priority.ALWAYS);

        VBox root = new VBox(8,
                menuToolbar,
                menuTable,
                cartToolbar,
                cartTable,
                summaryLabel,
                form,
                payBtn);
        root.setPadding(new Insets(10));

        cartService.addListener(this::refreshCartTable);
        refreshMenuTable();

        stage.setTitle("Artisantz POS - Versi 2 (JavaFX Pure Table)");
        stage.setScene(new Scene(root, 480, 840));
        stage.show();
    }

    private void setupMenuTable() {
        TableColumn<MenuItem, Number> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleLongProperty(c.getValue().id()));
        idCol.setPrefWidth(45);

        TableColumn<MenuItem, String> catCol = new TableColumn<>("Kategori");
        catCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().categoryName()));
        catCol.setPrefWidth(120);

        TableColumn<MenuItem, String> nameCol = new TableColumn<>("Nama Menu");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().name()));
        nameCol.setPrefWidth(190);

        TableColumn<MenuItem, String> priceCol = new TableColumn<>("Harga");
        priceCol.setCellValueFactory(
                c -> new SimpleStringProperty(CurrencyFormatter.formatRupiah(c.getValue().price())));
        priceCol.setPrefWidth(95);

        menuTable.getColumns().addAll(idCol, catCol, nameCol, priceCol);
    }

    private void setupCartTable() {
        TableColumn<CartItem, String> nameCol = new TableColumn<>("Nama Menu");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMenuItem().name()));
        nameCol.setPrefWidth(150);

        TableColumn<CartItem, String> priceCol = new TableColumn<>("Harga");
        priceCol.setCellValueFactory(
                c -> new SimpleStringProperty(CurrencyFormatter.formatRupiah(c.getValue().getMenuItem().price())));
        priceCol.setPrefWidth(80);

        TableColumn<CartItem, Number> qtyCol = new TableColumn<>("Qty");
        qtyCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getQuantity()));
        qtyCol.setPrefWidth(45);

        TableColumn<CartItem, String> noteCol = new TableColumn<>("Catatan");
        noteCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNote()));
        noteCol.setPrefWidth(95);

        TableColumn<CartItem, String> subCol = new TableColumn<>("Subtotal");
        subCol.setCellValueFactory(
                c -> new SimpleStringProperty(CurrencyFormatter.formatRupiah(c.getValue().getLineTotal())));
        subCol.setPrefWidth(85);

        cartTable.getColumns().addAll(nameCol, priceCol, qtyCol, noteCol, subCol);
    }

    private void refreshMenuTable() {
        String selectedCat = categoryBox.getValue();
        List<MenuItem> filtered = filterService.filter(allItems, searchField.getText());
        menuRows.setAll(filtered.stream()
                .filter(i -> "Semua".equals(selectedCat) || i.categoryName().equals(selectedCat))
                .toList());
    }

    private void addSelectedMenu() {
        MenuItem selected = menuTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Pilih baris menu terlebih dahulu.");
            return;
        }
        cartService.addOrIncrement(selected, 1);
    }

    private void adjustSelectedCart(int delta) {
        CartItem selected = cartTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Pilih baris keranjang terlebih dahulu.");
            return;
        }
        if (delta > 0) {
            cartService.addOrIncrement(selected.getMenuItem(), 1);
        } else {
            cartService.decrement(selected.getMenuItem().id());
        }
    }

    private void editSelectedNote() {
        CartItem selected = cartTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Pilih baris keranjang terlebih dahulu.");
            return;
        }
        TextInputDialog dialog = new TextInputDialog(selected.getNote());
        dialog.setTitle("Catatan");
        dialog.setHeaderText(selected.getMenuItem().name());
        dialog.setContentText("Catatan:");
        dialog.showAndWait().ifPresent(note -> {
            cartService.updateNote(selected.getMenuItem().id(), note);
            refreshCartTable();
        });
    }

    private void refreshCartTable() {
        cartRows.setAll(cartService.getItems());
        cartTable.refresh();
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

            OrderReceipt receipt = orderService.submitOrder(
                    namaField.getText(),
                    hpField.getText(),
                    mejaField.getText(),
                    methodBox.getValue(),
                    cash,
                    cartService.getItems(),
                    summary);
            showAlert(Alert.AlertType.INFORMATION,
                    "Transaksi #" + receipt.transactionId() + " tersimpan.\n"
                            + "Total: " + CurrencyFormatter.formatRupiah(receipt.total())
                            + " | Status: " + receipt.transactionStatus());
            cartService.clear();
            namaField.clear();
            hpField.clear();
            mejaField.clear();
            cashField.setText("0");
        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, ex.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String msg) {
        Alert alert = new Alert(type, msg);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
