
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
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import model.Kendaraan;
import model.Mobil;
import model.Motor;
import util.Theme;
import util.Validator;

public class PanelKendaraan extends JPanel {

    private final KendaraanDAO kendaraanDAO =
            new KendaraanDAOImpl();

    private final JTextField txtPlat = new JTextField();
    private final JTextField txtMerek = new JTextField();
    private final JTextField txtHarga = new JTextField();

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
        tabel.setSelectionBackground(Theme.AMBER);
        tabel.setFillsViewportHeight(true);

        styleField(txtPlat);
        styleField(txtMerek);
        styleField(txtHarga);

        cmbJenis.setFont(Theme.FONT_BODY);
        cmbStatus.setFont(Theme.FONT_BODY);

        add(buatPanelAtas(), BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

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
            pesan("Plat nomor wajib diisi.");
            txtPlat.requestFocus();
            return null;
        }

        if (!Validator.wajibDiisi(merek)) {
            pesan("Merek kendaraan wajib diisi.");
            txtMerek.requestFocus();
            return null;
        }

        if (!Validator.wajibDiisi(harga)) {
            pesan("Harga sewa wajib diisi.");
            txtHarga.requestFocus();
            return null;
        }

        if (!Validator.platValid(plat)) {
            pesan("Format plat nomor tidak valid.");
            txtPlat.requestFocus();
            return null;
        }

        if (!Validator.angkaPositif(harga)) {
            pesan("Harga harus berupa angka lebih dari nol.");
            txtHarga.requestFocus();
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

            pesan("Data kendaraan tidak valid: " + ex.getMessage());

            return null;
        }
    }

    private void muatData() {

        try {

            List<Kendaraan> daftar = kendaraanDAO.ambilSemua();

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

        } catch (SQLException ex) {

            pesan(
                "Gagal mengambil data kendaraan: "
                + ex.getMessage()
            );
        }
    }

    private void tambahKendaraan() {

        try {

            Kendaraan kendaraan = ambilDataForm(0);

            if (kendaraan == null) {
                return;
            }

            if (kendaraanDAO.platSudahDigunakan(
                    kendaraan.getPlat(), 0)) {

                pesan("Plat nomor sudah digunakan kendaraan lain.");
                txtPlat.requestFocus();
                return;
            }

            if (kendaraanDAO.tambah(kendaraan)) {

                pesan("Data kendaraan berhasil ditambahkan.");

                bersihkanForm();
                muatData();

            } else {

                pesan("Data kendaraan gagal ditambahkan.");
            }

        } catch (SQLException ex) {

            pesan(
                "Gagal menambahkan kendaraan: "
                + ex.getMessage()
            );
        }
    }

    private void ubahKendaraan() {

        if (idTerpilih == 0) {

            pesan("Pilih kendaraan yang ingin diubah.");
            return;
        }

        try {

            Kendaraan kendaraan = ambilDataForm(idTerpilih);

            if (kendaraan == null) {
                return;
            }

            if (kendaraanDAO.platSudahDigunakan(
                    kendaraan.getPlat(), idTerpilih)) {

                pesan("Plat nomor sudah digunakan kendaraan lain.");
                txtPlat.requestFocus();
                return;
            }

            if (kendaraanDAO.ubah(kendaraan)) {

                pesan("Data kendaraan berhasil diubah.");

                bersihkanForm();
                muatData();

            } else {

                pesan("Data kendaraan tidak ditemukan.");
            }

        } catch (SQLException ex) {

            pesan(
                "Gagal mengubah kendaraan: "
                + ex.getMessage()
            );
        }
    }

    private void hapusKendaraan() {

        if (idTerpilih == 0) {

            pesan("Pilih kendaraan yang ingin dihapus.");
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

                pesan("Data kendaraan tidak ditemukan.");
            }

        } catch (SQLException ex) {

            pesan(
                "Kendaraan tidak dapat dihapus. "
                + "Data mungkin sudah digunakan dalam transaksi atau servis."
            );
        }
    }

    private void ubahStatus() {

        if (idTerpilih == 0) {

            pesan("Pilih kendaraan terlebih dahulu.");
            return;
        }

        String status = (String) cmbStatus.getSelectedItem();

        try {

            if (kendaraanDAO.ubahStatus(idTerpilih, status)) {

                pesan("Status kendaraan berhasil diubah.");

                bersihkanForm();
                muatData();

            } else {

                pesan("Status kendaraan gagal diubah.");
            }

        } catch (SQLException ex) {

            pesan(
                "Gagal mengubah status: "
                + ex.getMessage()
            );
        }
    }

    private void pilihBaris() {

        int baris = tabel.getSelectedRow();

        if (baris == -1) {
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

    private void pesan(String teks) {

        JOptionPane.showMessageDialog(
            this,
            teks,
            "Informasi Kendaraan",
            JOptionPane.INFORMATION_MESSAGE
        );
    }
}
