package view;

import dao.KendaraanDAO;
import dao.KendaraanDAOImpl;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import model.Kendaraan;
import model.Mobil;
import model.Motor;
import util.Theme;
import util.Validator;
import javax.swing.SwingWorker;
import javax.swing.JProgressBar;
import java.util.concurrent.ExecutionException;

public class PanelKendaraan extends JPanel {

    private final KendaraanDAO kendaraanDAO =
            new KendaraanDAOImpl();

    private final JTextField txtPlat = new JTextField();
    private final JTextField txtMerek = new JTextField();
    private final JTextField txtHarga = new JTextField();
    private final JTextField txtCari = new JTextField(20);

    private final JComboBox<String> cmbJenis =
            new JComboBox<>(
                new String[]{
                    Kendaraan.MOBIL,
                    Kendaraan.MOTOR
                }
            );

    private final JComboBox<String> cmbStatus =
            new JComboBox<>(
                new String[]{
                    Kendaraan.TERSEDIA,
                    Kendaraan.DISEWA,
                    Kendaraan.SERVIS
                }
            );

    private final DefaultTableModel modelTabel =
            new DefaultTableModel(
                new Object[]{
                    "ID",
                    "Plat",
                    "Merek",
                    "Jenis",
                    "Harga Per Hari",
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

    private int idTerpilih = 0;

    private final JProgressBar progressBar = new JProgressBar();
    private SwingWorker<List<Kendaraan>, Void> worker;

    public PanelKendaraan() {

        setLayout(new BorderLayout(12, 12));
        setBackground(Theme.CREAM);

        setBorder(
            BorderFactory.createEmptyBorder(
                24, 28, 24, 28
            )
        );

        tabel.setRowHeight(30);
        tabel.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        tabel.setFont(Theme.FONT_BODY);
        tabel.getTableHeader().setFont(Theme.FONT_BOLD);
        tabel.getTableHeader().setBackground(Theme.NAVY);
        tabel.getTableHeader().setForeground(Theme.WHITE);
        tabel.getTableHeader().setReorderingAllowed(false);
        tabel.setSelectionBackground(Theme.AMBER);
        tabel.setFillsViewportHeight(true);

        styleField(txtPlat);
        styleField(txtMerek);
        styleField(txtHarga);
        styleField(txtCari);

        cmbJenis.setFont(Theme.FONT_BODY);
        cmbStatus.setFont(Theme.FONT_BODY);

        add(buatPanelAtas(), BorderLayout.NORTH);

        JPanel panelTabel = new JPanel(
            new BorderLayout(8, 8)
        );

        panelTabel.setOpaque(false);

        panelTabel.add(
            buatPanelPencarian(),
            BorderLayout.NORTH
        );

        panelTabel.add(
            new JScrollPane(tabel),
            BorderLayout.CENTER
        );

        progressBar.setIndeterminate(true);
        progressBar.setStringPainted(true);
        progressBar.setString("Memuat data kendaraan...");
        progressBar.setVisible(false);

        panelTabel.add(progressBar, BorderLayout.SOUTH);

        add(panelTabel, BorderLayout.CENTER);

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                pilihBaris();
            }
        });

