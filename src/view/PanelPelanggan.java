package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

import dao.PelangganDAO;
import dao.PelangganDAOImpl;
import model.Pelanggan;
import util.Theme;
import util.Validator;

/**
 * Panel pengelolaan data pelanggan.
 * Menyediakan CRUD dan pencarian pelanggan dengan SwingWorker.
 */
public class PanelPelanggan extends JPanel {

    private final PelangganDAO pelangganDAO = new PelangganDAOImpl();

    private JTextField txtNik;
    private JTextField txtNama;
    private JTextField txtNoHp;
    private JTextField txtAlamat;
    private JTextField txtCari;

    private JButton btnTambah;
    private JButton btnUbah;
    private JButton btnHapus;
    private JButton btnBersihkan;
    private JButton btnCari;
    private JButton btnTampilkan;

    private JTable tabel;
    private DefaultTableModel modelTabel;

    private int idTerpilih = -1;

    public PanelPelanggan() {
        setLayout(new BorderLayout(12, 12));
        setBackground(Theme.CREAM);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        buatTampilan();
        muatData("");
    }

    private void buatTampilan() {
        JLabel judul = new JLabel("Data Pelanggan");
        judul.setFont(Theme.FONT_TITLE);
        judul.setForeground(Theme.TEXT);
        add(judul, BorderLayout.NORTH);

        JPanel tengah = new JPanel(new BorderLayout(10, 10));
        tengah.setOpaque(false);

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.setBackground(Theme.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)));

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

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.setOpaque(false);

        btnTambah = new JButton("Tambah");
        btnUbah = new JButton("Ubah");
        btnHapus = new JButton("Hapus");
        btnBersihkan = new JButton("Bersihkan");

        tombol.add(btnTambah);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnBersihkan);
        tengah.add(tombol, BorderLayout.CENTER);

        JPanel pencarian = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pencarian.setOpaque(false);

        txtCari = new JTextField(25);
        btnCari = new JButton("Cari");
        btnTampilkan = new JButton("Tampilkan Semua");

        pencarian.add(new JLabel("Cari Nama / NIK:"));
        pencarian.add(txtCari);
        pencarian.add(btnCari);
        pencarian.add(btnTampilkan);
        tengah.add(pencarian, BorderLayout.SOUTH);

        add(tengah, BorderLayout.CENTER);

        String[] kolom = {"ID", "NIK", "Nama", "Nomor HP", "Alamat"};
        modelTabel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabel = new JTable(modelTabel);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setRowHeight(25);
        tabel.getTableHeader().setReorderingAllowed(false);

        JPanel panelTabel = new JPanel(new BorderLayout());
        panelTabel.setBackground(Theme.WHITE);
        panelTabel.setBorder(BorderFactory.createTitledBorder("Daftar Pelanggan"));
        panelTabel.add(new JScrollPane(tabel), BorderLayout.CENTER);
        panelTabel.setPreferredSize(new java.awt.Dimension(0, 230));
        add(panelTabel, BorderLayout.SOUTH);

        btnTambah.addActionListener(e -> tambahPelanggan());
        btnUbah.addActionListener(e -> ubahPelanggan());
        btnHapus.addActionListener(e -> hapusPelanggan());
        btnBersihkan.addActionListener(e -> bersihkanForm());
        btnCari.addActionListener(e -> cariPelanggan());
        btnTampilkan.addActionListener(e -> {
            txtCari.setText("");
            muatData("");
        });
        txtCari.addActionListener(e -> cariPelanggan());

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });
    }

    private void setLoading(boolean loading) {
        btnTambah.setEnabled(!loading);
        btnUbah.setEnabled(!loading);
        btnHapus.setEnabled(!loading);
        btnCari.setEnabled(!loading);
        btnTampilkan.setEnabled(!loading);
    }

    private void muatData(String kataKunci) {
        setLoading(true);
        new SwingWorker<List<Pelanggan>, Void>() {
            @Override
            protected List<Pelanggan> doInBackground() throws Exception {
                return kataKunci.isEmpty()
                        ? pelangganDAO.semua()
                        : pelangganDAO.cari(kataKunci);
            }

            @Override
            protected void done() {
                setLoading(false);
                try {
                    tampilkanData(get());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    if (cause instanceof SQLException sqlEx) {
                        tampilkanError(sqlEx);
                    } else {
                        JOptionPane.showMessageDialog(
                                PanelPelanggan.this,
                                "Gagal memuat data: " + cause.getMessage(),
                                "Kesalahan",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        }.execute();
    }

    private void tampilkanData(List<Pelanggan> daftar) {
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
                txtAlamat.getText().trim());

        try {
            pelangganDAO.tambah(pelanggan);
            JOptionPane.showMessageDialog(this, "Data pelanggan berhasil ditambahkan.");
            bersihkanForm();
            muatData(txtCari.getText().trim());
        } catch (SQLException e) {
            tampilkanError(e);
        }
    }

    private void ubahPelanggan() {
        if (idTerpilih == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data pelanggan yang ingin diubah.");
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
                txtAlamat.getText().trim());

        try {
            pelangganDAO.ubah(pelanggan);
            JOptionPane.showMessageDialog(this, "Data pelanggan berhasil diubah.");
            bersihkanForm();
            muatData(txtCari.getText().trim());
        } catch (SQLException e) {
            tampilkanError(e);
        }
    }

    private void hapusPelanggan() {
        if (idTerpilih == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data pelanggan yang ingin dihapus.");
            return;
        }
        int pilihan = JOptionPane.showConfirmDialog(
                this,
                "Apakah Anda yakin ingin menghapus pelanggan ini?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);
        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            pelangganDAO.hapus(idTerpilih);
            JOptionPane.showMessageDialog(this, "Data pelanggan berhasil dihapus.");
            bersihkanForm();
            muatData(txtCari.getText().trim());
        } catch (SQLException e) {
            tampilkanError(e);
        }
    }

    private void cariPelanggan() {
        muatData(txtCari.getText().trim());
    }

    private void isiFormDariTabel() {
        int baris = tabel.getSelectedRow();
        if (baris == -1) {
            return;
        }
        idTerpilih = Integer.parseInt(modelTabel.getValueAt(baris, 0).toString());
        txtNik.setText(modelTabel.getValueAt(baris, 1).toString());
        txtNama.setText(modelTabel.getValueAt(baris, 2).toString());
        txtNoHp.setText(modelTabel.getValueAt(baris, 3).toString());
        txtAlamat.setText(modelTabel.getValueAt(baris, 4).toString());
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
            JOptionPane.showMessageDialog(this, "Semua data pelanggan wajib diisi.");
            return false;
        }
        if (!Validator.nikValid(nik)) {
            JOptionPane.showMessageDialog(this, "NIK harus terdiri dari 16 digit angka.");
            txtNik.requestFocus();
            return false;
        }
        if (nama.length() > 80) {
            JOptionPane.showMessageDialog(this, "Nama maksimal 80 karakter.");
            txtNama.requestFocus();
            return false;
        }
        if (!Validator.noHpValid(noHp)) {
            JOptionPane.showMessageDialog(this, "Nomor HP harus berupa angka dan maksimal 15 digit.");
            txtNoHp.requestFocus();
            return false;
        }
        if (alamat.length() > 200) {
            JOptionPane.showMessageDialog(this, "Alamat maksimal 200 karakter.");
            txtAlamat.requestFocus();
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
            pesan = "NIK tersebut sudah terdaftar. Gunakan NIK yang berbeda.";
        } else if (e.getErrorCode() == 1451) {
            pesan = "Pelanggan tidak dapat dihapus karena masih memiliki data transaksi penyewaan.";
        }
        JOptionPane.showMessageDialog(
                this,
                "Terjadi kesalahan database:\n" + pesan,
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE);
    }
}