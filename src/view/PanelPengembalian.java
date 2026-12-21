
package view;

import dao.PenyewaanDAO;
import dao.PenyewaanDAOImpl;
import dao.PengembalianDAO;
import dao.PengembalianDAOImpl;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import model.Penyewaan;
import service.PengembalianService;
import util.Theme;

/**
 * Panel untuk mencari penyewaan aktif dan memproses
 * pengembalian kendaraan.
 */
public class PanelPengembalian extends JPanel {

    private final PenyewaanDAO penyewaanDAO =
            new PenyewaanDAOImpl();

    private final PengembalianDAO pengembalianDAO =
            new PengembalianDAOImpl();

    private final PengembalianService service =
            new PengembalianService(pengembalianDAO);

    private final DefaultTableModel modelTabel =
            new DefaultTableModel(
                    new String[] {
                        "ID Sewa",
                        "Pelanggan",
                        "Kendaraan",
                        "Tanggal Sewa",
                        "Rencana Kembali",
                        "Status"
                    }, 0) {

        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };

    private final JTable tabel = new JTable(modelTabel);

    private final JTextField txtCari = new JTextField();

    public PanelPengembalian() {

        setLayout(new BorderLayout(12, 12));
        setBackground(Theme.CREAM);

        setBorder(BorderFactory.createEmptyBorder(
                24, 28, 24, 28));

        // Judul panel
        JLabel judul = new JLabel("Pengembalian Kendaraan");
        judul.setFont(Theme.FONT_TITLE);
        judul.setForeground(Theme.TEXT);

        // Tombol proses pengembalian
        RoundedButton btnProses = new RoundedButton(
                "Proses Pengembalian",
                Theme.AMBER,
                Theme.AMBER,
                Theme.NAVY);

        btnProses.addActionListener(
                e -> bukaFormPengembalian());

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);

        atas.add(judul, BorderLayout.WEST);
        atas.add(btnProses, BorderLayout.EAST);

        // Panel pencarian
        JPanel panelCari = new JPanel(new BorderLayout(8, 8));
        panelCari.setOpaque(false);

        JLabel lblCari = new JLabel(
                "Cari Nama Pelanggan / Plat Kendaraan:");

        lblCari.setForeground(Theme.TEXT);

        txtCari.setToolTipText(
                "Masukkan nama pelanggan atau plat kendaraan");