        muatData();
    }

    private JPanel buatPanelAtas() {

        JPanel utama = new JPanel(new BorderLayout(8, 12));
        utama.setBackground(Theme.CREAM);

        JLabel judul = new JLabel("Manajemen Kendaraan");
        judul.setFont(Theme.FONT_TITLE);
        judul.setForeground(Theme.TEXT);

        utama.add(judul, BorderLayout.NORTH);

        JPanel form = new JPanel(
            new GridLayout(2, 5, 10, 6)
        );

        form.setBackground(Theme.CREAM);

        form.add(label("Plat Nomor"));
        form.add(label("Merek"));
        form.add(label("Jenis"));
        form.add(label("Harga Per Hari"));
        form.add(label("Status"));

        form.add(txtPlat);
        form.add(txtMerek);
        form.add(cmbJenis);
        form.add(txtHarga);
        form.add(cmbStatus);

        utama.add(form, BorderLayout.CENTER);

        JPanel tombol = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 4)
        );

        tombol.setBackground(Theme.CREAM);

        JButton btnTambah = buatTombol("Tambah");
        JButton btnUbah = buatTombol("Ubah");
        JButton btnHapus = buatTombol("Hapus");
        JButton btnUbahStatus = buatTombol("Ubah Status");
        JButton btnBersihkan = buatTombol("Bersihkan");
        JButton btnMuat = buatTombol("Muat Ulang");

        btnTambah.addActionListener(e -> tambahKendaraan());
        btnUbah.addActionListener(e -> ubahKendaraan());
        btnHapus.addActionListener(e -> hapusKendaraan());
        btnUbahStatus.addActionListener(e -> ubahStatus());
        btnBersihkan.addActionListener(e -> bersihkanForm());
        btnMuat.addActionListener(e -> muatData());

        tombol.add(btnTambah);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnUbahStatus);
        tombol.add(btnBersihkan);
        tombol.add(btnMuat);

        utama.add(tombol, BorderLayout.SOUTH);

        return utama;
    }

    private JPanel buatPanelPencarian() {

        JPanel panel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 4)
        );

        panel.setBackground(Theme.CREAM);

        JButton btnCari = buatTombol("Cari");
        JButton btnSemua = buatTombol("Tampilkan Semua");

        panel.add(label("Cari Plat / Merek / Status:"));
        panel.add(txtCari);
        panel.add(btnCari);
        panel.add(btnSemua);

        btnCari.addActionListener(e -> cariKendaraan());

        txtCari.addActionListener(e -> cariKendaraan());

        btnSemua.addActionListener(e -> muatData());

        return panel;
    }

    private JLabel label(String teks) {

        JLabel l = new JLabel(teks);

        l.setFont(Theme.FONT_SMALL);
        l.setForeground(Theme.TEXT);

        return l;
    }

    private void styleField(JTextField field) {

        field.setFont(Theme.FONT_BODY);

        field.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
            )
        );
    }

    private JButton buatTombol(String teks) {

        JButton b = new JButton(teks);

        b.setFont(Theme.FONT_BOLD);
        b.setBackground(Theme.NAVY);
        b.setForeground(Theme.WHITE);
        b.setFocusPainted(false);

        return b;
    }

    private Kendaraan ambilDataForm(int id) {

        String plat = txtPlat.getText().trim().toUpperCase();
        String merek = txtMerek.getText().trim();
        String harga = txtHarga.getText().trim();

        String jenis = (String) cmbJenis.getSelectedItem();
        String status = (String) cmbStatus.getSelectedItem();

        if (!Validator.wajibDiisi(plat)) {
            pesanError("Plat nomor wajib diisi.");
            txtPlat.requestFocus();
            return null;
        }

        if (!Validator.wajibDiisi(merek)) {
            pesanError("Merek kendaraan wajib diisi.");
            txtMerek.requestFocus();
            return null;
        }

        if (!Validator.wajibDiisi(harga)) {
            pesanError("Harga sewa wajib diisi.");
            txtHarga.requestFocus();
            return null;
        }

        if (!Validator.platValid(plat)) {
            pesanError("Format plat nomor tidak valid. Contoh: B 1234 ABC.");
            txtPlat.requestFocus();
            return null;
        }

        if (!harga.matches("[0-9]+(\\.[0-9]{1,2})?")
                || !Validator.angkaPositif(harga)) {
            pesanError("Harga harus berupa angka lebih dari nol.");
            txtHarga.requestFocus();
            return null;
        }

        if (!Kendaraan.MOBIL.equals(jenis) && !Kendaraan.MOTOR.equals(jenis)) {
            pesanError("Pilih jenis kendaraan yang valid.");
            cmbJenis.requestFocusInWindow();
            return null;
        }

        if (!statusValid(status)) {
            pesanError("Pilih status kendaraan yang valid.");
            cmbStatus.requestFocusInWindow();
            return null;
        }

        try {

            BigDecimal hargaPerHari = new BigDecimal(harga);

            Kendaraan kendaraan;

            if (Kendaraan.MOBIL.equals(jenis)) {

                kendaraan = new Mobil(
                    plat,
                    merek,
                    hargaPerHari,
                    status
                );

            } else {

                kendaraan = new Motor(
                    plat,
                    merek,
                    hargaPerHari,
                    status
                );
            }

            kendaraan.setIdKendaraan(id);

            return kendaraan;

        } catch (Exception ex) {

            pesanError("Data kendaraan tidak valid: " + ex.getMessage());

            return null;
        }
    }

    public void muatData() {
        txtCari.setText("");
        muatDataAsync("");
    }

    private void cariKendaraan() {
        muatDataAsync(txtCari.getText().trim());
    }

    private void muatDataAsync(String kataKunci) {
        if (worker != null) {
            worker.cancel(true);
        }

        progressBar.setVisible(true);
        tabel.setEnabled(false);
        txtPlat.setEnabled(false);
        txtMerek.setEnabled(false);
        txtHarga.setEnabled(false);
        cmbJenis.setEnabled(false);
        cmbStatus.setEnabled(false);

        worker = new SwingWorker<List<Kendaraan>, Void>() {
            @Override
            protected List<Kendaraan> doInBackground() throws SQLException {
                return kataKunci.isEmpty()
                    ? kendaraanDAO.ambilSemua()
                    : kendaraanDAO.cari(kataKunci);
            }

            @Override
            protected void done() {
                if (worker != this) {
                    return;
                }
                String kesalahan = null;
                try {
                    if (!isCancelled()) {
                        tampilkanData(get());
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    kesalahan = "Proses memuat data terganggu.";
                } catch (ExecutionException ex) {
                    kesalahan = "Gagal memuat data kendaraan. Periksa koneksi database.";
                } finally {
                    progressBar.setVisible(false);
                    tabel.setEnabled(true);
                    txtPlat.setEnabled(true);
                    txtMerek.setEnabled(true);
                    txtHarga.setEnabled(true);
                    cmbJenis.setEnabled(true);
                    cmbStatus.setEnabled(true);
                    worker = null;
                }
                if (kesalahan != null) {
                    pesanError(kesalahan);
                }
            }
        };
        worker.execute();
    }

    private void tampilkanData(List<Kendaraan> daftar) {

        bersihkanForm();

        modelTabel.setRowCount(0);

        for (Kendaraan k : daftar) {

            modelTabel.addRow(
                new Object[]{
                    k.getIdKendaraan(),
                    k.getPlat(),
                    k.getMerek(),
                    k.getJenis(),
                    k.getHargaPerHari().toPlainString(),
                    k.getStatus()
                }
            );
        }
    }

    private void tambahKendaraan() {
        if (worker != null) {
            pesanError("Data sedang dimuat. Silakan coba kembali.");
            return;
        }


        try {

            Kendaraan kendaraan = ambilDataForm(0);

            if (kendaraan == null) {
                return;
            }

            if (kendaraanDAO.platSudahDigunakan(
                    kendaraan.getPlat(), 0)) {

                pesanError("Plat nomor sudah digunakan kendaraan lain.");
                txtPlat.requestFocus();
                return;
            }

            if (kendaraanDAO.tambah(kendaraan)) {

                pesan("Data kendaraan berhasil ditambahkan.");

                bersihkanForm();
                muatData();

            } else {

                pesanError("Data kendaraan gagal ditambahkan.");
            }

        } catch (SQLException ex) {

            pesanError(
                "Gagal menambahkan kendaraan: "
                + ex.getMessage()
            );
        }
    }

    private void ubahKendaraan() {
        if (worker != null) {
            pesanError("Data sedang dimuat. Silakan coba kembali.");
            return;
        }


        if (idTerpilih == 0) {

            pesanError("Pilih kendaraan yang ingin diubah.");
            return;
        }

        try {

            Kendaraan kendaraan = ambilDataForm(idTerpilih);

            if (kendaraan == null) {
                return;
            }

            if (kendaraanDAO.platSudahDigunakan(
                    kendaraan.getPlat(), idTerpilih)) {

                pesanError("Plat nomor sudah digunakan kendaraan lain.");
                txtPlat.requestFocus();
                return;
            }

            if (kendaraanDAO.ubah(kendaraan)) {

                pesan("Data kendaraan berhasil diubah.");

                bersihkanForm();
                muatData();

            } else {

                pesanError("Data kendaraan gagal diubah.");
            }

        } catch (SQLException ex) {

            pesanError(
                "Gagal mengubah kendaraan: "
                + ex.getMessage()
            );
        }
    }

    private void hapusKendaraan() {
        if (worker != null) {
            pesanError("Data sedang dimuat. Silakan coba kembali.");
            return;
        }


        if (idTerpilih == 0) {

            pesanError("Pilih kendaraan yang ingin dihapus.");
            return;
        }

        int pilih = JOptionPane.showConfirmDialog(
            this,
            "Apakah kamu yakin ingin menghapus kendaraan ini?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION
        );

        if (pilih != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            if (kendaraanDAO.hapus(idTerpilih)) {

                pesan("Data kendaraan berhasil dihapus.");

                bersihkanForm();
                muatData();

            } else {

                pesanError("Data kendaraan gagal dihapus.");
            }

        } catch (SQLException ex) {

            pesanError(
                "Kendaraan tidak dapat dihapus. "
                + "Data mungkin sudah digunakan dalam transaksi atau servis."
            );
        }
    }

    private void ubahStatus() {
        if (worker != null) {
            pesanError("Data sedang dimuat. Silakan coba kembali.");
            return;
        }


        if (idTerpilih == 0) {

            pesanError("Pilih kendaraan terlebih dahulu.");
            return;
        }

        String status = (String) cmbStatus.getSelectedItem();

        if (!statusValid(status)) {
            pesanError("Pilih status kendaraan yang valid.");
            cmbStatus.requestFocusInWindow();
            return;
        }

        try {

            if (kendaraanDAO.ubahStatus(idTerpilih, status)) {

                pesan("Status kendaraan berhasil diubah.");

                bersihkanForm();
                muatData();

            } else {

                pesanError("Status kendaraan gagal diubah.");
            }

        } catch (SQLException ex) {

            pesanError(
                "Gagal mengubah status: "
                + ex.getMessage()
            );
        }
    }

    private void pilihBaris() {

        int baris = tabel.getSelectedRow();

        if (baris == -1) {
            idTerpilih = 0;
            return;
        }

        int barisModel = tabel.convertRowIndexToModel(baris);

        idTerpilih = Integer.parseInt(
            modelTabel.getValueAt(barisModel, 0).toString()
        );

        txtPlat.setText(
            modelTabel.getValueAt(barisModel, 1).toString()
        );

        txtMerek.setText(
            modelTabel.getValueAt(barisModel, 2).toString()
        );

        cmbJenis.setSelectedItem(
            modelTabel.getValueAt(barisModel, 3).toString()
        );

        txtHarga.setText(
            modelTabel.getValueAt(barisModel, 4).toString()
        );

        cmbStatus.setSelectedItem(
            modelTabel.getValueAt(barisModel, 5).toString()
        );
    }

    private void bersihkanForm() {

        idTerpilih = 0;

        txtPlat.setText("");
        txtMerek.setText("");
        txtHarga.setText("");

        cmbJenis.setSelectedIndex(0);
        cmbStatus.setSelectedIndex(0);

        tabel.clearSelection();

        txtPlat.requestFocus();
    }

    private boolean statusValid(String status) {
        return Kendaraan.TERSEDIA.equals(status)
            || Kendaraan.DISEWA.equals(status)
            || Kendaraan.SERVIS.equals(status);
    }

    private void pesanError(String teks) {
        JOptionPane.showMessageDialog(
            this, teks, "Kesalahan Kendaraan", JOptionPane.ERROR_MESSAGE
        );
    }

    private void pesan(String teks) {

        JOptionPane.showMessageDialog(
            this,
            teks,
            "Informasi Kendaraan",
            JOptionPane.INFORMATION_MESSAGE
        );
    }
}