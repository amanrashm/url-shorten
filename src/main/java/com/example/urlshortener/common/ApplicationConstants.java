package com.example.urlshortener.common;

public final class ApplicationConstants {

    private ApplicationConstants() {}

    public static final String BASE_SHORT_URL = "http://localhost:8080/u/";
    public static final String BASE62_CHARSET =
            "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    public static final int TOP_DOMAIN_LIMIT = 3;
}