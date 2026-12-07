package view;

import dao.UserDAO;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import model.User;
import util.FotoUtil;
import util.Theme;
import util.UserSession;

/**
 * Halaman Profil Saya untuk user yang sedang login.
 * Data diambil berdasarkan session, bukan dipilih dari tabel.
 */
public class ProfilFrame extends JFrame {

    private final UserDAO userDAO = new UserDAO();

    private JTextField txtUsername, txtRole, txtStatus;
    private JTextField txtNama, txtEmail, txtNoHp;
    private JPasswordField txtPasswordLama, txtPasswordBaru, txtKonfirmasi;
    private JCheckBox chkTampilkan;
    private FotoPanel panelFoto;
    private JButton btnSimpan, btnPassword;

    private User profil;          // data profil dari database
    private File fotoDipilih;     // foto baru yang belum disimpan

    public ProfilFrame() {
        setTitle("Profil Saya - SIKURSUS");
        setSize(1000, 750);
        setMinimumSize(new Dimension(880, 600));
        Theme.styleFrame(this);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        buatTampilan();
        muatProfil();
    }

    // =====================================================
    // TAMPILAN
    // =====================================================

    private void buatTampilan() {
        JPanel halaman = Theme.createPage(
                "PROFIL SAYA",
                "Kelola data diri dan password akun Anda",
                buatPanelProfil(),
                buatPanelPassword());

        JScrollPane scroll = new JScrollPane(halaman);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.CREAM);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        setContentPane(scroll);
    }

    private JPanel buatPanelProfil() {
        JPanel kartu = Theme.createCard(
                new BorderLayout(24, 0), "DATA PROFIL");

        // ----- foto (kiri) -----
        panelFoto = new FotoPanel();

        JButton btnPilihFoto = Theme.createButton(
                "Pilih Foto", Theme.BTN_EDIT);
        btnPilihFoto.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnPilihFoto.addActionListener(e -> pilihFoto());

        JLabel lblFoto = new JLabel("JPG / PNG, maks. 2 MB");
        lblFoto.setFont(Theme.font(Font.ITALIC, 11));
        lblFoto.setForeground(Theme.MUTED);
        lblFoto.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel kiri = new JPanel();
        kiri.setOpaque(false);
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        kiri.add(Box.createVerticalStrut(8));
        kiri.add(panelFoto);
        kiri.add(Box.createVerticalStrut(12));
        kiri.add(btnPilihFoto);
        kiri.add(Box.createVerticalStrut(8));
        kiri.add(lblFoto);

        // ----- form (kanan) -----
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        txtUsername = new JTextField();
        txtRole = new JTextField();
        txtStatus = new JTextField();
        txtNama = new JTextField();
        txtEmail = new JTextField();
        txtNoHp = new JTextField();

        Theme.addField(form, 0, 0, "Username", txtUsername);
        Theme.addField(form, 0, 1, "Role", txtRole);
        Theme.addField(form, 1, 0, "Status Akun", txtStatus);
        Theme.addField(form, 1, 1, "Nama Lengkap", txtNama);
        Theme.addField(form, 2, 0, "Email", txtEmail);
        Theme.addField(form, 2, 1, "Nomor HP", txtNoHp);

        // Username, role, dan status hanya ditampilkan.
        for (JTextField field : new JTextField[]{
            txtUsername, txtRole, txtStatus}) {
            field.setEditable(false);
            field.setFocusable(false);
            field.setForeground(Theme.MUTED);
        }

        btnSimpan = Theme.createButton("Simpan Perubahan", Theme.BTN_SAVE);
        JButton btnMuatUlang = Theme.createButton(
                "Muat Ulang", Theme.BTN_SUCCESS);

        Theme.addButtonRow(form, 3, 2, btnSimpan, btnMuatUlang);

        btnSimpan.addActionListener(e -> simpanProfil());
        btnMuatUlang.addActionListener(e -> muatProfil());

        kartu.add(kiri, BorderLayout.WEST);
        kartu.add(form, BorderLayout.CENTER);
        return kartu;
    }

    private JPanel buatPanelPassword() {
        JPanel kartu = Theme.createCard(
                new GridBagLayout(), "GANTI PASSWORD");

        txtPasswordLama = new JPasswordField();
        txtPasswordBaru = new JPasswordField();
        txtKonfirmasi = new JPasswordField();
        chkTampilkan = new JCheckBox("Tampilkan password");

        Theme.addField(kartu, 0, 0, "Password Lama", txtPasswordLama);
        Theme.addField(kartu, 0, 1, "Password Baru", txtPasswordBaru);
        Theme.addField(kartu, 1, 0,
                "Konfirmasi Password Baru", txtKonfirmasi);
        Theme.addField(kartu, 1, 1, "Opsi", chkTampilkan);

        final char karakterSamaran = txtPasswordLama.getEchoChar();
        chkTampilkan.addActionListener(e -> {
            char karakter = chkTampilkan.isSelected()
                    ? (char) 0 : karakterSamaran;
            txtPasswordLama.setEchoChar(karakter);
            txtPasswordBaru.setEchoChar(karakter);
            txtKonfirmasi.setEchoChar(karakter);
        });

        btnPassword = Theme.createButton("Ganti Password", Theme.BTN_SAVE);
        JButton btnReset = Theme.createButton("Reset", Theme.BTN_NEUTRAL);

        Theme.addButtonRow(kartu, 2, 2, btnPassword, btnReset);

        btnPassword.addActionListener(e -> gantiPassword());
        btnReset.addActionListener(e -> resetPasswordForm());

        return kartu;
    }

    // =====================================================
    // MUAT PROFIL (BERDASARKAN SESSION)
    // =====================================================

    private void muatProfil() {
        User sesi = UserSession.getCurrentUser();

        if (sesi == null) {
            nonaktifkanTombol();
            peringatan("Session tidak ditemukan. Silakan login kembali.");
            return;
        }

        try {
            profil = userDAO.findById(sesi.getIdUser());

            if (profil == null) {
                nonaktifkanTombol();
                peringatan("Data user tidak ditemukan.");
                return;
            }

            txtUsername.setText(profil.getUsername());
            txtRole.setText(profil.getRole());
            txtStatus.setText(profil.isAktif() ? "Aktif" : "Nonaktif");
            txtNama.setText(profil.getNamaLengkap());
            txtEmail.setText(profil.getEmail());
            txtNoHp.setText(profil.getNoHp());

            fotoDipilih = null;
            panelFoto.setFoto(
                    FotoUtil.muat(profil.getFoto()), profil.getUsername());

            btnSimpan.setEnabled(true);
            btnPassword.setEnabled(true);

        } catch (SQLException ex) {
            nonaktifkanTombol();
            showError("memuat profil", ex);
        }
    }

    private void nonaktifkanTombol() {
        btnSimpan.setEnabled(false);
        btnPassword.setEnabled(false);
    }

    // =====================================================
    // EDIT PROFIL
    // =====================================================

    private void pilihFoto() {
        if (profil == null) return;

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih Foto Profil");
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.setFileFilter(new FileNameExtensionFilter(
                "Gambar (JPG, JPEG, PNG)", "jpg", "jpeg", "png"));

        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        String kesalahan = FotoUtil.validasi(file);

        if (kesalahan != null) {
            peringatan(kesalahan);
            return;
        }

        fotoDipilih = file;
        panelFoto.setFoto(FotoUtil.baca(file), profil.getUsername());
    }

    private void simpanProfil() {
        if (profil == null) return;

        String nama = txtNama.getText().trim();
        String email = txtEmail.getText().trim();
        String noHp = txtNoHp.getText().trim();

        if (nama.isEmpty()) {
            peringatan("Nama lengkap wajib diisi.");
            txtNama.requestFocus();
            return;
        }

        if (nama.length() > 100) {
            peringatan("Nama lengkap maksimal 100 karakter.");
            txtNama.requestFocus();
            return;
        }

        if (!email.isEmpty() && (email.length() > 100
                || !email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$"))) {
            peringatan("Format email tidak valid.");
            txtEmail.requestFocus();
            return;
        }

        if (!noHp.isEmpty() && !noHp.matches("[0-9+\\- ]{8,20}")) {
            peringatan("Format nomor HP tidak valid.");
            txtNoHp.requestFocus();
            return;
        }

        String fotoLama = profil.getFoto();
        String fotoBaru = null;

        try {
            if (fotoDipilih != null) {
                fotoBaru = FotoUtil.simpan(fotoDipilih, profil.getIdUser());
            }

            User data = new User(profil.getIdUser(), profil.getUsername(),
                    profil.getRole(), profil.isAktif());
            data.setNamaLengkap(nama);
            data.setEmail(email);
            data.setNoHp(noHp);
            data.setFoto(fotoBaru != null ? fotoBaru : fotoLama);

            if (userDAO.updateProfil(data)) {
                if (fotoBaru != null) {
                    FotoUtil.hapus(fotoLama);
                }

                UserSession.setCurrentUser(data);
                sukses("Profil berhasil diperbarui.");
                muatProfil();
            } else {
                FotoUtil.hapus(fotoBaru);
                peringatan("Data user tidak ditemukan.");
            }

        } catch (IOException ex) {
            Theme.showMessage(this,
                    "Gagal menyimpan foto:\n" + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            FotoUtil.hapus(fotoBaru);
            showError("menyimpan profil", ex);
        }
    }

    // =====================================================
    // GANTI PASSWORD
    // =====================================================

    private void gantiPassword() {
        if (profil == null) return;

        char[] lama = txtPasswordLama.getPassword();
        char[] baru = txtPasswordBaru.getPassword();
        char[] konfirmasi = txtKonfirmasi.getPassword();

        try {
            if (lama.length == 0) {
                peringatan("Password lama wajib diisi.");
                txtPasswordLama.requestFocus();
                return;
            }

            // 1. Periksa password lama
            if (!userDAO.cekPassword(profil.getIdUser(), lama)) {
                peringatan("Password lama salah.");
                txtPasswordLama.requestFocus();
                return;
            }

            // 2. Validasi password baru
            if (new String(baru).trim().isEmpty()) {
                peringatan("Password baru tidak boleh kosong.");
                txtPasswordBaru.requestFocus();
                return;
            }

            if (baru.length < 8) {
                peringatan("Password baru minimal 8 karakter.");
                txtPasswordBaru.requestFocus();
                return;
            }

            if (!Arrays.equals(baru, konfirmasi)) {
                peringatan("Konfirmasi password baru tidak sama.");
                txtKonfirmasi.requestFocus();
                return;
            }

            if (Arrays.equals(lama, baru)) {
                peringatan("Password baru tidak boleh sama dengan password lama.");
                txtPasswordBaru.requestFocus();
                return;
            }

            // 3. Hash password baru (di UserDAO) lalu perbarui database
            if (userDAO.resetPassword(profil.getIdUser(), baru)) {
                resetPasswordForm();
                sukses("Password berhasil diganti.\n"
                        + "Gunakan password baru saat login berikutnya.");
            } else {
                peringatan("Password gagal diganti.");
            }

        } catch (SQLException ex) {
            showError("mengganti password", ex);
        } finally {
            Arrays.fill(lama, '\0');
            Arrays.fill(baru, '\0');
            Arrays.fill(konfirmasi, '\0');
        }
    }

    private void resetPasswordForm() {
        txtPasswordLama.setText("");
        txtPasswordBaru.setText("");
        txtKonfirmasi.setText("");
    }

    // =====================================================
    // PESAN
    // =====================================================

    private void peringatan(String pesan) {
        Theme.showMessage(this, pesan,
                "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    private void sukses(String pesan) {
        Theme.showMessage(this, pesan,
                "Berhasil", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String aksi, SQLException ex) {
        Theme.showMessage(this,
                "Gagal " + aksi + ":\n" + ex.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
    }

    // =====================================================
    // FOTO PROFIL BULAT
    // =====================================================

    private static class FotoPanel extends JComponent {

        private static final long serialVersionUID = 1L;
        private static final int UKURAN = 140;

        private transient BufferedImage foto;
        private String inisial = "S";

        FotoPanel() {
            Dimension ukuran = new Dimension(UKURAN, UKURAN);
            setPreferredSize(ukuran);
            setMinimumSize(ukuran);
            setMaximumSize(ukuran);
            setAlignmentX(Component.CENTER_ALIGNMENT);
        }

        void setFoto(BufferedImage foto, String username) {
            this.foto = foto;
            this.inisial = username == null || username.isEmpty()
                    ? "S" : username.substring(0, 1).toUpperCase();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);

            int d = UKURAN - 4;

            if (foto == null) {
                // Belum ada foto: tampilkan huruf awal username.
                g2.setPaint(new GradientPaint(
                        0, 0, Theme.ACCENT, d, d, Theme.DARK_BROWN));
                g2.fillOval(2, 2, d, d);

                g2.setColor(Color.WHITE);
                g2.setFont(Theme.titleFont(56));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(inisial,
                        (UKURAN - fm.stringWidth(inisial)) / 2,
                        (UKURAN - fm.getHeight()) / 2 + fm.getAscent());
            } else {
                // Potong bagian tengah foto agar tidak gepeng.
                int sisi = Math.min(foto.getWidth(), foto.getHeight());
                int sx = (foto.getWidth() - sisi) / 2;
                int sy = (foto.getHeight() - sisi) / 2;

                Shape klipAwal = g2.getClip();
                g2.clip(new Ellipse2D.Float(2, 2, d, d));
                g2.drawImage(foto, 2, 2, 2 + d, 2 + d,
                        sx, sy, sx + sisi, sy + sisi, null);
                g2.setClip(klipAwal);
            }

            g2.setColor(Theme.LIGHT_BROWN);
            g2.setStroke(new BasicStroke(3f));
            g2.drawOval(2, 2, d, d);
            g2.dispose();
        }
    }
}