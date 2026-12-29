package com.kpopticketing.controller;

import com.kpopticketing.model.dto.OrderSummary;
import com.kpopticketing.model.entity.TicketCategory;
import com.kpopticketing.model.enums.OrderStatus;
import com.kpopticketing.service.OrderService;
import com.kpopticketing.service.exception.OrderException;
import com.kpopticketing.service.exception.ServiceException;
import com.kpopticketing.util.AlertHelper;
import com.kpopticketing.util.CurrencyFormatter;
import com.kpopticketing.util.SceneNavigator;
import com.kpopticketing.util.Session;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

/**
 * Riwayat pesanan. Mengurus tabel dan dialog; aturan batal dan ubah kategori
 * ada di OrderService.
 */
public class OrderHistoryController {

    @FXML private TableView<OrderSummary> orderTable;
    @FXML private TableColumn<OrderSummary, Integer> orderIdColumn;
    @FXML private TableColumn<OrderSummary, String> concertColumn;
    @FXML private TableColumn<OrderSummary, String> categoryColumn;
    @FXML private TableColumn<OrderSummary, Double> priceColumn;
    @FXML private TableColumn<OrderSummary, OrderStatus> statusColumn;
    @FXML private TableColumn<OrderSummary, String> ticketColumn;

    private final OrderService orderService = new OrderService();
    private final ObservableList<OrderSummary> orders =
            FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        orderIdColumn.setCellValueFactory(new PropertyValueFactory<>("orderId"));
        concertColumn.setCellValueFactory(new PropertyValueFactory<>("concertName"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("categoryName"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        ticketColumn.setCellValueFactory(new PropertyValueFactory<>("ticketCode"));

        priceColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                setText(empty || price == null
                        ? null
                        : CurrencyFormatter.rupiah(price));
            }
        });

        statusColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(OrderStatus status, boolean empty) {
                super.updateItem(status, empty);

                if (empty || status == null) {
                    setGraphic(null);
                    return;
                }

                Label pill = new Label(status.name());
                pill.getStyleClass().addAll(
                        "status-pill", "status-" + status.dbValue());
                setGraphic(pill);
            }
        });

        // Pesanan tanpa e-ticket ditampilkan sebagai "-".
        ticketColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String code, boolean empty) {
                super.updateItem(code, empty);

                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setText(null);
                } else {
                    setText(code == null ? "-" : code);
                }
            }
        });

        // Klik dua kali pada pesanan pending membuka halaman pembayaran.
        orderTable.setRowFactory(table -> {
            TableRow<OrderSummary> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    openPayment(row.getItem());
                }
            });
            return row;
        });

        orderTable.setItems(orders);
        loadOrders();
    }

    /** Memuat riwayat; pesanan yang lewat batas bayar otomatis menjadi expired. */
    private void loadOrders() {
        try {
            orders.setAll(orderService.getOrderHistory(Session.getUserId()));
        } catch (ServiceException e) {
            orders.clear();
            AlertHelper.error("Error", e.getMessage());
        }
    }

    @FXML
    private void handleCancelOrder() {
        OrderSummary selected = orderTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            AlertHelper.warn("Peringatan", "Pilih pesanan terlebih dahulu!");
            return;
        }

        if (!AlertHelper.confirm(
                "Konfirmasi Pembatalan",
                "Batalkan pesanan #" + selected.getOrderId() + "?",
                "Kuota tiket akan dikembalikan.")) {
            return;
        }

        try {
            OrderStatus result = orderService.cancel(
                    selected.getOrderId(), Session.getUserId());
            loadOrders();

            AlertHelper.info("Berhasil",
                    result == OrderStatus.EXPIRED
                            ? "Pesanan sudah kedaluwarsa. Kuota dikembalikan."
                            : "Pesanan berhasil dibatalkan. Kuota dikembalikan.");

        } catch (OrderException e) {
            AlertHelper.warn("Tidak Dapat Dibatalkan", e.getMessage());
            loadOrders();

        } catch (ServiceException e) {
            AlertHelper.error("Gagal membatalkan pesanan", e.getMessage());
        }
    }

    @FXML
    private void handleDeleteOrder() {
        OrderSummary selected = orderTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            AlertHelper.warn("Peringatan", "Pilih pesanan terlebih dahulu!");
            return;
        }

        if (selected.getStatus() != OrderStatus.CANCELLED
                && selected.getStatus() != OrderStatus.EXPIRED) {
            AlertHelper.warn("Tidak Dapat Dihapus",
                    "Hanya pesanan cancelled atau expired yang dapat dihapus.");
            return;
        }

        if (!AlertHelper.confirm(
                "Konfirmasi Hapus",
                "Hapus pesanan #" + selected.getOrderId() + "?",
                "Data yang dihapus tidak bisa dikembalikan.")) {
            return;
        }

        try {
            orderService.delete(selected.getOrderId(), Session.getUserId());
            loadOrders();
            AlertHelper.info("Berhasil", "Pesanan dihapus dari riwayat.");

        } catch (OrderException e) {
            AlertHelper.warn("Tidak Dapat Dihapus", e.getMessage());
            loadOrders();

        } catch (ServiceException e) {
            AlertHelper.error("Gagal menghapus pesanan", e.getMessage());
        }
    }

    @FXML
    private void handleBack() {
        SceneNavigator.goTo(orderTable, "dashboard-view",
                "Encore Tix - Dashboard");
    }

    @FXML
    private void handlePayOrder() {
        OrderSummary selected = orderTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            AlertHelper.warn("Peringatan", "Pilih pesanan terlebih dahulu!");
            return;
        }

        openPayment(selected);
    }

    private void openPayment(OrderSummary order) {
        if (order.getStatus() != OrderStatus.PENDING) {
            AlertHelper.info("Informasi",
                    "Hanya pesanan pending yang dapat dibayar.");
            return;
        }

        PaymentController controller = SceneNavigator.goTo(
                orderTable, "payment-view", "Pembayaran Tiket");

        if (controller != null) {
            controller.setOrderId(order.getOrderId());
        }
    }

    @FXML
    public void handleEditOrder(ActionEvent actionEvent) {
        OrderSummary selected = orderTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            AlertHelper.warn("Peringatan", "Pilih pesanan terlebih dahulu!");
            return;
        }

        if (selected.getStatus() != OrderStatus.PENDING) {
            AlertHelper.warn("Tidak Dapat Diedit",
                    "Hanya pesanan pending yang dapat diubah.");
            return;
        }

        List<CategoryChoice> choices;

        try {
            choices = orderService
                    .listEditableCategories(selected.getOrderId(), Session.getUserId())
                    .stream()
                    .map(CategoryChoice::new)
                    .toList();
        } catch (ServiceException e) {
            AlertHelper.error("Error", e.getMessage());
            return;
        }

        if (choices.isEmpty()) {
            AlertHelper.info("Informasi", "Tidak ada kategori tiket tersedia.");
            return;
        }

        ChoiceDialog<CategoryChoice> dialog = new ChoiceDialog<>(choices.get(0), choices);
        dialog.setTitle("Edit Pesanan");
        dialog.setHeaderText("Pilih kategori tiket baru");
        dialog.setContentText("Kategori:");
        AlertHelper.style(dialog);

        dialog.showAndWait().ifPresent(chosen -> changeCategory(selected, chosen));
    }

    private void changeCategory(OrderSummary order, CategoryChoice chosen) {
        try {
            orderService.changeCategory(
                    order.getOrderId(), Session.getUserId(), chosen.category().getId());
            loadOrders();

            AlertHelper.info("Berhasil",
                    "Kategori dan harga pesanan berhasil diperbarui.");

        } catch (OrderException e) {
            AlertHelper.warn("Gagal Mengedit", e.getMessage());
            loadOrders();

        } catch (ServiceException e) {
            AlertHelper.error("Error", e.getMessage());
        }
    }

    /** Pembungkus tampilan untuk daftar pilihan kategori di dialog edit. */
    private record CategoryChoice(TicketCategory category) {
        @Override
        public String toString() {
            return category.getCategoryName()
                    + " | " + CurrencyFormatter.rupiah(category.getPrice())
                    + " | Kuota: " + category.getQuota();
        }
    }
}