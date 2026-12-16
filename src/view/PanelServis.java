package view;

import dao.KendaraanDAO;
import dao.KendaraanDAOImpl;
import dao.ServisDAO;
import dao.ServisDAOImpl;

import model.Kendaraan;
import model.Servis;
import util.Theme;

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

        try {

            daftarKendaraan.clear();
            cmbKendaraan.removeAllItems();
            modelTabel.setRowCount(0);

            for (Kendaraan k : kendaraanDAO.ambilSemua()) {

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

            for (Servis s : servisDAO.ambilSemua()) {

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

        } catch (Exception e) {

            pesan("Gagal memuat data: " + e.getMessage());
        }
    }

    private void masukServis() {

        try {

            String pilihan =
                (String) cmbKendaraan.getSelectedItem();

            if (pilihan == null) {

                pesan("Pilih kendaraan terlebih dahulu.");
                return;
            }

            int idKendaraan = Integer.parseInt(
                pilihan.split("\\|")[0].trim()
            );

            LocalDate tanggal = LocalDate.parse(
                txtTanggal.getText().trim()
            );

            String keterangan =
                txtKeterangan.getText().trim();

            if (servisDAO.masukServis(
                    idKendaraan, tanggal, keterangan)) {

                pesan("Kendaraan berhasil masuk servis.");

                bersihkanForm();
                muatData();

            } else {

                pesan(
                    "Hanya kendaraan TERSEDIA "
                    + "yang boleh masuk servis."
                );

                muatData();
            }

        } catch (Exception e) {

            pesan("Gagal masuk servis: " + e.getMessage());
        }
    }

    private void selesaiServis() {

        int baris = tabel.getSelectedRow();

        if (baris == -1) {

            pesan("Pilih data servis pada tabel.");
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

                pesan("Servis tersebut sudah selesai.");
                return;
            }

            LocalDate tanggal = LocalDate.parse(
                txtTanggal.getText().trim()
            );

            BigDecimal biaya = new BigDecimal(
                txtBiaya.getText().trim()
            );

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

                pesan("Servis gagal diselesaikan.");
                muatData();
            }

        } catch (Exception e) {

            pesan(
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

    private void pesan(String teks) {

        JOptionPane.showMessageDialog(this, teks);
    }
}