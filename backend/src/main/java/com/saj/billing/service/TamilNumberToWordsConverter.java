package com.saj.billing.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * Converts numbers into Tamil words for currency representation.
 * Standard Indian numbering system: Ones, Tens, Hundreds, Thousands, Lakhs, Crores.
 */
@Component
public class TamilNumberToWordsConverter {

    private static final String[] ONES = {
        "", "ஒன்று", "இரண்டு", "மூன்று", "நான்கு", "ஐந்து", "ஆறு", "ஏழு", "எட்டு", "ஒன்பது"
    };

    private static final String[] TEENS = {
        "பத்து", "பதினொன்று", "பன்னிரண்டு", "பதிமூன்று", "பதினான்கு",
        "பதினைந்து", "பதினாறு", "பதினேழு", "பதினெட்டு", "பத்தொன்பது"
    };

    private static final String[] TENS_PREFIX = {
        "", "", "இருபத்து ", "முப்பத்து ", "நாற்பத்து ", "ஐம்பத்து ",
        "அறுபத்து ", "எழுபத்து ", "எண்பத்து ", "தொண்ணூற்று "
    };

    private static final String[] TENS_EXACT = {
        "", "பத்து", "இருபது", "முப்பது", "நாற்பது", "ஐம்பது",
        "அறுபது", "எழுபது", "எண்பது", "தொண்ணூறு"
    };

    private static final String[] HUNDREDS_EXACT = {
        "", "நூறு", "இருநூறு", "முந்நூறு", "நாநூறு", "ஐந்நூறு",
        "அறுநூறு", "எழுநூறு", "எண்ணூறு", "தொள்ளாயிரம்"
    };

    private static final String[] HUNDREDS_PREFIX = {
        "", "நூற்று ", "இருநூற்று ", "முந்நூற்று ", "நாநூற்று ", "ஐந்நூற்று ",
        "அறுநூற்று ", "எழுநூற்று ", "எண்ணூற்று ", "தொள்ளாயிரத்து "
    };

    public String convertToTamilWords(BigDecimal amount) {
        if (amount == null) {
            return "பூஜ்ஜியம் ரூபாய் மட்டும்";
        }
        BigInteger wholePart = amount.toBigInteger();
        if (wholePart.equals(BigInteger.ZERO)) {
            return "பூஜ்ஜியம் ரூபாய் மட்டும்";
        }

        String words = convertNumber(wholePart.longValue());
        return words.replaceAll("\\s+", " ").trim() + " ரூபாய் மட்டும்";
    }

    public String convertNumber(long n) {
        if (n == 0) {
            return "பூஜ்ஜியம்";
        }
        if (n < 0) {
            return "மைனஸ் " + convertNumber(-n);
        }

        StringBuilder sb = new StringBuilder();

        // Crores (1,00,00,000)
        if (n >= 10000000L) {
            long crores = n / 10000000L;
            sb.append(convertNumber(crores)).append(" கோடி ");
            n %= 10000000L;
        }

        // Lakhs (1,00,000)
        if (n >= 100000L) {
            long lakhs = n / 100000L;
            if (lakhs == 1) {
                sb.append("ஒரு லட்சம் ");
            } else {
                sb.append(convertUnderHundred((int) lakhs)).append(" லட்சம் ");
            }
            n %= 100000L;
        }

        // Thousands (1,00,0)
        if (n >= 1000L) {
            long thousands = n / 1000L;
            long remAfterThousands = n % 1000L;
            if (remAfterThousands == 0) {
                sb.append(convertThousandsExact((int) thousands)).append(" ");
            } else {
                sb.append(convertThousandsPrefix((int) thousands));
            }
            n = remAfterThousands;
        }

        // Hundreds (100)
        if (n >= 100) {
            int h = (int) (n / 100);
            int rem = (int) (n % 100);
            if (rem == 0) {
                sb.append(HUNDREDS_EXACT[h]).append(" ");
            } else {
                sb.append(HUNDREDS_PREFIX[h]);
            }
            n %= 100;
        }

        // Remainder under 100
        if (n > 0) {
            sb.append(convertUnderHundred((int) n)).append(" ");
        }

        return sb.toString().trim();
    }

