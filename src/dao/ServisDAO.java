package dao;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import model.Servis;

public interface ServisDAO {

    List<Servis> ambilSemua() throws SQLException;

    boolean masukServis(
            int idKendaraan,
            LocalDate tanggalMasuk,
            String keterangan
    ) throws SQLException;

    boolean selesaiServis(
            int idServis,
            LocalDate tanggalSelesai,
            BigDecimal biaya
    ) throws SQLException;
}