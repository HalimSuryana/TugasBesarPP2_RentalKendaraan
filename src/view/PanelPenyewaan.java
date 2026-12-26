package view;

import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ExecutionException;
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
import javax.swing.SwingWorker;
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
    private final RoundedButton btnBuat;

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

        btnBuat = new RoundedButton(
                "+ Buat Penyewaan", Theme.AMBER, Theme.AMBER, Theme.NAVY);
        btnBuat.addActionListener(e -> bukaForm());

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        atas.add(judul, BorderLayout.WEST);
        atas.add(btnBuat, BorderLayout.EAST);
        add(atas, BorderLayout.NORTH);

        JTable tabel = new JTable(modelSewa);
        tabel.setRowHeight(28);
        tabel.getTableHeader().setReorderingAllowed(false);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                muatData();
            }
        });

        muatData();
    }

    private void muatData() {
        btnBuat.setEnabled(false);

        new SwingWorker<List<Object[]>, Void>() {
            @Override
            protected List<Object[]> doInBackground() throws Exception {
                return penyewaanDAO.ambilSemua();
            }

            @Override
            protected void done() {
                btnBuat.setEnabled(true);
                try {
                    modelSewa.setRowCount(0);
                    for (Object[] baris : get()) {
                        modelSewa.addRow(baris);
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    pesanError(ex.getCause().getMessage());
                }
            }
        }.execute();
    }

    private void bukaForm() {
        btnBuat.setEnabled(false);

        new SwingWorker<Object[], Void>() {
            @Override
            protected Object[] doInBackground() throws Exception {
                List<Pelanggan> pelanggan = pelangganDAO.semua();
                List<Kendaraan> kendaraan = penyewaanDAO.ambilKendaraanTersedia();
                return new Object[] {pelanggan, kendaraan};
            }

            @Override
            @SuppressWarnings("unchecked")
            protected void done() {
                btnBuat.setEnabled(true);
                try {
                    Object[] hasil = get();
                    List<Pelanggan> pelanggan = (List<Pelanggan>) hasil[0];
                    List<Kendaraan> kendaraan = (List<Kendaraan>) hasil[1];

                    if (pelanggan.isEmpty() || kendaraan.isEmpty()) {
                        pesanError("Belum ada pelanggan atau kendaraan tersedia.");
                        return;
                    }

                    tampilkanDialogForm(pelanggan, kendaraan);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    pesanError(ex.getCause().getMessage());
                }
            }
        }.execute();
    }

    private void tampilkanDialogForm(
            List<Pelanggan> pelanggan, List<Kendaraan> kendaraan) {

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
        tabel.getTableHeader().setReorderingAllowed(false);

        JLabel lblTotal = new JLabel();
        lblTotal.setFont(Theme.FONT_BOLD);

        Runnable hitung = () -> {
            try {
                Penyewaan s = susun(1, txtSewa, txtKembali,
                        modelKendaraan, kendaraan, false);
                lblTotal.setText("Durasi: " + s.getDurasiHari()
                        + " hari    Total: Rp " + s.getTotal().toPlainString());
            } catch (IllegalArgumentException ex) {
                lblTotal.setText(ex.getMessage());
            }
        };

        DocumentListener pantau = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { hitung.run(); }

            @Override
            public void removeUpdate(DocumentEvent e) { hitung.run(); }

            @Override
            public void changedUpdate(DocumentEvent e) { hitung.run(); }
        };

        txtSewa.getDocument().addDocumentListener(pantau);
        txtKembali.getDocument().addDocumentListener(pantau);
        modelKendaraan.addTableModelListener(e -> hitung.run());
        hitung.run();

        RoundedButton btnSimpan = new RoundedButton(
                "Simpan", Theme.AMBER, Theme.AMBER, Theme.NAVY);

        btnSimpan.addActionListener(e -> {
            Penyewaan penyewaan;
            try {
                int idx = cbPelanggan.getSelectedIndex();
                if (idx < 0) {
                    throw new IllegalArgumentException("Pelanggan wajib dipilih.");
                }
                int idPelanggan = pelanggan.get(idx).getIdPelanggan();
                penyewaan = susun(idPelanggan, txtSewa, txtKembali,
                        modelKendaraan, kendaraan, true);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(),
                        "Validasi Gagal", JOptionPane.ERROR_MESSAGE);
                return;
            }

            btnSimpan.setEnabled(false);

            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    penyewaanDAO.simpan(penyewaan);
                    return null;
                }

                @Override
                protected void done() {
                    btnSimpan.setEnabled(true);
                    try {
                        get();
                        JOptionPane.showMessageDialog(
                                dialog, "Penyewaan berhasil disimpan.");
                        dialog.dispose();
                        muatData();
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                    } catch (ExecutionException ex) {
                        JOptionPane.showMessageDialog(
                                dialog,
                                ex.getCause().getMessage(),
                                "Gagal",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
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

    private Penyewaan susun(int idPelanggan, JTextField txtSewa,
            JTextField txtKembali, DefaultTableModel model,
            List<Kendaraan> kendaraan, boolean wajibPilihKendaraan) {

        String sewa = txtSewa.getText().trim();
        String kembali = txtKembali.getText().trim();

        if (!Validator.tanggalValid(sewa)
                || !Validator.tanggalValid(kembali)) {
            throw new IllegalArgumentException(
                    "Format tanggal harus yyyy-MM-dd.");
        }

        LocalDate tglSewa = Validator.parseTanggal(sewa);
        LocalDate tglKembali = Validator.parseTanggal(kembali);

        if (wajibPilihKendaraan && !Validator.tidakDiMasaLalu(tglSewa)) {
            throw new IllegalArgumentException(
                    "Tanggal sewa tidak boleh sebelum hari ini.");
        }

        if (tglKembali.isBefore(tglSewa)) {
            throw new IllegalArgumentException(
                    "Tanggal rencana kembali tidak boleh sebelum tanggal sewa.");
        }

        Penyewaan penyewaan = new Penyewaan(
                idPelanggan, idUser, tglSewa, tglKembali);

        for (int i = 0; i < model.getRowCount(); i++) {
            if (Boolean.TRUE.equals(model.getValueAt(i, 0))) {
                penyewaan.tambahKendaraan(kendaraan.get(i));
            }
        }

        if (wajibPilihKendaraan && penyewaan.getDaftarDetail().isEmpty()) {
            throw new IllegalArgumentException(
                    "Pilih minimal satu kendaraan.");
        }

        return penyewaan;
    }

    private void pesanError(String pesan) {
        JOptionPane.showMessageDialog(
                this, pesan, "Error", JOptionPane.ERROR_MESSAGE);
    }
}