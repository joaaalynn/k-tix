package com.kpopticketing.controller;

import com.kpopticketing.model.dto.OrderSummary;
import com.kpopticketing.model.enums.OrderStatus;
import com.kpopticketing.model.enums.PaymentMethod;
import com.kpopticketing.service.OrderService;
import com.kpopticketing.service.PaymentService;
import com.kpopticketing.service.exception.OrderException;
import com.kpopticketing.service.exception.OrderExpiredException;
import com.kpopticketing.service.exception.ServiceException;
import com.kpopticketing.util.AlertHelper;
import com.kpopticketing.util.CurrencyFormatter;
import com.kpopticketing.util.SceneNavigator;
import com.kpopticketing.util.Session;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.util.Duration;

/**
 * Halaman pembayaran. Mengurus tampilan dan timer; aturan bayar, batal, dan
 * kedaluwarsa ada di PaymentService dan OrderService.
 */
public class PaymentController {

    @FXML private Label orderIdLabel;
    @FXML private Label concertLabel;
    @FXML private Label categoryLabel;
    @FXML private Label priceLabel;
    @FXML private Label timerLabel;
    @FXML private ComboBox<PaymentMethod> paymentMethodCombo;

    private final OrderService orderService = new OrderService();
    private final PaymentService paymentService = new PaymentService(orderService);

    private int orderId;
    private int remainingSeconds;
    private Timeline countdown;

    @FXML
    public void initialize() {
        paymentMethodCombo.getItems().addAll(PaymentMethod.values());
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
        loadOrder();
    }

    private void loadOrder() {
        OrderSummary order;

        try {
            order = orderService.getOrderSummary(orderId, Session.getUserId());
        } catch (ServiceException e) {
            AlertHelper.error("Error", e.getMessage());
            return;
        }

        if (order.getStatus() != OrderStatus.PENDING) {
            AlertHelper.info("Informasi", "Pesanan ini tidak lagi menunggu pembayaran.");
            disablePayment();
            return;
        }

        orderIdLabel.setText("Order ID: " + orderId);
        concertLabel.setText("Concert: " + order.getConcertName());
        categoryLabel.setText("Category: " + order.getCategoryName());
        priceLabel.setText("Total: " + CurrencyFormatter.rupiah(order.getTotalAmount()));

        remainingSeconds = order.getRemainingSeconds();

        if (remainingSeconds <= 0) {
            onTimeUp();
        } else {
            startCountdown();
        }
    }

    private void startCountdown() {
        stopCountdown();
        updateTimerLabel();

        countdown = new Timeline(
                new KeyFrame(Duration.seconds(1), event -> {
                    remainingSeconds--;
                    updateTimerLabel();

                    if (remainingSeconds <= 0) {
                        stopCountdown();
                        onTimeUp();
                    }
                })
        );

        countdown.setCycleCount(Timeline.INDEFINITE);
        countdown.play();
    }

    private void updateTimerLabel() {
        int minutes = Math.max(remainingSeconds, 0) / 60;
        int seconds = Math.max(remainingSeconds, 0) % 60;

        timerLabel.setText(String.format("%02d:%02d", minutes, seconds));
    }

    /** Timer di layar habis: minta service mengedaluwarsakan pesanan. */
    private void onTimeUp() {
        try {
            if (!orderService.expire(orderId)) {
                // Jam database belum melewati batas (selisih di bawah 1 detik):
                // sinkronkan ulang sisa waktu lalu coba lagi.
                OrderSummary order = orderService.getOrderSummary(orderId, Session.getUserId());
                remainingSeconds = Math.max(1, order.getRemainingSeconds());
                startCountdown();
                return;
            }
        } catch (ServiceException e) {
            AlertHelper.error("Error", e.getMessage());
            return;
        }

        disablePayment();
        AlertHelper.info("Waktu Habis",
                "Pesanan kedaluwarsa. Kuota tiket telah dikembalikan.");
    }

    @FXML
    private void handlePayment() {
        PaymentMethod method = paymentMethodCombo.getValue();

        if (method == null) {
            AlertHelper.warn("Peringatan", "Pilih metode pembayaran terlebih dahulu!");
            return;
        }

        try {
            String ticketCode = paymentService.pay(orderId, Session.getUserId(), method);

            stopCountdown();
            disablePayment();

            AlertHelper.info(
                    "Pembayaran Berhasil!",
                    "Pembayaran berhasil disimulasikan.\n\n"
                            + "Order ID: " + orderId
                            + "\nE-Ticket: " + ticketCode);

        } catch (OrderExpiredException e) {
            stopCountdown();
            disablePayment();
            AlertHelper.info("Waktu Habis", e.getMessage());

        } catch (OrderException e) {
            // Pesanan tidak bisa dibayar lagi (sudah paid/dibatalkan/dll).
            stopCountdown();
            disablePayment();
            AlertHelper.info("Informasi", e.getMessage());

        } catch (ServiceException e) {
            AlertHelper.error("Pembayaran gagal", e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        try {
            OrderStatus result = orderService.cancel(orderId, Session.getUserId());

            stopCountdown();
            disablePayment();

            if (result == OrderStatus.EXPIRED) {
                AlertHelper.info("Waktu Habis",
                        "Batas pembayaran sudah lewat. Kuota tiket dikembalikan.");
            } else {
                AlertHelper.info("Berhasil",
                        "Pesanan dibatalkan dan kuota dikembalikan.");
            }

        } catch (OrderException e) {
            AlertHelper.info("Informasi", e.getMessage());

        } catch (ServiceException e) {
            AlertHelper.error("Gagal membatalkan pesanan", e.getMessage());
        }
    }

    private void stopCountdown() {
        if (countdown != null) {
            countdown.stop();
        }
    }

    private void disablePayment() {
        paymentMethodCombo.setDisable(true);
        timerLabel.setText("SELESAI");
    }

    @FXML
    public void openDashboard(ActionEvent actionEvent) {
        // Hentikan timer agar tidak berjalan di halaman lain.
        stopCountdown();
        SceneNavigator.goTo(timerLabel, "dashboard-view",
                "Encore Tix - Dashboard");
    }
}