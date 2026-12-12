package view;

import dao.KehadiranDAO;
import java.awt.*;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Kehadiran;
import util.ComboItem;
import util.Theme;

/**
 * UAS III - Modul Kehadiran: mencatat kehadiran peserta pada setiap pertemuan kelas.
 * Form: Peserta/Pendaftaran, Pertemuan, Tanggal, Status, Keterangan.
 * Tombol: Simpan, Ubah, Hapus, Reset. Klik baris tabel -> data tampil di form.
 */
public class KehadiranFrame extends JFrame {

    private JComboBox<ComboItem> cmbPendaftaran;
    private JComboBox<String> cmbStatus;
    private JTextField txtPertemuan, txtTanggal, txtKeterangan, txtCari;
    private JTable tblKehadiran;
    private DefaultTableModel model;

    private int idTerpilih = -1;
    private final KehadiranDAO dao = new KehadiranDAO();

    public KehadiranFrame() {
        setTitle("SIKURSUS - Kehadiran");
        setSize(1150, 760);
        Theme.styleFrame(this);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        initComponents();
        loadCombo();
        tampilData();
    }

    private void initComponents() {
        // ================= FORM =================
        JPanel form = Theme.createCard(new GridBagLayout(), "INFORMASI KEHADIRAN");

        cmbPendaftaran = new JComboBox<ComboItem>();
        cmbStatus = new JComboBox<String>(Kehadiran.STATUS);
        txtPertemuan = new JTextField("1");
        txtPertemuan.setToolTipText("Pertemuan ke- (1 sampai 40)");
        txtTanggal = new JTextField(LocalDate.now().toString());
        txtTanggal.setToolTipText("Contoh: 2026-12-07");
        txtKeterangan = new JTextField();
        txtKeterangan.setToolTipText("Opsional, contoh: surat dokter menyusul");

        Theme.addField(form, 0, 0, "Peserta / Pendaftaran", cmbPendaftaran);
        Theme.addField(form, 0, 1, "Pertemuan ke-", txtPertemuan);
        Theme.addField(form, 0, 2, "Tanggal (yyyy-MM-dd)", txtTanggal);
        Theme.addField(form, 1, 0, "Status Kehadiran", cmbStatus);
        Theme.addField(form, 1, 1, "Keterangan", txtKeterangan);

        JButton btnSimpan = Theme.createButton("Simpan", Theme.BTN_SAVE);
        JButton btnUbah = Theme.createButton("Ubah", Theme.BTN_EDIT);
        JButton btnHapus = Theme.createButton("Hapus", Theme.BTN_DELETE);
        JButton btnReset = Theme.createButton("Reset", Theme.BTN_NEUTRAL);

        JPanel bar = new JPanel();
        bar.setLayout(new BoxLayout(bar, BoxLayout.X_AXIS));
        bar.setOpaque(false);
        JButton[] tombol = {btnSimpan, btnUbah, btnHapus, btnReset};
        bar.add(Box.createHorizontalGlue());
        for (int i = 0; i < tombol.length; i++) {
            if (i > 0) bar.add(Box.createHorizontalStrut(10));
            bar.add(tombol[i]);
        }
        bar.add(Box.createHorizontalGlue());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 3;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(14, 0, 0, 0);
        form.add(bar, gbc);

        // ================= TABEL =================
        JPanel tablePanel = Theme.createCard(new BorderLayout(0, 12), "DATA KEHADIRAN");

        txtCari = new JTextField();
        txtCari.setToolTipText("Cari NIM, nama, kelas, atau status");
        JButton btnCari = Theme.createButton("Cari", Theme.BTN_EDIT);
        tablePanel.add(Theme.createSearchBar(txtCari, btnCari), BorderLayout.NORTH);

        model = new DefaultTableModel(
                new String[]{"ID", "Pendaftaran", "NIM", "Peserta", "Kelas",
                    "Pertemuan", "Tanggal", "Status", "Keterangan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblKehadiran = new JTable(model);
        Theme.styleTable(tblKehadiran);
        tblKehadiran.setAutoCreateRowSorter(true);
        Theme.fixedWidth(tblKehadiran, 0, 50);
        Theme.fixedWidth(tblKehadiran, 1, 100);
        Theme.fixedWidth(tblKehadiran, 5, 90);
        tablePanel.add(Theme.createScroll(tblKehadiran), BorderLayout.CENTER);

        setContentPane(Theme.createPage(
                "KEHADIRAN PESERTA",
                "Catat kehadiran peserta pada setiap pertemuan kelas.",
                form, tablePanel));

        // ================= EVENT =================
        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> reset());
        btnCari.addActionListener(e -> tampilData());
        txtCari.addActionListener(e -> tampilData());
        tblKehadiran.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblKehadiran.getSelectedRow() >= 0) {
                pilihData();
            }
        });
    }

    // ---------- memuat data ----------
    private void loadCombo() {
        try {
            cmbPendaftaran.removeAllItems();
            for (Object[] r : dao.daftarPendaftaran()) {
                cmbPendaftaran.addItem(new ComboItem((Integer) r[0], (String) r[1]));
            }
        } catch (SQLException ex) {
            error("Gagal memuat daftar pendaftaran", ex);
        }
    }

    private void tampilData() {
        try {
            List<Kehadiran> data = dao.cari(txtCari.getText());
            model.setRowCount(0);
            for (Kehadiran x : data) {
                model.addRow(new Object[]{x.getIdKehadiran(), x.getIdPendaftaran(),
                    x.getNim(), x.getNamaPeserta(), x.getNamaKelas(), x.getPertemuan(),
                    x.getTanggal(), x.getStatus(),
                    x.getKeterangan() == null ? "" : x.getKeterangan()});
            }
        } catch (SQLException ex) {
            error("Gagal memuat data kehadiran", ex);
        }
    }

    private void pilihData() {
        int row = tblKehadiran.convertRowIndexToModel(tblKehadiran.getSelectedRow());
        idTerpilih = Integer.parseInt(model.getValueAt(row, 0).toString());

        int idDaftar = Integer.parseInt(model.getValueAt(row, 1).toString());
        for (int i = 0; i < cmbPendaftaran.getItemCount(); i++) {
            if (cmbPendaftaran.getItemAt(i).getId() == idDaftar) {
                cmbPendaftaran.setSelectedIndex(i);
                break;
            }
        }
        txtPertemuan.setText(Theme.str(model.getValueAt(row, 5)));
        txtTanggal.setText(Theme.str(model.getValueAt(row, 6)));
        cmbStatus.setSelectedItem(Theme.str(model.getValueAt(row, 7)));
        txtKeterangan.setText(Theme.str(model.getValueAt(row, 8)));
    }

    // ---------- CRUD ----------
    /** Baca & validasi input. Mengembalikan null (setelah menampilkan peringatan) bila ada yang salah. */
    private Kehadiran baca() {
        ComboItem p = (ComboItem) cmbPendaftaran.getSelectedItem();
        if (p == null) {
            peringatan("Belum ada data pendaftaran. Isi data pendaftaran dahulu.");
            return null;
        }
        Kehadiran x = new Kehadiran();
        try {
            x.setIdKehadiran(Math.max(idTerpilih, 0));
            x.setIdPendaftaran(p.getId());
            try {
                x.setPertemuan(Integer.parseInt(txtPertemuan.getText().trim()));
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Pertemuan harus berupa angka (1 sampai 40)");
            }
            try {
                x.setTanggal(Date.valueOf(txtTanggal.getText().trim()));
            } catch (IllegalArgumentException ex) {
                throw new IllegalArgumentException("Tanggal harus berformat yyyy-MM-dd, contoh 2026-12-07");
            }
            x.setStatus(String.valueOf(cmbStatus.getSelectedItem()));
            x.setKeterangan(txtKeterangan.getText());
        } catch (IllegalArgumentException ex) {
            peringatan(ex.getMessage());
            return null;
        }
        return x;
    }

    private void simpan() {
        Kehadiran x = baca();
        if (x == null) return;
        try {
            if (dao.sudahAda(x.getIdPendaftaran(), x.getPertemuan(), 0)) {
                peringatan("Kehadiran peserta ini pada pertemuan " + x.getPertemuan()
                        + " sudah dicatat. Pilih datanya di tabel lalu klik Ubah.");
                return;
            }
            dao.insert(x);
            Theme.showMessage(this, "Data kehadiran berhasil disimpan.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            reset();
        } catch (SQLException ex) {
            error("Gagal menyimpan kehadiran", ex);
        }
    }

    private void ubah() {
        if (idTerpilih == -1) {
            peringatan("Pilih data yang ingin diubah.");
            return;
        }
        Kehadiran x = baca();
        if (x == null) return;
        try {
            if (dao.sudahAda(x.getIdPendaftaran(), x.getPertemuan(), idTerpilih)) {
                peringatan("Kehadiran peserta ini pada pertemuan " + x.getPertemuan() + " sudah dicatat.");
                return;
            }
            dao.update(x);
            Theme.showMessage(this, "Data kehadiran berhasil diubah.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            reset();
        } catch (SQLException ex) {
            error("Gagal mengubah kehadiran", ex);
        }
    }

    private void hapus() {
        if (idTerpilih == -1) {
            peringatan("Pilih data yang ingin dihapus.");
            return;
        }
        int konfirmasi = Theme.showConfirm(this,
                "Hapus data kehadiran ini?", "Konfirmasi Hapus");
        if (konfirmasi != JOptionPane.YES_OPTION) return;
        try {
            dao.delete(idTerpilih);
            Theme.showMessage(this, "Data kehadiran berhasil dihapus.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            reset();
        } catch (SQLException ex) {
            error("Gagal menghapus kehadiran", ex);
        }
    }

    private void reset() {
        idTerpilih = -1;
        tblKehadiran.clearSelection();
        txtPertemuan.setText("1");
        txtTanggal.setText(LocalDate.now().toString());
        txtKeterangan.setText("");
        txtCari.setText("");
        cmbStatus.setSelectedIndex(0);
        loadCombo();
        tampilData();
    }

    private void peringatan(String pesan) {
        Theme.showMessage(this, pesan, "Validasi", JOptionPane.WARNING_MESSAGE);
    }

    private void error(String judul, SQLException ex) {
        ex.printStackTrace();
        Theme.showMessage(this, judul + ".\n" + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}
