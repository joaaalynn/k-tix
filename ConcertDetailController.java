package com.kpopticketing.controller;

import com.kpopticketing.model.entity.Concert;
import com.kpopticketing.util.SceneNavigator;
import javafx.fxml.FXML;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Detail konser: informasi konser sebelum pengguna memilih kategori tiket. */
public class ConcertDetailController {

    private static final double POSTER_WIDTH = 440;
    private static final double POSTER_HEIGHT = 250;
    private static final Locale INDONESIA = Locale.forLanguageTag("id-ID");

    @FXML private Label nameLabel;
    @FXML private Label artistLabel;
    @FXML private Label dateLabel;
    @FXML private Label timeLabel;
    @FXML private Label venueLabel;
    @FXML private Label descriptionLabel;
    @FXML private Label initialLabel;
    @FXML private ImageView posterImage;

    private Concert concert;

    public void setConcert(Concert concert) {
        this.concert = concert;

        nameLabel.setText(concert.getName());
        artistLabel.setText(concert.getArtist());
        venueLabel.setText(concert.getVenue());

        if (concert.getConcertDate() == null) {
            dateLabel.setText("Tanggal menyusul");
            timeLabel.setText("Jam menyusul");
        } else {
            dateLabel.setText(concert.getConcertDate()
                    .format(DateTimeFormatter.ofPattern("dd MMM yyyy", INDONESIA)));
            timeLabel.setText(concert.getConcertDate()
                    .format(DateTimeFormatter.ofPattern("HH:mm")) + " WIB");
        }

        String description = concert.getDescription();
        descriptionLabel.setText(description == null || description.isBlank()
                ? "Belum ada deskripsi." : description);

        String artist = concert.getArtist();
        initialLabel.setText(artist == null || artist.isBlank()
                ? "?" : artist.substring(0, 1).toUpperCase());

        loadPoster();
    }

    /** Memakai foto yang sama dengan kartu konser: images/concerts/concert-{id}. */
    private void loadPoster() {
        for (String extension : new String[]{"jpg", "jpeg", "png"}) {
            URL url = getClass().getResource(
                    "/images/concerts/concert-" + concert.getId() + "." + extension);

            if (url == null) {
                continue;
            }

            Image image = new Image(url.toExternalForm());
            if (image.isError() || image.getWidth() == 0 || image.getHeight() == 0) {
                return;
            }

            // Penuhi kotak, lalu potong bagian tengah.
            double scale = Math.max(POSTER_WIDTH / image.getWidth(),
                    POSTER_HEIGHT / image.getHeight());
            double width = POSTER_WIDTH / scale;
            double height = POSTER_HEIGHT / scale;

            posterImage.setImage(image);
            posterImage.setViewport(new Rectangle2D(
                    (image.getWidth() - width) / 2,
                    (image.getHeight() - height) / 2,
                    width, height));
            posterImage.setFitWidth(POSTER_WIDTH);
            posterImage.setFitHeight(POSTER_HEIGHT);
            initialLabel.setVisible(false);
            return;
        }
    }

    @FXML
    private void handleChooseTicket() {
        TicketController controller =
                SceneNavigator.goTo(nameLabel, "ticket-view", "Pilih Tiket");

        if (controller != null) {
            controller.setConcert(concert);
        }
    }

    @FXML
    private void handleBack() {
        SceneNavigator.goTo(nameLabel, "dashboard-view", "Encore Tix - Dashboard");
    }
}