    private String convertThousandsExact(int thousands) {
        if (thousands == 1) {
            return "ஆயிரம்";
        }
        String s = convertUnderHundred(thousands);
        if (s.endsWith("ஒன்று")) {
            return s.substring(0, s.length() - 5) + "ஓராயிரம்";
        } else if (s.endsWith("இரண்டு")) {
            return s.substring(0, s.length() - 6) + "இரண்டாயிரம்";
        } else if (s.endsWith("மூன்று")) {
            return s.substring(0, s.length() - 6) + "மூன்றாயிரம்";
        } else if (s.endsWith("நான்கு")) {
            return s.substring(0, s.length() - 6) + "நான்காயிரம்";
        } else if (s.endsWith("ஐந்து")) {
            return s.substring(0, s.length() - 5) + "ஐந்தாயிரம்";
        } else if (s.endsWith("ஆறு")) {
            return s.substring(0, s.length() - 3) + "ஆறாயிரம்";
        } else if (s.endsWith("ஏழு")) {
            return s.substring(0, s.length() - 3) + "ஏழாயிரம்";
        } else if (s.endsWith("எட்டு")) {
            return s.substring(0, s.length() - 4) + "எட்டாயிரம்";
        } else if (s.endsWith("ஒன்பது")) {
            return s.substring(0, s.length() - 6) + "ஒன்பதாயிரம்";
        } else if (s.endsWith("பத்து")) {
            return s.substring(0, s.length() - 5) + "பத்தாயிரம்";
        } else if (s.endsWith("இருபது")) {
            return s.substring(0, s.length() - 6) + "இருபதாயிரம்";
        } else if (s.endsWith("முப்பது")) {
            return s.substring(0, s.length() - 7) + "முப்பதாயிரம்";
        } else if (s.endsWith("நாற்பது")) {
            return s.substring(0, s.length() - 7) + "நாற்பதாயிரம்";
        } else if (s.endsWith("ஐம்பது")) {
            return s.substring(0, s.length() - 6) + "ஐம்பதாயிரம்";
        }
        return s + " ஆயிரம்";
    }

    private String convertThousandsPrefix(int thousands) {
        if (thousands == 1) {
            return "ஆயிரத்து ";
        }
        String s = convertUnderHundred(thousands);
        if (s.endsWith("ஐந்து")) {
            return s.substring(0, s.length() - 5) + "ஐந்தாயிரத்து ";
        } else if (s.endsWith("ஒன்று")) {
            return s.substring(0, s.length() - 5) + "ஓராயிரத்து ";
        } else if (s.endsWith("இரண்டு")) {
            return s.substring(0, s.length() - 6) + "இரண்டாயிரத்து ";
        } else if (s.endsWith("மூன்று")) {
            return s.substring(0, s.length() - 6) + "மூன்றாயிரத்து ";
        } else if (s.endsWith("நான்கு")) {
            return s.substring(0, s.length() - 6) + "நான்காயிரத்து ";
        } else if (s.endsWith("ஆறு")) {
            return s.substring(0, s.length() - 3) + "ஆறாயிரத்து ";
        } else if (s.endsWith("ஏழு")) {
            return s.substring(0, s.length() - 3) + "ஏழாயிரத்து ";
        } else if (s.endsWith("எட்டு")) {
            return s.substring(0, s.length() - 4) + "எட்டாயிரத்து ";
        } else if (s.endsWith("ஒன்பது")) {
            return s.substring(0, s.length() - 6) + "ஒன்பதாயிரத்து ";
        } else if (s.endsWith("பத்து")) {
            return s.substring(0, s.length() - 5) + "பத்தாயிரத்து ";
        } else if (s.endsWith("இருபது")) {
            return s.substring(0, s.length() - 6) + "இருபதாயிரத்து ";
        } else if (s.endsWith("முப்பது")) {
            return s.substring(0, s.length() - 7) + "முப்பதாயிரத்து ";
        } else if (s.endsWith("நாற்பது")) {
            return s.substring(0, s.length() - 7) + "நாற்பதாயிரத்து ";
        } else if (s.endsWith("ஐம்பது")) {
            return s.substring(0, s.length() - 6) + "ஐம்பதாயிரத்து ";
        }
        return s + " ஆயிரத்து ";
    }

    private String convertUnderHundred(int n) {
        if (n < 10) {
            return ONES[n];
        } else if (n < 20) {
            return TEENS[n - 10];
        } else {
            int tens = n / 10;
            int ones = n % 10;
            if (ones == 0) {
                return TENS_EXACT[tens];
            } else {
                return TENS_PREFIX[tens] + ONES[ones];
            }
        }
    }
}
