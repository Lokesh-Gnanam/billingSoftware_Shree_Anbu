package com.saj.billing;

import com.saj.billing.service.TamilNumberToWordsConverter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TamilNumberToWordsConverterTest {

    private final TamilNumberToWordsConverter converter = new TamilNumberToWordsConverter();

    @Test
    @DisplayName("Test Tamil conversion for common pawn amounts")
    void testTamilPawnAmounts() {
        assertEquals("பூஜ்ஜியம் ரூபாய் மட்டும்", converter.convertToTamilWords(BigDecimal.ZERO));
        assertEquals("ஐந்தாயிரம் ரூபாய் மட்டும்", converter.convertToTamilWords(new BigDecimal("5000")));
        assertEquals("பத்தாயிரம் ரூபாய் மட்டும்", converter.convertToTamilWords(new BigDecimal("10000")));
        assertEquals("ஒரு லட்சம் ரூபாய் மட்டும்", converter.convertToTamilWords(new BigDecimal("100000")));

        String words25500 = converter.convertToTamilWords(new BigDecimal("25500"));
        assertTrue(words25500.contains("இருபத்து ஐந்தாயிரத்து"));
        assertTrue(words25500.endsWith("ரூபாய் மட்டும்"));
    }
}

