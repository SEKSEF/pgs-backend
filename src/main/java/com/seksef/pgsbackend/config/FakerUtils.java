package com.seksef.pgsbackend.config;

import net.datafaker.Faker;

import java.util.List;
import java.util.Locale;
import java.util.Random;

public final class FakerUtils {

    private FakerUtils() {}

    public static final Faker  FAKER = new Faker(Locale.FRENCH);
    public static final Random RNG   = new Random(42L);

    /** +212 6XX XXX XXX — format mobile marocain */
    public static String mobilePhone() {
        int prefix = 6 + RNG.nextInt(2);
        return String.format("+212 %d%02d %03d %03d",
                prefix, RNG.nextInt(100), RNG.nextInt(1000), RNG.nextInt(1000));
    }

    /** +212 <cityCode> XX XX XX — format fixe marocain */
    public static String officePhone(String cityCode) {
        return String.format("+212 %s %02d %02d %02d",
                cityCode, RNG.nextInt(100), RNG.nextInt(100), RNG.nextInt(100));
    }

    public static String cvUrl(String studentNumber) {
        return "https://pgs.ma/cv/" + studentNumber.toLowerCase() + ".pdf";
    }

    public static String reportUrl(String studentNumber, int year) {
        return "https://pgs.ma/rapports/" + studentNumber.toLowerCase() + "_" + year + ".pdf";
    }

    public static <T> T pick(T[] array) {
        return array[RNG.nextInt(array.length)];
    }

    public static <T> T pick(List<T> list) {
        return list.get(RNG.nextInt(list.size()));
    }

    /** Inclusive on both ends */
    public static int between(int min, int max) {
        return min + RNG.nextInt(max - min + 1);
    }
}
