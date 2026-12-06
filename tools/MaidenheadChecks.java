import x.vladgba.gps.coords.Maidenhead;

import java.util.Random;

/** Run with production Maidenhead.java on a plain JDK. */
public final class MaidenheadChecks {
    private static void check(boolean value, String name) {
        if (!value) throw new AssertionError(name);
    }

    public static void main(String[] args) {
        check("JJ00aa".equals(Maidenhead.encode(0, 0, 6)), "equator and Greenwich");
        check("JO62qm".equals(Maidenhead.encode(52.52, 13.405, 6)), "Berlin known grid");
        check("RR99xx".equals(Maidenhead.encode(90, 180, 6)), "north-east limit");
        check("AA00aa".equals(Maidenhead.encode(-90, -180, 6)), "south-west limit");
        check(Maidenhead.decode("jo62QM")[0] > 52.5, "case-insensitive decode");
        check(Maidenhead.decode("SS00aa") == null, "invalid field rejected");
        check(Maidenhead.decode("AA00yy") == null, "invalid subsquare rejected");
        check(Maidenhead.decode("AA00aa1") == null, "odd length rejected");
        check(Maidenhead.encode(Double.NaN, 0, 6) == null, "invalid coordinate rejected");

        Random random = new Random(20261206);
        for (int length = 2; length <= 12; length += 2) {
            for (int i = 0; i < 1000; i++) {
                double lat = -90 + random.nextDouble() * 180;
                double lon = -180 + random.nextDouble() * 360;
                String code = Maidenhead.encode(lat, lon, length);
                double[] centre = Maidenhead.decode(code);
                check(code.equals(Maidenhead.encode(centre[0], centre[1], length)),
                        "cell centre round trip: " + code);
            }
        }
        System.out.println("Maidenhead checks passed");
    }
}
