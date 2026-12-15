
package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import dao.PelangganDAO;
import dao.PelangganDAOImpl;
import model.Pelanggan;
import util.Theme;
import util.Validator;

/**
 * Panel pengelolaan data pelanggan.
 * Menyediakan CRUD dan pencarian pelanggan.
 */
public class PanelPelanggan extends JPanel {

    private final PelangganDAO pelangganDAO =
            new PelangganDAOImpl();

    private JTextField txtNik;
    private JTextField txtNama;
    private JTextField txtNoHp;
    private JTextField txtAlamat;
    private JTextField txtCari;

    private JTable tabel;
    private DefaultTableModel modelTabel;

    private int idTerpilih = -1;

    public PanelPelanggan() {

        setLayout(new BorderLayout(12, 12));
        setBackground(Theme.CREAM);

        setBorder(
            BorderFactory.createEmptyBorder(24, 28, 24, 28)
        );

        buatTampilan();
        muatData();
    }

    private void buatTampilan() {

        // Judul panel
        JLabel judul = new JLabel("Data Pelanggan");
        judul.setFont(Theme.FONT_TITLE);
        judul.setForeground(Theme.TEXT);

        add(judul, BorderLayout.NORTH);

        // Panel tengah
        JPanel tengah = new JPanel(new BorderLayout(10, 10));
        tengah.setOpaque(false);

        // Form pelanggan
        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.setBackground(Theme.WHITE);

        form.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
            )
        );

        txtNik = new JTextField();
        txtNama = new JTextField();
        txtNoHp = new JTextField();
        txtAlamat = new JTextField();

        form.add(new JLabel("NIK (16 Digit)"));
        form.add(txtNik);

        form.add(new JLabel("Nama Pelanggan"));
        form.add(txtNama);

        form.add(new JLabel("Nomor HP"));
        form.add(txtNoHp);

        form.add(new JLabel("Alamat"));
        form.add(txtAlamat);

        tengah.add(form, BorderLayout.NORTH);

        // Tombol CRUD
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.setOpaque(false);

        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersihkan = new JButton("Bersihkan");

        tombol.add(btnTambah);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnBersihkan);

        tengah.add(tombol, BorderLayout.CENTER);

        // Panel pencarian
        JPanel pencarian = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pencarian.setOpaque(false);

        txtCari = new JTextField(25);

        JButton btnCari = new JButton("Cari");
        JButton btnTampilkan = new JButton("Tampilkan Semua");

        pencarian.add(new JLabel("Cari Nama / NIK:"));
        pencarian.add(txtCari);
        pencarian.add(btnCari);
        pencarian.add(btnTampilkan);

        tengah.add(pencarian, BorderLayout.SOUTH);

        add(tengah, BorderLayout.CENTER);

        // Tabel pelanggan
        String[] kolom = {
            "ID",
            "NIK",
            "Nama",
            "Nomor HP",
            "Alamat"
        };

        modelTabel = new DefaultTableModel(kolom, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabel = new JTable(modelTabel);

        tabel.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        tabel.setRowHeight(25);
        tabel.getTableHeader().setReorderingAllowed(false);

        JScrollPane scroll = new JScrollPane(tabel);

        JPanel panelTabel = new JPanel(new BorderLayout());
        panelTabel.setBackground(Theme.WHITE);

        panelTabel.setBorder(
            BorderFactory.createTitledBorder("Daftar Pelanggan")
        );

        panelTabel.add(scroll, BorderLayout.CENTER);

        add(panelTabel, BorderLayout.SOUTH);

        // Atur ukuran bagian tabel
        panelTabel.setPreferredSize(
            new java.awt.Dimension(0, 230)
        );

        // Aksi tombol
        btnTambah.addActionListener(e -> tambahPelanggan());

        btnUbah.addActionListener(e -> ubahPelanggan());

        btnHapus.addActionListener(e -> hapusPelanggan());

        btnBersihkan.addActionListener(e -> bersihkanForm());

        btnCari.addActionListener(e -> cariPelanggan());

        btnTampilkan.addActionListener(e -> {
            txtCari.setText("");
            muatData();
        });

        txtCari.addActionListener(e -> cariPelanggan());

        // Ketika baris tabel dipilih, isi form
        tabel.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });
    }

    private void muatData() {

        try {

            tampilkanData(pelangganDAO.semua());

        } catch (SQLException e) {

            tampilkanError(e);
        }
    }

    private void tampilkanData(java.util.List<Pelanggan> daftar) {

        modelTabel.setRowCount(0);

        for (Pelanggan p : daftar) {

            modelTabel.addRow(new Object[] {
                p.getIdPelanggan(),
                p.getNik(),
                p.getNama(),
                p.getNoHp(),
                p.getAlamat()
            });
        }

        idTerpilih = -1;
    }

    private void tambahPelanggan() {

        if (!validasiForm()) {
            return;
        }

        Pelanggan pelanggan = new Pelanggan(
            txtNik.getText().trim(),
            txtNama.getText().trim(),
            txtNoHp.getText().trim(),
            txtAlamat.getText().trim()
        );

        try {

            pelangganDAO.tambah(pelanggan);

            JOptionPane.showMessageDialog(
                this,
                "Data pelanggan berhasil ditambahkan."
            );

            bersihkanForm();
            muatData();

        } catch (SQLException e) {

            tampilkanError(e);
        }
    }

    private void ubahPelanggan() {

        if (idTerpilih == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Pilih data pelanggan yang ingin diubah."
            );

            return;
        }

        if (!validasiForm()) {
            return;
        }

        Pelanggan pelanggan = new Pelanggan(
            idTerpilih,
            txtNik.getText().trim(),
            txtNama.getText().trim(),
            txtNoHp.getText().trim(),
            txtAlamat.getText().trim()
        );

        try {

            pelangganDAO.ubah(pelanggan);

            JOptionPane.showMessageDialog(
                this,
                "Data pelanggan berhasil diubah."
            );

            bersihkanForm();
            muatData();

        } catch (SQLException e) {

            tampilkanError(e);
        }
    }

    private void hapusPelanggan() {

        if (idTerpilih == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Pilih data pelanggan yang ingin dihapus."
            );

            return;
        }

        int pilihan = JOptionPane.showConfirmDialog(
            this,
            "Apakah Anda yakin ingin menghapus pelanggan ini?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION
        );

        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            pelangganDAO.hapus(idTerpilih);

            JOptionPane.showMessageDialog(
                this,
                "Data pelanggan berhasil dihapus."
            );

            bersihkanForm();
            muatData();

        } catch (SQLException e) {

            tampilkanError(e);
        }
    }

    private void cariPelanggan() {

        String kataKunci = txtCari.getText().trim();

        try {

            tampilkanData(
                kataKunci.isEmpty()
                    ? pelangganDAO.semua()
                    : pelangganDAO.cari(kataKunci)
            );

        } catch (SQLException e) {

            tampilkanError(e);
        }
    }

    private void isiFormDariTabel() {

        int baris = tabel.getSelectedRow();

        if (baris == -1) {
            return;
        }

        idTerpilih = Integer.parseInt(
            modelTabel.getValueAt(baris, 0).toString()
        );

        txtNik.setText(
            modelTabel.getValueAt(baris, 1).toString()
        );

        txtNama.setText(
            modelTabel.getValueAt(baris, 2).toString()
        );

        txtNoHp.setText(
            modelTabel.getValueAt(baris, 3).toString()
        );

        txtAlamat.setText(
            modelTabel.getValueAt(baris, 4).toString()
        );
    }

    private boolean validasiForm() {

        String nik = txtNik.getText().trim();
        String nama = txtNama.getText().trim();
        String noHp = txtNoHp.getText().trim();
        String alamat = txtAlamat.getText().trim();

        if (!Validator.wajibDiisi(nik)
                || !Validator.wajibDiisi(nama)
                || !Validator.wajibDiisi(noHp)
                || !Validator.wajibDiisi(alamat)) {

            JOptionPane.showMessageDialog(
                this,
                "Semua data pelanggan wajib diisi."
            );

            return false;
        }

        if (!Validator.nikValid(nik)) {

            JOptionPane.showMessageDialog(
                this,
                "NIK harus terdiri dari 16 digit angka."
            );

            txtNik.requestFocus();
            return false;
        }

        if (nama.length() > 80) {

            JOptionPane.showMessageDialog(
                this,
                "Nama maksimal 80 karakter."
            );

            return false;
        }

        if (!noHp.matches("[0-9]{1,15}")) {

            JOptionPane.showMessageDialog(
                this,
                "Nomor HP harus berupa angka dan maksimal 15 digit."
            );

            txtNoHp.requestFocus();
            return false;
        }

        if (alamat.length() > 200) {

            JOptionPane.showMessageDialog(
                this,
                "Alamat maksimal 200 karakter."
            );

            return false;
        }

        return true;
    }

    private void bersihkanForm() {

        txtNik.setText("");
        txtNama.setText("");
        txtNoHp.setText("");
        txtAlamat.setText("");

        idTerpilih = -1;

        tabel.clearSelection();
        txtNik.requestFocus();
    }

    private void tampilkanError(SQLException e) {

        String pesan = e.getMessage();

        if (e.getErrorCode() == 1062) {

            pesan = "NIK tersebut sudah terdaftar. "
                  + "Gunakan NIK yang berbeda.";

        } else if (e.getErrorCode() == 1451) {

            pesan = "Pelanggan tidak dapat dihapus karena "
                  + "masih memiliki data transaksi penyewaan.";
        }

        JOptionPane.showMessageDialog(
            this,
            "Terjadi kesalahan database:\n" + pesan,
            "Kesalahan",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
