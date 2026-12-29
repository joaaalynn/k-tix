package com.kpopticketing.controller;

import com.kpopticketing.model.entity.Concert;
import com.kpopticketing.service.OrderExpirationService;
import com.kpopticketing.service.OrderService;
import com.kpopticketing.service.exception.ServiceException;
import com.kpopticketing.util.AlertHelper;
import com.kpopticketing.util.SceneNavigator;
import com.kpopticketing.util.Session;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;

import java.util.List;

/** Dashboard: menampilkan daftar konser sebagai kartu. Data diambil lewat OrderService. */
public class DashboardController {

    @FXML private Label welcomeLabel;
    @FXML private FlowPane concertPane;

    private final OrderService orderService = new OrderService();

    @FXML
    public void initialize() {
        welcomeLabel.setText("Welcome, " + Session.getUserName() + "!");
        OrderExpirationService.expireOrders();
        loadConcerts();
    }

    @FXML
    private void loadConcerts() {
        concertPane.getChildren().clear();

        List<Concert> concerts = fetchConcerts();

        if (concerts.isEmpty()) {
            Label empty = new Label("Belum ada konser tersedia.");
            empty.getStyleClass().add("page-subtitle");
            concertPane.getChildren().add(empty);
            return;
        }

        for (int i = 0; i < concerts.size(); i++) {
            Node card = createCard(concerts.get(i), i);

            if (card != null) {
                concertPane.getChildren().add(card);
            }
        }
    }

    private List<Concert> fetchConcerts() {
        try {
            return orderService.listConcerts();
        } catch (ServiceException e) {
            AlertHelper.error("Error", e.getMessage());
            return List.of();
        }
    }

    private Node createCard(Concert concert, int index) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/concert-card.fxml"));

            Node card = loader.load();

            ConcertCardController controller = loader.getController();
            controller.setConcert(concert, index, this::openDetailPage);

            return card;

        } catch (Exception e) {
            e.printStackTrace();
            Throwable root = e;
            while (root.getCause() != null) {
                root = root.getCause();
            }
            AlertHelper.error("Kartu konser gagal dimuat",
                    e + "\n\nPenyebab: " + root);
            return null;
        }
    }

    private void openDetailPage(Concert concert) {
        ConcertDetailController controller =
                SceneNavigator.goTo(concertPane, "concert-detail", "Detail Konser");

        if (controller != null) {
            controller.setConcert(concert);
        }
    }

    @FXML
    private void handleOrderHistory() {
        SceneNavigator.goTo(concertPane, "order-history-view", "My Orders");
    }

    @FXML
    private void handleLogout() {
        Session.logout();
        SceneNavigator.goTo(concertPane, "login-view", "Encore Tix - Login");
    }
}