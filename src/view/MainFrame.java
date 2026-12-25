package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.text.NumberFormat;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import dao.DashboardDAO;
import dao.DashboardDAOImpl;

import model.DashboardStatistik;
import model.Pengguna;

import util.Theme;

/**
 * Jendela utama aplikasi Roda Prima.
 * Sidebar ditampilkan berdasarkan hak akses pengguna.
 */
public class MainFrame extends JFrame {

    private final Pengguna pengguna;

    private final CardLayout cardLayout = new CardLayout();

    private final JPanel konten = new JPanel(cardLayout);

    private final Map<String, RoundedButton> tombolMenu =
            new LinkedHashMap<>();

    private final Map<String, JPanel> panelTerdaftar =
            new LinkedHashMap<>();

    // DAO Dashboard
    private final DashboardDAO dashboardDAO =
            new DashboardDAOImpl();

    // Label statistik Dashboard
    private JLabel lblDisewa;
    private JLabel lblTersedia;
    private JLabel lblJatuhTempo;
    private JLabel lblPendapatan;

    /**
     * Constructor MainFrame.
     */
    public MainFrame(Pengguna pengguna) {

        super("Roda Prima");

        this.pengguna = pengguna;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 650);
        setMinimumSize(new Dimension(980, 580));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Sidebar
        add(buatSidebar(), BorderLayout.WEST);

        // Area konten
        konten.setBackground(Theme.CREAM);
        add(konten, BorderLayout.CENTER);

        // Mendaftarkan panel sesuai hak akses pengguna
        for (String menu : pengguna.getMenuDiizinkan()) {

            if (menu.equalsIgnoreCase("Dashboard")) {

                daftarPanel(menu, buatDashboard());

            } else if (menu.equalsIgnoreCase("Kendaraan")
                    || menu.equalsIgnoreCase("Data Kendaraan")) {

                daftarPanel(menu, new PanelKendaraan());

            } else if (menu.equalsIgnoreCase("Pelanggan")
                    || menu.equalsIgnoreCase("Data Pelanggan")) {

                daftarPanel(menu, new PanelPelanggan());

            } else if (menu.equalsIgnoreCase("Servis")) {

                daftarPanel(menu, new PanelServis());

            } else if (menu.equalsIgnoreCase("Penyewaan")) {

                daftarPanel(
                        menu,
                        new PanelPenyewaan(pengguna.getIdUser())
                );

            } else if (menu.equalsIgnoreCase("Pengembalian")) {

                daftarPanel(
                        menu,
                        new PanelPengembalian()
                );

            } else if (menu.equalsIgnoreCase("Pengguna")) {

                // Menu khusus Admin untuk mengelola akun Petugas
                daftarPanel(
                        menu,
                        new PanelPengguna()
                );

            } else {

                daftarPanel(menu, new PanelSementara(menu));
            }
        }

