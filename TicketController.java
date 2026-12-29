package com.kpopticketing.controller;

import com.kpopticketing.model.entity.Concert;
import com.kpopticketing.model.entity.TicketCategory;
import com.kpopticketing.service.OrderService;
import com.kpopticketing.service.exception.ServiceException;
import com.kpopticketing.service.exception.TicketSoldOutException;
import com.kpopticketing.util.AlertHelper;
import com.kpopticketing.util.CurrencyFormatter;
import com.kpopticketing.util.SceneNavigator;
import com.kpopticketing.util.Session;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

/** Halaman pilih kategori tiket. Pembuatan pesanan dilakukan oleh OrderService. */
public class TicketController {

    @FXML private Label concertNameLabel;
    @FXML private Label artistLabel;
    @FXML private Label venueLabel;

    @FXML private TableView<TicketCategory> ticketTable;
    @FXML private TableColumn<TicketCategory, String> categoryColumn;
    @FXML private TableColumn<TicketCategory, Double> priceColumn;
    @FXML private TableColumn<TicketCategory, Integer> quotaColumn;

    private final OrderService orderService = new OrderService();
    private final ObservableList<TicketCategory> categories =
            FXCollections.observableArrayList();

    private Concert selectedConcert;

    @FXML
    public void initialize() {
        categoryColumn.setCellValueFactory(
                new PropertyValueFactory<>("categoryName"));
        priceColumn.setCellValueFactory(
                new PropertyValueFactory<>("price"));
        quotaColumn.setCellValueFactory(
                new PropertyValueFactory<>("quota"));

        priceColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                setText(empty || price == null
                        ? null
                        : CurrencyFormatter.rupiah(price));
            }
        });

        ticketTable.setItems(categories);
    }

    public void setConcert(Concert concert) {
        selectedConcert = concert;

        concertNameLabel.setText(concert.getName());
        artistLabel.setText(concert.getArtist());
        venueLabel.setText(concert.getVenue());

        loadCategories();
    }

    private void loadCategories() {
        try {
            categories.setAll(orderService.listCategories(selectedConcert.getId()));
        } catch (ServiceException e) {
            categories.clear();
            AlertHelper.error("Error", e.getMessage());
        }
    }

    @FXML
    private void handleContinue() {
        TicketCategory selected = ticketTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            AlertHelper.warn("Peringatan", "Pilih kategori tiket terlebih dahulu!");
            return;
        }

        try {
            int orderId = orderService.createOrder(Session.getUserId(), selected.getId());
            openPaymentPage(orderId);

        } catch (TicketSoldOutException e) {
            AlertHelper.info("Maaf", e.getMessage());
            loadCategories();

        } catch (ServiceException e) {
            AlertHelper.error("Gagal membuat pesanan", e.getMessage());
        }
    }

    @FXML
    private void handleBack() {
        ConcertDetailController controller =
                SceneNavigator.goTo(ticketTable, "concert-detail", "Detail Konser");

        if (controller != null) {
            controller.setConcert(selectedConcert);
        }
    }

    private void openPaymentPage(int orderId) {
        PaymentController controller = SceneNavigator.goTo(
                ticketTable, "payment-view", "Pembayaran Tiket");

        if (controller != null) {
            controller.setOrderId(orderId);
        }
    }
}