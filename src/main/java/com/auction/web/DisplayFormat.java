package com.auction.web;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;


@Component("fmt")
public class DisplayFormat {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public String dateTime(Instant value) {
        return value == null ? "" : DATE_TIME.format(value.atZone(ZoneId.systemDefault()));
    }
}