package x.vladgba.gps.coords;

import java.util.Locale;

/** Maidenhead grid locators. Decoding returns the centre of the represented cell. */
public final class Maidenhead {
    private static final int[] RADIX = {18, 10, 24, 10, 24, 10};

    private Maidenhead() {
    }

    /** Encode a position using 2, 4, 6, 8, 10 or 12 characters. */
    public static String encode(double lat, double lon, int length) {
        if (!Double.isFinite(lat) || !Double.isFinite(lon) || lat < -90 || lat > 90
                || lon < -180 || lon > 180 || !validLength(length)) return null;
        // The north and east edges belong to the final cell, not a non-existent next one.
        double x = Math.min(lon + 180, Math.nextDown(360.0));
        double y = Math.min(lat + 90, Math.nextDown(180.0));
        double width = 360;
        double height = 180;
        StringBuilder result = new StringBuilder(length);
        for (int pair = 0; pair < length / 2; pair++) {
            int radix = RADIX[pair];
            width /= radix;
            height /= radix;
            int column = Math.min(radix - 1, (int) (x / width));
            int row = Math.min(radix - 1, (int) (y / height));
            int base = pair % 2 != 0 ? '0' : pair == 0 ? 'A' : 'a';
            result.append((char) (base + column));
            result.append((char) (base + row));
            x -= column * width;
            y -= row * height;
        }
        return result.toString();
    }

    /** Return the cell centre as {latitude, longitude}, or null for an invalid locator. */
    public static double[] decode(String locator) {
        if (locator == null) return null;
        String code = locator.trim().toUpperCase(Locale.ROOT);
        if (!validLength(code.length())) return null;
        double lon = -180;
        double lat = -90;
        double width = 360;
        double height = 180;
        for (int pair = 0; pair < code.length() / 2; pair++) {
            int radix = RADIX[pair];
            width /= radix;
            height /= radix;
            int base = pair % 2 == 0 ? 'A' : '0';
            int column = code.charAt(2 * pair) - base;
            int row = code.charAt(2 * pair + 1) - base;
            if (column < 0 || column >= radix || row < 0 || row >= radix) return null;
            lon += column * width;
            lat += row * height;
        }
        return new double[]{lat + height / 2, lon + width / 2};
    }

    public static boolean looksLike(String text) {
        return decode(text) != null;
    }

    private static boolean validLength(int length) {
        return length >= 2 && length <= 12 && length % 2 == 0;
    }
}
