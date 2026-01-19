package com.example.urlshortener.service;

import com.example.urlshortener.common.ApplicationConstants;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;

@Component
public class ShortCodeGenerator {

    private final AtomicLong sequenceCounter = new AtomicLong();

    public String generateNextCode() {
        long sequenceValue = sequenceCounter.incrementAndGet();
        StringBuilder encodedValue = new StringBuilder();

        while (sequenceValue > 0) {
            int index = (int) (sequenceValue % 62);
            encodedValue.append(ApplicationConstants.BASE62_CHARSET.charAt(index));
            sequenceValue /= 62;
        }

        return encodedValue.reverse().toString();
    }
}