package view;

import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import dao.PelangganDAO;
import dao.PelangganDAOImpl;
import dao.PenyewaanDAO;
import dao.PenyewaanDAOImpl;
import model.Kendaraan;
import model.Pelanggan;
import model.Penyewaan;
import util.Theme;
import util.Validator;

/** Panel penyewaan: daftar transaksi dan form penyewaan baru. */
public class PanelPenyewaan extends JPanel {

    private final PenyewaanDAO penyewaanDAO = new PenyewaanDAOImpl();
    private final PelangganDAO pelangganDAO = new PelangganDAOImpl();
    private final int idUser;

    private final DefaultTableModel modelSewa = new DefaultTableModel(
            new String[] {"ID Sewa", "Pelanggan", "Tanggal Sewa",
                "Rencana Kembali", "Total (Rp)", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };

    public PanelPenyewaan(int idUser) {
        this.idUser = idUser;

        setLayout(new BorderLayout(12, 12));
        setBackground(Theme.CREAM);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JLabel judul = new JLabel("Penyewaan");
        judul.setFont(Theme.FONT_TITLE);
        judul.setForeground(Theme.TEXT);

        RoundedButton btnBuat = new RoundedButton(
                "+ Buat Penyewaan", Theme.AMBER, Theme.AMBER, Theme.NAVY);
        btnBuat.addActionListener(e -> bukaForm());

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        atas.add(judul, BorderLayout.WEST);
        atas.add(btnBuat, BorderLayout.EAST);
        add(atas, BorderLayout.NORTH);

        JTable tabel = new JTable(modelSewa);
        tabel.setRowHeight(28);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        // Muat ulang setiap kali menu Penyewaan dibuka
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                muatData();
            }
        });

        muatData();
    }

    private void muatData() {
        try {
            modelSewa.setRowCount(0);
            for (Object[] baris : penyewaanDAO.ambilSemua()) {
                modelSewa.addRow(baris);
            }
        } catch (SQLException ex) {
            pesanError(ex.getMessage());
        }
    }

    private void bukaForm() {
        List<Pelanggan> pelanggan;
        List<Kendaraan> kendaraan;

        try {
            pelanggan = pelangganDAO.semua();
            kendaraan = penyewaanDAO.ambilKendaraanTersedia();
        } catch (SQLException ex) {
            pesanError(ex.getMessage());
            return;
        }

        if (pelanggan.isEmpty() || kendaraan.isEmpty()) {
            pesanError("Belum ada pelanggan atau kendaraan tersedia.");
            return;
        }

        JDialog dialog = new JDialog(
                SwingUtilities.getWindowAncestor(this),
                "Buat Penyewaan",
                Dialog.ModalityType.APPLICATION_MODAL);

        JComboBox<String> cbPelanggan = new JComboBox<>();
        for (Pelanggan p : pelanggan) {
            cbPelanggan.addItem(p.getNama() + " - " + p.getNik());
        }

        JTextField txtSewa = new JTextField(LocalDate.now().toString());
        JTextField txtKembali =
                new JTextField(LocalDate.now().plusDays(1).toString());

        DefaultTableModel modelKendaraan = new DefaultTableModel(
                new String[] {"Pilih", "Plat", "Merek", "Jenis",
                    "Harga/Hari"}, 0) {
            @Override
            public Class<?> getColumnClass(int kolom) {
                return kolom == 0 ? Boolean.class : Object.class;
            }

            @Override
            public boolean isCellEditable(int baris, int kolom) {
                return kolom == 0;
            }
        };

        for (Kendaraan k : kendaraan) {
            modelKendaraan.addRow(new Object[] {false, k.getPlat(),
                k.getMerek(), k.getJenis(), k.getHargaPerHari()});
        }

        JTable tabel = new JTable(modelKendaraan);
        tabel.setRowHeight(26);

        JLabel lblTotal = new JLabel();
        lblTotal.setFont(Theme.FONT_BOLD);

        // Hitung durasi dan total setiap ada perubahan
        Runnable hitung = () -> {
            try {
                Penyewaan s = susun(1, txtSewa, txtKembali,
                        modelKendaraan, kendaraan);
                lblTotal.setText("Durasi: " + s.getDurasiHari()
                        + " hari    Total: Rp " + s.getTotal().toPlainString());
            } catch (IllegalArgumentException ex) {
                lblTotal.setText(ex.getMessage());
            }
        };

        DocumentListener pantau = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                hitung.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                hitung.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                hitung.run();
            }
        };

        txtSewa.getDocument().addDocumentListener(pantau);
        txtKembali.getDocument().addDocumentListener(pantau);
        modelKendaraan.addTableModelListener(e -> hitung.run());
        hitung.run();

        RoundedButton btnSimpan = new RoundedButton(
                "Simpan", Theme.AMBER, Theme.AMBER, Theme.NAVY);

        btnSimpan.addActionListener(e -> {
            try {
                int idPelanggan = pelanggan
                        .get(cbPelanggan.getSelectedIndex())
                        .getIdPelanggan();

                penyewaanDAO.simpan(susun(idPelanggan, txtSewa,
                        txtKembali, modelKendaraan, kendaraan));

                JOptionPane.showMessageDialog(
                        dialog, "Penyewaan berhasil disimpan.");
                dialog.dispose();
                muatData();

            } catch (IllegalArgumentException | SQLException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(),
                        "Gagal", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.add(new JLabel("Pelanggan"));
        form.add(cbPelanggan);
        form.add(new JLabel("Tanggal Sewa (yyyy-MM-dd)"));
        form.add(txtSewa);
        form.add(new JLabel("Rencana Kembali (yyyy-MM-dd)"));
        form.add(txtKembali);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tombol.add(btnSimpan);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(lblTotal, BorderLayout.WEST);
        bawah.add(tombol, BorderLayout.EAST);

        JPanel isi = new JPanel(new BorderLayout(10, 10));
        isi.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        isi.add(form, BorderLayout.NORTH);
        isi.add(new JScrollPane(tabel), BorderLayout.CENTER);
        isi.add(bawah, BorderLayout.SOUTH);

        dialog.setContentPane(isi);
        dialog.setSize(650, 430);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    /** Membuat objek Penyewaan dari isi form. */
    private Penyewaan susun(int idPelanggan, JTextField txtSewa,
            JTextField txtKembali, DefaultTableModel model,
            List<Kendaraan> kendaraan) {

        String sewa = txtSewa.getText().trim();
        String kembali = txtKembali.getText().trim();

        if (!Validator.tanggalValid(sewa)
                || !Validator.tanggalValid(kembali)) {
            throw new IllegalArgumentException(
                    "Format tanggal harus yyyy-MM-dd.");
        }

        Penyewaan penyewaan = new Penyewaan(idPelanggan, idUser,
                LocalDate.parse(sewa), LocalDate.parse(kembali));

        for (int i = 0; i < model.getRowCount(); i++) {
            if (Boolean.TRUE.equals(model.getValueAt(i, 0))) {
                penyewaan.tambahKendaraan(kendaraan.get(i));
            }
        }

        return penyewaan;
    }

    private void pesanError(String pesan) {
        JOptionPane.showMessageDialog(
                this, pesan, "Error", JOptionPane.ERROR_MESSAGE);
    }
}