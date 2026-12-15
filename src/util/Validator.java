
package util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.math.BigDecimal;

public class Validator {

    public static boolean wajibDiisi(String nilai) {
        return nilai != null && !nilai.trim().isEmpty();
    }

    public static boolean angkaPositif(String nilai) {
        try {
            return new BigDecimal(nilai.trim()).signum() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean nikValid(String nik) {
        return nik != null && nik.matches("[0-9]{16}");
    }

    public static boolean platValid(String plat) {
        return plat != null && plat.trim().toUpperCase()
                .matches("[A-Z]{1,2}\\s?[0-9]{1,4}\\s?[A-Z]{0,3}");
    }

    public static boolean tanggalValid(String tanggal) {
        try {
            LocalDate.parse(tanggal,
                DateTimeFormatter.ofPattern("uuuu-MM-dd")
                    .withResolverStyle(ResolverStyle.STRICT));
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