        // Tampilkan Dashboard pertama kali
        tampilkan("Dashboard");
    }

    /**
     * Mendaftarkan panel ke CardLayout.
     */
    public void daftarPanel(String nama, JPanel panel) {

        JPanel panelLama = panelTerdaftar.put(nama, panel);

        if (panelLama != null) {
            konten.remove(panelLama);
        }

        konten.add(panel, nama);

        konten.revalidate();
        konten.repaint();
    }

    /**
     * Menampilkan panel berdasarkan nama menu.
     */
    public void tampilkanPanel(String nama) {
        tampilkan(nama);
    }

    /**
     * Membuat sidebar.
     */
    private JPanel buatSidebar() {

        JPanel s = new JPanel();

        s.setBackground(Theme.NAVY);
        s.setPreferredSize(new Dimension(210, 0));

        s.setLayout(
                new BoxLayout(s, BoxLayout.Y_AXIS)
        );

        s.setBorder(
                BorderFactory.createEmptyBorder(
                        20, 14, 16, 14
                )
        );

        // Logo
        JLabel logo = new JLabel("Roda Prima");

        logo.setFont(Theme.FONT_TITLE);
        logo.setForeground(Theme.AMBER);
        logo.setAlignmentX(LEFT_ALIGNMENT);

        s.add(logo);
        s.add(Box.createVerticalStrut(22));

        // Menu sesuai hak akses
        for (String menu : pengguna.getMenuDiizinkan()) {

            RoundedButton b = new RoundedButton(
                    menu,
                    Theme.NAVY,
                    Theme.NAVY_SOFT,
                    Theme.SIDEBAR_TEXT
            );

            b.setHorizontalAlignment(JButton.LEFT);

            b.setMaximumSize(
                    new Dimension(Integer.MAX_VALUE, 38)
            );

            b.setAlignmentX(LEFT_ALIGNMENT);

            b.addActionListener(e -> tampilkan(menu));

            tombolMenu.put(menu, b);

            s.add(b);
            s.add(Box.createVerticalStrut(4));
        }

        s.add(Box.createVerticalGlue());

        // Informasi pengguna
        JLabel nama = new JLabel(
                pengguna.getNamaLengkap()
        );

        nama.setFont(Theme.FONT_BOLD);
        nama.setForeground(Theme.WHITE);

        JLabel peran = new JLabel(
                pengguna.getPeran()
        );

        peran.setFont(Theme.FONT_SMALL);
        peran.setForeground(Theme.SIDEBAR_TEXT);

        // Tombol logout
        RoundedButton keluar = new RoundedButton(
                "Keluar",
                Theme.NAVY_SOFT,
                Theme.AMBER,
                Theme.WHITE
        );

        keluar.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 36)
        );

        keluar.addActionListener(e -> keluar());

        s.add(nama);
        s.add(peran);
        s.add(Box.createVerticalStrut(10));
        s.add(keluar);

        return s;
    }

    /**
     * Menampilkan panel yang dipilih.
     */
    private void tampilkan(String menu) {

        if (!panelTerdaftar.containsKey(menu)) {
            return;
        }

        cardLayout.show(konten, menu);

        JPanel panelAktif = panelTerdaftar.get(menu);

        if (panelAktif instanceof PanelServis) {
            ((PanelServis) panelAktif).muatData();
        } else if (panelAktif instanceof PanelKendaraan) {
            ((PanelKendaraan) panelAktif).muatData();
        }

        // Perbarui statistik ketika Dashboard dibuka
        if (menu.equalsIgnoreCase("Dashboard")) {
            muatStatistikDashboard();
        }

        // Mengatur tombol menu aktif
        tombolMenu.forEach((nm, b) -> {

            boolean aktif = nm.equals(menu);

            b.setAktif(aktif);

            b.setForeground(
                    aktif
                    ? Theme.NAVY
                    : Theme.SIDEBAR_TEXT
            );
        });
    }

    /**
     * Membuat halaman Dashboard.
     */
    private JPanel buatDashboard() {

        JPanel p = new JPanel(new BorderLayout());

        p.setBackground(Theme.CREAM);

        p.setBorder(
                BorderFactory.createEmptyBorder(
                        24, 28, 24, 28
                )
        );

        // Judul Dashboard
        JLabel judul = new JLabel(
                "Halo, " + pengguna.getNamaLengkap()
        );

        judul.setFont(Theme.FONT_TITLE);
        judul.setForeground(Theme.TEXT);

        // Panel isi Dashboard
        JPanel isi = new JPanel();

        isi.setOpaque(false);

        isi.setLayout(
                new BoxLayout(isi, BoxLayout.Y_AXIS)
        );

        judul.setAlignmentX(LEFT_ALIGNMENT);

        isi.add(judul);
        isi.add(Box.createVerticalStrut(22));

        // Kartu statistik
        JPanel kartu = new JPanel(
                new GridLayout(1, 4, 14, 0)
        );

        kartu.setOpaque(false);
        kartu.setAlignmentX(LEFT_ALIGNMENT);

        kartu.setPreferredSize(
                new Dimension(0, 130)
        );

        kartu.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 130)
        );

        // Label statistik
        lblDisewa = buatLabelNilai();
        lblTersedia = buatLabelNilai();
        lblJatuhTempo = buatLabelNilai();
        lblPendapatan = buatLabelNilai();

        // Kartu pertama
        kartu.add(
                kartuStatistik(
                        "Sedang disewa",
                        lblDisewa
                )
        );

        // Kartu kedua
        kartu.add(
                kartuStatistik(
                        "Tersedia",
                        lblTersedia
                )
        );

        // Kartu ketiga
        kartu.add(
                kartuStatistik(
                        "Jatuh tempo hari ini",
                        lblJatuhTempo
                )
        );

        // Kartu keempat
        kartu.add(
                kartuStatistik(
                        "Pendapatan bulan ini",
                        lblPendapatan
                )
        );

        isi.add(kartu);

        p.add(isi, BorderLayout.NORTH);

        return p;
    }

    /**
     * Membuat label nilai statistik.
     */
    private JLabel buatLabelNilai() {

        JLabel label = new JLabel("-");

        label.setFont(
                Theme.FONT_TITLE.deriveFont(22f)
        );

        label.setForeground(Theme.TEXT);

        label.setHorizontalAlignment(
                SwingConstants.LEFT
        );

        return label;
    }

    /**
     * Membuat kartu statistik Dashboard.
     */
    private RoundedPanel kartuStatistik(
            String teks,
            JLabel nilai
    ) {

        RoundedPanel kartu = new RoundedPanel(
                Theme.WHITE,
                Theme.BORDER,
                16
        );

        kartu.setLayout(
                new BoxLayout(
                        kartu,
                        BoxLayout.Y_AXIS
                )
        );

        kartu.setBorder(
                BorderFactory.createEmptyBorder(
                        16, 16, 16, 16
                )
        );

        JLabel label = new JLabel(teks);

        label.setFont(Theme.FONT_SMALL);
        label.setForeground(Theme.TEXT_MUTED);

        kartu.add(label);
        kartu.add(Box.createVerticalStrut(12));
        kartu.add(nilai);

        return kartu;
    }

    /**
     * Mengambil statistik Dashboard dari database.
     */
    private void muatStatistikDashboard() {

        try {

            DashboardStatistik statistik =
                    dashboardDAO.ambilStatistik();

            // Kendaraan disewa
            lblDisewa.setText(
                    String.valueOf(
                            statistik.getKendaraanDisewa()
                    )
            );

            // Kendaraan tersedia
            lblTersedia.setText(
                    String.valueOf(
                            statistik.getKendaraanTersedia()
                    )
            );

            // Jatuh tempo hari ini
            lblJatuhTempo.setText(
                    String.valueOf(
                            statistik.getJatuhTempoHariIni()
                    )
            );

            // Format Rupiah
            NumberFormat formatRupiah =
                    NumberFormat.getCurrencyInstance(
                            Locale.of("id", "ID")
                    );

            formatRupiah.setMaximumFractionDigits(0);
            formatRupiah.setMinimumFractionDigits(0);

            lblPendapatan.setText(
                    formatRupiah.format(
                            statistik.getPendapatanBulanIni()
                    )
            );

            lblPendapatan.setFont(
                    Theme.FONT_TITLE.deriveFont(19f)
            );

        } catch (SQLException ex) {

            lblDisewa.setText("-");
            lblTersedia.setText("-");
            lblJatuhTempo.setText("-");
            lblPendapatan.setText("-");

            JOptionPane.showMessageDialog(
                    this,
                    "Gagal mengambil statistik Dashboard:\n"
                    + ex.getMessage(),
                    "Kesalahan Database",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Proses logout.
     */
    private void keluar() {

        int pilih = JOptionPane.showConfirmDialog(
                this,
                "Keluar dari aplikasi?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION
        );

        if (pilih == JOptionPane.YES_OPTION) {

            new LoginFrame().setVisible(true);

            dispose();
        }
    }

    /**
     * Panel sementara untuk modul yang belum dikerjakan.
     */
    private static class PanelSementara extends JPanel {

        PanelSementara(String nama) {

            setLayout(
                    new java.awt.GridBagLayout()
            );

            setBackground(Theme.CREAM);

            JLabel label = new JLabel(
                    "Modul " + nama + " sedang dikerjakan"
            );

            label.setFont(Theme.FONT_BODY);
            label.setForeground(Theme.TEXT_MUTED);

            add(label);
        }
    }
}