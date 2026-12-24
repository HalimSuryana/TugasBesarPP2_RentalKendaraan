package view;

import dao.PenggunaDAO;
import dao.PenggunaDAOImpl;
import model.AkunPengguna;
import util.Theme;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class PanelPengguna extends JPanel {

    private final PenggunaDAO dao = new PenggunaDAOImpl();

    private final DefaultTableModel model =
            new DefaultTableModel(
                    new Object[]{
                        "ID", "Username", "Nama Lengkap", "Role", "Status"
                    }, 0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable tabel = new JTable(model);

    public PanelPengguna() {

        setLayout(new BorderLayout(15, 15));
        setBackground(Theme.CREAM);

        setBorder(BorderFactory.createEmptyBorder(
                24, 28, 24, 28
        ));

        // Judul halaman
        JLabel judul = new JLabel("Manajemen Pengguna");

        judul.setFont(Theme.FONT_TITLE);
        judul.setForeground(Theme.TEXT);

        // Deskripsi
        JLabel deskripsi = new JLabel(
                "Kelola akun Petugas aplikasi Roda Prima"
        );

        deskripsi.setFont(Theme.FONT_SMALL);
        deskripsi.setForeground(Theme.TEXT_MUTED);

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 5));
        header.setOpaque(false);
        header.add(judul);
        header.add(deskripsi);

        // Tabel pengguna
        tabel.setRowHeight(35);
        tabel.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        tabel.getTableHeader().setReorderingAllowed(false);

        JScrollPane scroll = new JScrollPane(tabel);

        // Tombol aksi
        JButton btnTambah = new JButton("Tambah Petugas");
        JButton btnUbah = new JButton("Ubah Data");
        JButton btnNonaktif = new JButton("Nonaktifkan");
        JButton btnMuat = new JButton("Muat Ulang");

        btnTambah.addActionListener(e -> tambah());
        btnUbah.addActionListener(e -> ubah());
        btnNonaktif.addActionListener(e -> nonaktifkan());
        btnMuat.addActionListener(e -> muatData());

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.setOpaque(false);

        tombol.add(btnTambah);
        tombol.add(btnUbah);
        tombol.add(btnNonaktif);
        tombol.add(btnMuat);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);
        bawah.add(tombol, BorderLayout.WEST);

        add(header, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        muatData();
    }

    // Mengambil data Petugas dari database
    private void muatData() {

        model.setRowCount(0);

        try {

            List<AkunPengguna> daftar =
                    dao.ambilSemuaPetugas();

            for (AkunPengguna akun : daftar) {

                model.addRow(new Object[]{
                    akun.getIdUser(),
                    akun.getUsername(),
                    akun.getNamaLengkap(),
                    akun.getRole(),
                    akun.isAktif() ? "Aktif" : "Nonaktif"
                });
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Gagal mengambil data pengguna:\n" + e.getMessage(),
                    "Kesalahan Database",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Form tambah Petugas
    private void tambah() {

        JTextField txtUsername = new JTextField();
        JTextField txtNama = new JTextField();
        JPasswordField txtPassword = new JPasswordField();

        JPanel form = buatForm(
                txtUsername,
                txtNama,
                txtPassword,
                true
        );

        int hasil = JOptionPane.showConfirmDialog(
                this,
                form,
                "Tambah Akun Petugas",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (hasil != JOptionPane.OK_OPTION) {
            return;
        }

        String username = txtUsername.getText().trim();
        String nama = txtNama.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (!validasi(username, nama, password, true)) {
            return;
        }

        try {

            dao.tambahPetugas(username, nama, password);

            JOptionPane.showMessageDialog(
                    this,
                    "Akun Petugas berhasil ditambahkan."
            );

            muatData();

        } catch (SQLIntegrityConstraintViolationException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Username sudah digunakan. Silakan gunakan username lain.",
                    "Username Duplikat",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (SQLException e) {

            tampilkanError(e);
        }
    }

    // Form ubah Petugas
    private void ubah() {

        int baris = tabel.getSelectedRow();

        if (baris == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih akun Petugas yang ingin diubah."
            );
            return;
        }

        int id = (int) model.getValueAt(baris, 0);

        if ("Nonaktif".equals(model.getValueAt(baris, 4))) {
            JOptionPane.showMessageDialog(
                    this,
                    "Akun nonaktif tidak dapat diubah."
            );
            return;
        }

        JTextField txtUsername = new JTextField(
                model.getValueAt(baris, 1).toString()
        );

        JTextField txtNama = new JTextField(
                model.getValueAt(baris, 2).toString()
        );

        JPasswordField txtPassword = new JPasswordField();

        JPanel form = buatForm(
                txtUsername,
                txtNama,
                txtPassword,
                false
        );

        int hasil = JOptionPane.showConfirmDialog(
                this,
                form,
                "Ubah Akun Petugas",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (hasil != JOptionPane.OK_OPTION) {
            return;
        }

        String username = txtUsername.getText().trim();
        String nama = txtNama.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (!validasi(username, nama, password, false)) {
            return;
        }

        try {

            dao.ubahPetugas(
                    id,
                    username,
                    nama,
                    password
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Data Petugas berhasil diperbarui."
            );

            muatData();

        } catch (SQLIntegrityConstraintViolationException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Username sudah digunakan oleh pengguna lain.",
                    "Username Duplikat",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (SQLException e) {

            tampilkanError(e);
        }
    }

    // Menonaktifkan akun Petugas
    private void nonaktifkan() {

        int baris = tabel.getSelectedRow();

        if (baris == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih akun Petugas yang ingin dinonaktifkan."
            );
            return;
        }

        int id = (int) model.getValueAt(baris, 0);

        String status = model.getValueAt(baris, 4).toString();

        if ("Nonaktif".equals(status)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Akun tersebut sudah nonaktif."
            );
            return;
        }

        String nama = model.getValueAt(baris, 2).toString();

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Nonaktifkan akun Petugas " + nama + "?",
                "Konfirmasi Nonaktifkan",
                JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            dao.nonaktifkanPetugas(id);

            JOptionPane.showMessageDialog(
                    this,
                    "Akun Petugas berhasil dinonaktifkan."
            );

            muatData();

        } catch (SQLException e) {

            tampilkanError(e);
        }
    }

    // Membuat form input
    private JPanel buatForm(
            JTextField username,
            JTextField nama,
            JPasswordField password,
            boolean tambah) {

        JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));

        form.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        form.add(new JLabel("Username"));
        form.add(username);

        form.add(new JLabel("Nama Lengkap"));
        form.add(nama);

        form.add(new JLabel(
                tambah
                ? "Password (minimal 6 karakter)"
                : "Password Baru (kosongkan jika tidak diubah)"
        ));

        form.add(password);

        return form;
    }

    // Validasi input
    private boolean validasi(
            String username,
            String nama,
            String password,
            boolean tambah) {

        if (username.isEmpty() || nama.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Username dan nama lengkap wajib diisi."
            );

            return false;
        }

        if (username.length() < 6) {

            JOptionPane.showMessageDialog(
                    this,
                    "Username minimal 6 karakter."
            );

            return false;
        }

        if (username.length() > 30) {

            JOptionPane.showMessageDialog(
                    this,
                    "Username maksimal 30 karakter."
            );

            return false;
        }

        if (nama.length() > 80) {

            JOptionPane.showMessageDialog(
                    this,
                    "Nama lengkap maksimal 80 karakter."
            );

            return false;
        }

        if (tambah && password.length() < 6) {

            JOptionPane.showMessageDialog(
                    this,
                    "Password minimal 6 karakter."
            );

            return false;
        }

        if (!tambah && !password.isEmpty() && password.length() < 6) {

            JOptionPane.showMessageDialog(
                    this,
                    "Password baru minimal 6 karakter."
            );

            return false;
        }

        return true;
    }

    private void tampilkanError(SQLException e) {

        JOptionPane.showMessageDialog(
                this,
                "Terjadi kesalahan database:\n" + e.getMessage(),
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
