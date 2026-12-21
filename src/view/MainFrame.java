
package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import model.Pengguna;
import util.Theme;

/**
 * Jendela utama aplikasi Roda Prima.
 * Menampilkan sidebar berdasarkan hak akses pengguna
 * dan area konten menggunakan CardLayout.
 */
public class MainFrame extends JFrame {

    private final Pengguna pengguna;

    private final CardLayout cardLayout = new CardLayout();

    // Area konten utama aplikasi.
    private final JPanel konten = new JPanel(cardLayout);

    // Menyimpan tombol menu sidebar.
    private final Map<String, RoundedButton> tombolMenu =
            new LinkedHashMap<>();

    // Menyimpan panel yang sudah didaftarkan.
    private final Map<String, JPanel> panelTerdaftar =
            new LinkedHashMap<>();

    /**
     * Mendaftarkan panel ke area konten utama.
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

        // Membuat sidebar.
        add(buatSidebar(), BorderLayout.WEST);

        // Mengatur area konten.
        konten.setBackground(Theme.CREAM);
        add(konten, BorderLayout.CENTER);

        // Mendaftarkan panel berdasarkan hak akses pengguna.
        for (String menu : pengguna.getMenuDiizinkan()) {

            if (menu.equalsIgnoreCase("Dashboard")) {

                daftarPanel(menu, buatDashboard());

            } else if (menu.equalsIgnoreCase("Kendaraan")
                    || menu.equalsIgnoreCase("Data Kendaraan")) {

                daftarPanel(menu, new PanelKendaraan());

            } else if (menu.equalsIgnoreCase("Pelanggan")
                    || menu.equalsIgnoreCase("Data Pelanggan")) {

                daftarPanel(menu, new PanelPelanggan());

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

            } else {

                daftarPanel(menu, new PanelSementara(menu));
            }
        }

        // Tampilkan Dashboard saat aplikasi dibuka.
        tampilkan("Dashboard");
    }

    /**
     * Membuat sidebar menu.
     */
    private JPanel buatSidebar() {

        JPanel s = new JPanel();

        s.setBackground(Theme.NAVY);
        s.setPreferredSize(new Dimension(210, 0));
        s.setLayout(new BoxLayout(s, BoxLayout.Y_AXIS));

        s.setBorder(
                BorderFactory.createEmptyBorder(20, 14, 16, 14)
        );

        // Logo aplikasi.
        JLabel logo = new JLabel("Roda Prima");

        logo.setFont(Theme.FONT_TITLE);
        logo.setForeground(Theme.AMBER);
        logo.setAlignmentX(LEFT_ALIGNMENT);

        s.add(logo);
        s.add(Box.createVerticalStrut(22));

        // Membuat menu berdasarkan hak akses pengguna.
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

        // Informasi pengguna yang sedang login.
        JLabel nama = new JLabel(pengguna.getNamaLengkap());

        nama.setFont(Theme.FONT_BOLD);
        nama.setForeground(Theme.WHITE);

        JLabel peran = new JLabel(pengguna.getPeran());

        peran.setFont(Theme.FONT_SMALL);
        peran.setForeground(Theme.SIDEBAR_TEXT);

        // Tombol keluar.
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

        // Mengatur tampilan tombol menu aktif.
        tombolMenu.forEach((nm, b) -> {

            boolean aktif = nm.equals(menu);

            b.setAktif(aktif);

            b.setForeground(
                    aktif ? Theme.NAVY : Theme.SIDEBAR_TEXT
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
                BorderFactory.createEmptyBorder(24, 28, 24, 28)
        );

        JLabel judul = new JLabel(
                "Halo, " + pengguna.getNamaLengkap()
        );

        judul.setFont(Theme.FONT_TITLE);
        judul.setForeground(Theme.TEXT);

        p.add(judul, BorderLayout.NORTH);

        // Kartu statistik Dashboard.
        JPanel kartu = new JPanel(
                new GridLayout(1, 4, 14, 0)
        );

        kartu.setOpaque(false);

        kartu.setBorder(
                BorderFactory.createEmptyBorder(18, 0, 0, 0)
        );

        kartu.setPreferredSize(new Dimension(0, 110));

        kartu.add(kartuStatistik("Sedang disewa", "-"));
        kartu.add(kartuStatistik("Tersedia", "-"));
        kartu.add(kartuStatistik("Jatuh tempo hari ini", "-"));
        kartu.add(kartuStatistik("Pendapatan bulan ini", "-"));

        p.add(kartu, BorderLayout.CENTER);

        return p;
    }

    /**
     * Membuat kartu statistik Dashboard.
     */
    private RoundedPanel kartuStatistik(
            String label,
            String nilai
    ) {

        RoundedPanel k = new RoundedPanel(
                Theme.WHITE,
                Theme.BORDER,
                16
        );

        k.setLayout(
                new BoxLayout(k, BoxLayout.Y_AXIS)
        );

        k.setBorder(
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        );

        JLabel l = new JLabel(label);

        l.setFont(Theme.FONT_SMALL);
        l.setForeground(Theme.TEXT_MUTED);

        JLabel n = new JLabel(nilai);

        n.setFont(Theme.FONT_TITLE.deriveFont(26f));
        n.setForeground(Theme.TEXT);

        k.add(l);
        k.add(Box.createVerticalStrut(6));
        k.add(n);

        return k;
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
     * Panel sementara untuk modul yang belum selesai.
     */
    private static class PanelSementara extends JPanel {

        PanelSementara(String nama) {

            setLayout(new java.awt.GridBagLayout());

            setBackground(Theme.CREAM);

            JLabel l = new JLabel(
                    "Modul " + nama + " sedang dikerjakan"
            );

            l.setFont(Theme.FONT_BODY);
            l.setForeground(Theme.TEXT_MUTED);

            add(l);
        }
    }
}
