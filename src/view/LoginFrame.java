package view;

import dao.PenggunaDAO;
import dao.PenggunaDAOImpl;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.border.Border;
import model.Pengguna;
import util.Theme;
import util.Validator;

/** Halaman login (F1). Query dijalankan lewat SwingWorker agar UI tidak membeku. */
public class LoginFrame extends JFrame {

    private final PenggunaDAO penggunaDAO = new PenggunaDAOImpl();
    private final JTextField txtUsername = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JLabel lblPesan = new JLabel(" ");
    private final RoundedButton btnMasuk =
            new RoundedButton("Masuk", Theme.NAVY, Theme.NAVY_SOFT, Theme.WHITE);

    public LoginFrame() {
        super("Roda Prima - Masuk");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(820, 480);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new java.awt.GridLayout(1, 2));
        add(buatPanelMerek());
        add(buatPanelForm());
        getRootPane().setDefaultButton(btnMasuk);
        btnMasuk.addActionListener(e -> prosesLogin());
    }

    private JPanel buatPanelMerek() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Theme.NAVY);
        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new javax.swing.BoxLayout(isi, javax.swing.BoxLayout.Y_AXIS));
        JLabel nama = new JLabel("Roda Prima");
        nama.setFont(Theme.FONT_TITLE.deriveFont(30f));
        nama.setForeground(Theme.AMBER);
        JLabel tag = new JLabel("Kelola rental kendaraan tanpa ribet.");
        tag.setFont(Theme.FONT_BODY);
        tag.setForeground(Theme.SIDEBAR_TEXT);
        isi.add(nama);
        isi.add(javax.swing.Box.createVerticalStrut(8));
        isi.add(tag);
        p.add(isi);
        return p;
    }

    private JPanel buatPanelForm() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Theme.CREAM);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(4, 0, 4, 0);

        JLabel judul = new JLabel("Selamat datang");
        judul.setFont(Theme.FONT_TITLE);
        judul.setForeground(Theme.TEXT);
        JLabel sub = new JLabel("Masuk untuk melanjutkan");
        sub.setFont(Theme.FONT_BODY);
        sub.setForeground(Theme.TEXT_MUTED);

        styleField(txtUsername);
        styleField(txtPassword);
        txtUsername.setPreferredSize(new Dimension(280, 38));
        txtPassword.setPreferredSize(new Dimension(280, 38));
        btnMasuk.setPreferredSize(new Dimension(280, 40));
        lblPesan.setFont(Theme.FONT_SMALL);
        lblPesan.setForeground(Theme.DANGER);

        g.gridy = 0; p.add(judul, g);
        g.gridy = 1; g.insets = new Insets(0, 0, 18, 0); p.add(sub, g);
        g.insets = new Insets(4, 0, 2, 0);
        g.gridy = 2; p.add(label("Username"), g);
        g.gridy = 3; p.add(txtUsername, g);
        g.gridy = 4; p.add(label("Kata sandi"), g);
        g.gridy = 5; p.add(txtPassword, g);
        g.gridy = 6; g.insets = new Insets(6, 0, 6, 0); p.add(lblPesan, g);
        g.gridy = 7; p.add(btnMasuk, g);
        return p;
    }

    private JLabel label(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(Theme.FONT_SMALL);
        l.setForeground(Theme.TEXT_MUTED);
        return l;
    }

    private void styleField(javax.swing.text.JTextComponent f) {
        f.setFont(Theme.FONT_BODY);
        Border b = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(0, 10, 0, 10));
        f.setBorder(b);
    }

    private void prosesLogin() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            lblPesan.setText("Username dan kata sandi wajib diisi.");
            return;
        }
        if (!Validator.wajibDiisi(txtUsername.getText())) {
    JOptionPane.showMessageDialog(
        this, "Username wajib diisi!"
    );
    return;
}
        lblPesan.setText(" ");
        btnMasuk.setEnabled(false);
        btnMasuk.setText("Memeriksa...");

        // Akses basis data dijalankan di thread lain, hasil diproses di EDT (done)
        new SwingWorker<Pengguna, Void>() {
            @Override
            protected Pengguna doInBackground() throws Exception {
                return penggunaDAO.login(user, pass);
            }

            @Override
            protected void done() {
                btnMasuk.setEnabled(true);
                btnMasuk.setText("Masuk");
                try {
                    Pengguna pengguna = get();
                    if (pengguna == null) {
                        lblPesan.setText("Username atau kata sandi salah.");
                        txtPassword.setText("");
                        return;
                    }
                    new MainFrame(pengguna).setVisible(true);
                    dispose();
                } catch (Exception ex) {
                    Throwable sebab = ex.getCause() != null ? ex.getCause() : ex;
                    lblPesan.setText("Tidak bisa terhubung ke database. Cek Laragon dan db.properties.");
                    System.err.println("Login gagal: " + sebab.getMessage());
                }
            }
        }.execute();
    }
    
}
