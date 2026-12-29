package com.kpopticketing.controller;

import javafx.scene.Cursor;
import com.kpopticketing.model.entity.Concert;
import javafx.fxml.FXML;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * Controller satu kartu konser (concert-card.fxml).
 *
 * Foto sampul (opsional): letakkan file di
 * src/main/resources/images/concerts/concert-{id}.jpg (atau .jpeg / .png).
 * Jika file tidak ada, kartu memakai warna dan inisial artis.
 */
public class ConcertCardController {

    private static final double COVER_WIDTH = 296;
    private static final double COVER_HEIGHT = 170;
    private static final int COLOR_VARIANTS = 4;
    private static final String[] IMAGE_EXTENSIONS = {"jpg", "jpeg", "png"};
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("id-ID"));

    @FXML private VBox cardRoot;
    @FXML private StackPane coverPane;
    @FXML private ImageView coverImage;
    @FXML private Label initialLabel;
    @FXML private Label dateBadge;
    @FXML private Label venueLabel;
    @FXML private Label titleLabel;
    @FXML private Label byLabel;

    private Concert concert;
    private Consumer<Concert> onSelect;

    @FXML
    public void initialize() {
        cardRoot.setCursor(Cursor.HAND);

        // Sudut atas foto ikut melengkung; sudut bawah terpotong oleh tinggi.
        Rectangle clip = new Rectangle(COVER_WIDTH, COVER_HEIGHT + 40);
        clip.setArcWidth(32);
        clip.setArcHeight(32);
        coverImage.setClip(clip);
    }

    public void setConcert(Concert concert, int index, Consumer<Concert> onSelect) {
        this.concert = concert;
        this.onSelect = onSelect;

        int variant = index % COLOR_VARIANTS;
        cardRoot.getStyleClass().add("accent-" + variant);
        coverPane.getStyleClass().add("cover-" + variant);

        venueLabel.setText(concert.getVenue());
        titleLabel.setText(concert.getName());
        byLabel.setText("Oleh " + concert.getArtist());

        dateBadge.setText(concert.getConcertDate() == null
                ? "TBA"
                : DATE_FORMAT.format(concert.getConcertDate()));

        String artist = concert.getArtist();
        initialLabel.setText(artist == null || artist.isBlank()
                ? "?"
                : artist.substring(0, 1).toUpperCase());

        loadCoverImage();
    }

    private void loadCoverImage() {
        for (String extension : IMAGE_EXTENSIONS) {
            URL url = getClass().getResource(
                    "/images/concerts/concert-" + concert.getId() + "." + extension);

            if (url != null) {
                showImage(url);
                return;
            }
        }
    }

    /** Menampilkan foto dengan perilaku "cover": memenuhi kotak, dipotong di tengah. */
    private void showImage(URL url) {
        Image image = new Image(url.toExternalForm());

        if (image.isError() || image.getWidth() == 0 || image.getHeight() == 0) {
            return;
        }

        double scale = Math.max(
                COVER_WIDTH / image.getWidth(),
                COVER_HEIGHT / image.getHeight());

        double viewWidth = COVER_WIDTH / scale;
        double viewHeight = COVER_HEIGHT / scale;

        coverImage.setImage(image);
        coverImage.setViewport(new Rectangle2D(
                (image.getWidth() - viewWidth) / 2,
                (image.getHeight() - viewHeight) / 2,
                viewWidth,
                viewHeight));

        coverImage.setVisible(true);
        coverImage.setManaged(true);
        initialLabel.setVisible(false);
    }

    @FXML
    private void handleClick() {
        if (onSelect != null) {
            onSelect.accept(concert);
        }
    }

    @FXML
    private void handleKey(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER || event.getCode() == KeyCode.SPACE) {
            handleClick();
        }
    }
}
