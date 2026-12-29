package com.kpopticketing.model.entity;

import java.time.LocalDateTime;

public class Concert {

    private final int id;
    private final String name;
    private final String artist;
    private final String venue;
    private final LocalDateTime concertDate;
    private final String description;

    public Concert(int id, String name, String artist,
                   String venue, LocalDateTime concertDate, String description) {
        this.id = id;
        this.name = name;
        this.artist = artist;
        this.venue = venue;
        this.concertDate = concertDate;
        this.description = description;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getArtist() { return artist; }
    public String getVenue() { return venue; }
    public LocalDateTime getConcertDate() { return concertDate; }
    public String getDescription() { return description; }
}
