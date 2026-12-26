package util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

public class Validator {

    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("uuuu-MM-dd")
                    .withResolverStyle(ResolverStyle.STRICT);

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

    public static boolean noHpValid(String noHp) {
        return noHp != null && noHp.matches("[0-9]{1,15}");
    }

    public static boolean platValid(String plat) {
        return plat != null && plat.trim().toUpperCase()
                .matches("[A-Z]{1,2}\\s?[0-9]{1,4}\\s?[A-Z]{0,3}");
    }

    public static boolean tanggalValid(String tanggal) {
        if (!wajibDiisi(tanggal)) {
            return false;
        }
        try {
            LocalDate.parse(tanggal.trim(), FORMAT_TANGGAL);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static LocalDate parseTanggal(String tanggal) {
        return LocalDate.parse(tanggal.trim(), FORMAT_TANGGAL);
    }

    public static boolean tidakDiMasaLalu(LocalDate tanggal) {
        return tanggal != null && !tanggal.isBefore(LocalDate.now());
    }

    public static boolean rentangTanggalValid(LocalDate tglSewa, LocalDate tglKembali) {
        return tglSewa != null && tglKembali != null && !tglKembali.isBefore(tglSewa);
    }
}