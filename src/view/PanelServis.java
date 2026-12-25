package view;

import dao.KendaraanDAO;
import dao.KendaraanDAOImpl;
import dao.ServisDAO;
import dao.ServisDAOImpl;

import model.Kendaraan;
import model.Servis;
import util.Theme;
import util.Validator;
import java.util.List;
import java.util.concurrent.ExecutionException;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class PanelServis extends JPanel {

    private final ServisDAO servisDAO =
            new ServisDAOImpl();

    private final KendaraanDAO kendaraanDAO =
            new KendaraanDAOImpl();

    private final Map<Integer, Kendaraan> daftarKendaraan =
            new LinkedHashMap<>();

    private final JComboBox<String> cmbKendaraan =
            new JComboBox<>();

    private final JTextField txtTanggal =
            new JTextField(LocalDate.now().toString());

    private final JTextField txtKeterangan =
            new JTextField();

    private final JTextField txtBiaya =
            new JTextField("0");

    private final DefaultTableModel modelTabel =
            new DefaultTableModel(
                new Object[]{
                    "ID",
                    "Plat",
                    "Merek",
                    "Tanggal Masuk",
                    "Tanggal Selesai",
                    "Biaya",
                    "Keterangan",
                    "Status"
                }, 0
            ) {
                @Override
                public boolean isCellEditable(
                        int row, int column) {
                    return false;
                }
            };

    private final JTable tabel = new JTable(modelTabel);

    private final JProgressBar progressBar = new JProgressBar();
    private SwingWorker<DataServis, Void> worker;
    private static class DataServis {
        final List<Kendaraan> kendaraan;
        final List<Servis> servis;
        DataServis(List<Kendaraan> kendaraan, List<Servis> servis) {
            this.kendaraan = kendaraan;
            this.servis = servis;
        }
    }

    public PanelServis() {

        setLayout(new BorderLayout(12, 12));
        setBackground(Theme.CREAM);

        setBorder(BorderFactory.createEmptyBorder(
            24, 28, 24, 28
        ));

        tabel.setFont(Theme.FONT_BODY);
        tabel.setRowHeight(30);
        tabel.setFillsViewportHeight(true);
        tabel.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        tabel.getTableHeader().setFont(Theme.FONT_BOLD);
        tabel.getTableHeader().setBackground(Theme.NAVY);
        tabel.getTableHeader().setForeground(Theme.WHITE);

        tabel.setSelectionBackground(Theme.AMBER);

        cmbKendaraan.setFont(Theme.FONT_BODY);
        txtTanggal.setFont(Theme.FONT_BODY);
        txtKeterangan.setFont(Theme.FONT_BODY);
        txtBiaya.setFont(Theme.FONT_BODY);

        add(buatPanelAtas(), BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        progressBar.setIndeterminate(true);
        progressBar.setStringPainted(true);
        progressBar.setString("Memuat data servis...");
        progressBar.setVisible(false);
        add(progressBar, BorderLayout.SOUTH);
    }

    private JPanel buatPanelAtas() {

        JPanel utama = new JPanel(
            new BorderLayout(8, 12)
        );

        utama.setBackground(Theme.CREAM);

        JLabel judul =
            new JLabel("Manajemen Servis Kendaraan");

        judul.setFont(Theme.FONT_TITLE);
        judul.setForeground(Theme.TEXT);

        utama.add(judul, BorderLayout.NORTH);

        JPanel form = new JPanel(
            new GridLayout(4, 2, 10, 8)
        );

        form.setBackground(Theme.CREAM);

        form.add(label("Kendaraan"));
        form.add(cmbKendaraan);

        form.add(label("Tanggal Masuk / Selesai"));
        form.add(txtTanggal);

        form.add(label("Keterangan Masuk Servis"));
        form.add(txtKeterangan);

        form.add(label("Biaya Akhir Servis (Rp)"));
        form.add(txtBiaya);

        utama.add(form, BorderLayout.CENTER);

        JPanel tombol = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 4)
        );

        tombol.setBackground(Theme.CREAM);

        JButton btnMasuk = buatTombol("Masuk Servis");
        JButton btnSelesai = buatTombol("Selesai Servis");
        JButton btnMuat = buatTombol("Muat Ulang");

        btnMasuk.addActionListener(e -> masukServis());
        btnSelesai.addActionListener(e -> selesaiServis());
        btnMuat.addActionListener(e -> muatData());

        tombol.add(btnMasuk);
        tombol.add(btnSelesai);
        tombol.add(btnMuat);

        utama.add(tombol, BorderLayout.SOUTH);

        return utama;
    }

    private JLabel label(String teks) {

        JLabel label = new JLabel(teks);

        label.setFont(Theme.FONT_BOLD);
        label.setForeground(Theme.TEXT);

        return label;
    }

    private JButton buatTombol(String teks) {

        return new RoundedButton(
            teks,
            Theme.NAVY,
            Theme.NAVY_SOFT,
            Theme.WHITE
        );
    }

    public void muatData() {
        if (worker != null) return;
        progressBar.setVisible(true);
        tabel.setEnabled(false);
        cmbKendaraan.setEnabled(false);
        worker = new SwingWorker<DataServis, Void>() {
            @Override
            protected DataServis doInBackground() throws Exception {
                return new DataServis(kendaraanDAO.ambilSemua(),
                        servisDAO.ambilSemua());
            }
            @Override
            protected void done() {
                try {
                    tampilkanData(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    pesanError("Pemuatan data terganggu.");
                } catch (ExecutionException e) {
                    pesanError("Gagal memuat data servis. Periksa koneksi database.");
                } finally {
                    worker = null;
                    progressBar.setVisible(false);
                    tabel.setEnabled(true);
                    cmbKendaraan.setEnabled(true);
                }
            }
        };
        worker.execute();
    }

    private void tampilkanData(DataServis data) {
            daftarKendaraan.clear();
            cmbKendaraan.removeAllItems();
            modelTabel.setRowCount(0);

            for (Kendaraan k : data.kendaraan) {

                daftarKendaraan.put(
                    k.getIdKendaraan(), k
                );

                cmbKendaraan.addItem(
                    k.getIdKendaraan() + " | "
                    + k.getPlat() + " | "
                    + k.getMerek() + " | "
                    + k.getStatus()
                );
            }

            for (Servis s : data.servis) {

                Kendaraan k = daftarKendaraan.get(
                    s.getIdKendaraan()
                );

                modelTabel.addRow(new Object[]{
                    s.getIdServis(),
                    k == null ? "-" : k.getPlat(),
                    k == null ? "-" : k.getMerek(),
                    s.getTanggalMasuk(),
                    s.getTanggalSelesai() == null
                        ? "-" : s.getTanggalSelesai(),
                    s.getBiaya(),
                    s.getKeterangan(),
                    s.isSelesai() ? "SELESAI" : "SERVIS"
                });
            }

    }

    private LocalDate validasiTanggal() {
        String teks = txtTanggal.getText().trim();
        if (!Validator.tanggalValid(teks)) {
            pesanError("Tanggal wajib valid dengan format YYYY-MM-DD.");
            txtTanggal.requestFocusInWindow();
            return null;
        }
        LocalDate tanggal = LocalDate.parse(teks);
        if (tanggal.isAfter(LocalDate.now())) {
            pesanError("Tanggal tidak boleh melebihi hari ini.");
            return null;
        }
        return tanggal;
    }

    private void masukServis() {
        if (worker != null) {
            pesanError("Data sedang dimuat. Silakan tunggu.");
            return;
        }

        try {

            String pilihan =
                (String) cmbKendaraan.getSelectedItem();

            if (pilihan == null) {

                pesanError("Pilih kendaraan terlebih dahulu.");
                return;
            }

            int idKendaraan = Integer.parseInt(
                pilihan.split("\\|")[0].trim()
            );

            LocalDate tanggal = validasiTanggal();
            if (tanggal == null) return;

            String keterangan =
                txtKeterangan.getText().trim();

            Kendaraan kendaraan = daftarKendaraan.get(idKendaraan);
            if (kendaraan == null || !Kendaraan.TERSEDIA.equals(kendaraan.getStatus())) {
                pesanError("Hanya kendaraan TERSEDIA yang boleh masuk servis.");
                return;
            }
            if (keterangan.isEmpty() || keterangan.length() > 200) {
                pesanError("Keterangan wajib diisi, maksimal 200 karakter.");
                txtKeterangan.requestFocusInWindow();
                return;
            }
            if (servisDAO.masukServis(
                    idKendaraan, tanggal, keterangan)) {

                pesan("Kendaraan berhasil masuk servis.");

                bersihkanForm();
                muatData();

            } else {

                pesanError(
                    "Hanya kendaraan TERSEDIA "
                    + "yang boleh masuk servis."
                );

                muatData();
            }

        } catch (Exception e) {

            pesanError("Gagal masuk servis: " + e.getMessage());
        }
    }

    private void selesaiServis() {
        if (worker != null) {
            pesanError("Data sedang dimuat. Silakan tunggu.");
            return;
        }

        int baris = tabel.getSelectedRow();

        if (baris == -1) {

            pesanError("Pilih data servis pada tabel.");
            return;
        }

        try {

            int barisModel =
                tabel.convertRowIndexToModel(baris);

            int idServis = Integer.parseInt(
                modelTabel.getValueAt(barisModel, 0)
                          .toString()
            );

            String status = modelTabel.getValueAt(
                barisModel, 7
            ).toString();

            if ("SELESAI".equals(status)) {

                pesanError("Servis tersebut sudah selesai.");
                return;
            }

            LocalDate tanggal = validasiTanggal();
            if (tanggal == null) return;

            LocalDate tanggalMasuk = LocalDate.parse(modelTabel.getValueAt(barisModel, 3).toString());
            if (tanggal.isBefore(tanggalMasuk)) {
                pesanError("Tanggal selesai tidak boleh sebelum tanggal masuk.");
                return;
            }
            String teksBiaya = txtBiaya.getText().trim();
            if (!teksBiaya.matches("[0-9]+(\\.[0-9]{1,2})?")) {
                pesanError("Biaya wajib berupa angka tidak negatif, maksimal dua desimal.");
                txtBiaya.requestFocusInWindow();
                return;
            }
            BigDecimal biaya = new BigDecimal(teksBiaya);
            if (biaya.compareTo(new BigDecimal("9999999999.99")) > 0) {
                pesanError("Biaya maksimal Rp9999999999.99.");
                return;
            }

            int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Selesaikan servis kendaraan ini?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION
            );

            if (konfirmasi != JOptionPane.YES_OPTION) {
                return;
            }

            if (servisDAO.selesaiServis(
                    idServis, tanggal, biaya)) {

                pesan(
                    "Servis selesai. "
                    + "Kendaraan kembali TERSEDIA."
                );

                bersihkanForm();
                muatData();

            } else {

                pesanError("Servis gagal diselesaikan.");
                muatData();
            }

        } catch (Exception e) {

            pesanError(
                "Gagal menyelesaikan servis: "
                + e.getMessage()
            );
        }
    }

    private void bersihkanForm() {

        txtTanggal.setText(LocalDate.now().toString());
        txtKeterangan.setText("");
        txtBiaya.setText("0");
        tabel.clearSelection();
    }

    private void pesanError(String teks) {
        JOptionPane.showMessageDialog(this, teks, "Kesalahan Servis", JOptionPane.ERROR_MESSAGE);
    }

    private void pesan(String teks) {

        JOptionPane.showMessageDialog(this, teks);
    }
}