        txtCari.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.TEXT),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));

        panelCari.add(lblCari, BorderLayout.WEST);
        panelCari.add(txtCari, BorderLayout.CENTER);

        // Bagian atas panel
        JPanel bagianAtas = new JPanel(new GridLayout(2, 1, 0, 12));
        bagianAtas.setOpaque(false);

        bagianAtas.add(atas);
        bagianAtas.add(panelCari);

        add(bagianAtas, BorderLayout.NORTH);

        // Pengaturan tabel
        tabel.setRowHeight(28);
        tabel.setAutoCreateRowSorter(true);

        add(new JScrollPane(tabel), BorderLayout.CENTER);

        // Pencarian otomatis ketika pengguna mengetik
        txtCari.getDocument().addDocumentListener(
                new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                cariData();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                cariData();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                cariData();
            }
        });

        // Muat ulang data ketika panel dibuka
        addComponentListener(new java.awt.event.ComponentAdapter() {

            @Override
            public void componentShown(
                    java.awt.event.ComponentEvent e) {
                cariData();
            }
        });

        muatData();
    }

    /**
     * Memuat ulang daftar penyewaan berjalan.
     */
    private void muatData() {
        cariData();
    }

    /**
     * Menambahkan data ke tabel.
     * Data dari query daftar memiliki lima kolom,
     * sedangkan query pencarian memiliki enam kolom.
     */
    private void tambahBaris(Object[] baris) {

        Object status = baris.length > 5
                ? baris[5]
                : "BERJALAN";

        modelTabel.addRow(new Object[] {
            baris[0],
            baris[1],
            baris[2],
            baris[3],
            baris[4],
            status
        });
    }

    /**
     * Mencari penyewaan berdasarkan nama pelanggan
     * atau plat kendaraan.
     */
    private void cariData() {

        String kataKunci = txtCari.getText().trim();

        try {
            modelTabel.setRowCount(0);

            List<Object[]> daftar;

            if (kataKunci.isEmpty()) {
                daftar = penyewaanDAO.ambilPenyewaanBerjalan();
            } else {
                daftar = penyewaanDAO.cariPenyewaanBerjalan(
                        kataKunci);
            }

            for (Object[] baris : daftar) {
                tambahBaris(baris);
            }

        } catch (SQLException ex) {
            pesanError("Gagal mencari penyewaan: "
                    + ex.getMessage());
        }
    }

    /**
     * Membuka form pengembalian berdasarkan baris terpilih.
     */
    private void bukaFormPengembalian() {

        int baris = tabel.getSelectedRow();

        if (baris < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih penyewaan yang akan dikembalikan.",
                    "Informasi",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int barisModel = tabel.convertRowIndexToModel(baris);

        int idSewa = Integer.parseInt(
                modelTabel.getValueAt(barisModel, 0).toString());

        try {
            Penyewaan penyewaan =
                    penyewaanDAO.cariPenyewaanBerjalan(idSewa);

            if (penyewaan == null) {
                pesanError(
                        "Penyewaan sudah tidak berstatus BERJALAN.");

                cariData();
                return;
            }

            tampilkanForm(penyewaan);

        } catch (SQLException ex) {
            pesanError("Gagal mengambil data penyewaan: "
                    + ex.getMessage());
        }
    }

    /**
     * Menampilkan form pengembalian dan menghitung denda.
     */
    private void tampilkanForm(Penyewaan penyewaan) {

        JTextField txtTanggal = new JTextField(
                LocalDate.now().toString());

        JTextArea txtCatatan = new JTextArea(4, 25);
        txtCatatan.setLineWrap(true);
        txtCatatan.setWrapStyleWord(true);

        JLabel lblDenda = new JLabel();

        lblDenda.setFont(Theme.FONT_BOLD);
        lblDenda.setForeground(Theme.TEXT);

        // Perhitungan denda otomatis
        Runnable hitungDenda = () -> {

            try {
                LocalDate tanggalAktual = LocalDate.parse(
                        txtTanggal.getText().trim());

                if (tanggalAktual.isBefore(
                        penyewaan.getTanggalSewa())) {

                    lblDenda.setText(
                            "Tanggal tidak boleh sebelum tanggal sewa.");

                    return;
                }

                BigDecimal denda = service.hitungDenda(
                        penyewaan.getTanggalRencanaKembali(),
                        tanggalAktual);

                lblDenda.setText(
                        "Total Denda: Rp "
                        + denda.toPlainString());

            } catch (DateTimeParseException ex) {

                lblDenda.setText(
                        "Format tanggal harus yyyy-MM-dd.");

            } catch (IllegalArgumentException ex) {

                lblDenda.setText(ex.getMessage());
            }
        };

        // Pantau perubahan tanggal
        txtTanggal.getDocument().addDocumentListener(
                new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                hitungDenda.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                hitungDenda.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                hitungDenda.run();
            }
        });

        hitungDenda.run();

        JPanel form = new JPanel(new GridLayout(0, 1, 6, 6));

        form.add(new JLabel(
                "ID Penyewaan: " + penyewaan.getIdSewa()));

        form.add(new JLabel(
                "Tanggal Sewa: " + penyewaan.getTanggalSewa()));

        form.add(new JLabel(
                "Rencana Kembali: "
                + penyewaan.getTanggalRencanaKembali()));

        form.add(new JLabel(
                "Tanggal Aktual Kembali (yyyy-MM-dd):"));

        form.add(txtTanggal);
        form.add(lblDenda);

        form.add(new JLabel("Catatan Pengembalian:"));
        form.add(new JScrollPane(txtCatatan));

        int pilihan = JOptionPane.showConfirmDialog(
                this,
                form,
                "Konfirmasi Pengembalian",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (pilihan != JOptionPane.OK_OPTION) {
            return;
        }

        // Validasi tanggal sebelum menyimpan
        LocalDate tanggalAktual;

        try {
            tanggalAktual = LocalDate.parse(
                    txtTanggal.getText().trim());

            if (tanggalAktual.isBefore(
                    penyewaan.getTanggalSewa())) {

                pesanError(
                        "Tanggal kembali tidak boleh sebelum tanggal sewa.");

                return;
            }

        } catch (DateTimeParseException ex) {

            pesanError(
                    "Format tanggal harus yyyy-MM-dd.");

            return;
        }

        // Konfirmasi penyimpanan
        BigDecimal denda = service.hitungDenda(
                penyewaan.getTanggalRencanaKembali(),
                tanggalAktual);

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Simpan pengembalian kendaraan?\n\n"
                + "ID Penyewaan: " + penyewaan.getIdSewa()
                + "\nTanggal Kembali: " + tanggalAktual
                + "\nDenda: Rp " + denda.toPlainString(),
                "Konfirmasi Akhir",
                JOptionPane.YES_NO_OPTION);

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        // Simpan melalui service
        try {
            boolean berhasil = service.prosesPengembalian(
                    penyewaan,
                    tanggalAktual,
                    txtCatatan.getText());

            if (berhasil) {

                JOptionPane.showMessageDialog(
                        this,
                        "Pengembalian berhasil disimpan.\n"
                        + "Denda: Rp " + denda.toPlainString(),
                        "Berhasil",
                        JOptionPane.INFORMATION_MESSAGE);

                cariData();

            } else {

                pesanError(
                        "Pengembalian gagal. "
                        + "Penyewaan mungkin sudah selesai.");
            }

        } catch (SQLException ex) {

            pesanError(
                    "Gagal menyimpan pengembalian: "
                    + ex.getMessage());

        } catch (IllegalArgumentException ex) {

            pesanError(ex.getMessage());
        }
    }

    /**
     * Menampilkan pesan kesalahan.
     */
    private void pesanError(String pesan) {

        JOptionPane.showMessageDialog(
                this,
                pesan,
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}
