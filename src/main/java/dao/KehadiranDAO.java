package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Kehadiran;

/** UAS III - semua SQL modul Kehadiran ada di sini (bukan di JFrame). */
public class KehadiranDAO {

    /** Membuat tabel kehadiran bila belum ada. Aman dipanggil berulang kali. */
    public static void pastikanTabel() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS kehadiran ("
                + "id_kehadiran INT(11) NOT NULL AUTO_INCREMENT, "
                + "id_pendaftaran INT(11) NOT NULL, "
                + "pertemuan INT(11) NOT NULL, "
                + "tanggal DATE NOT NULL, "
                + "status ENUM('HADIR','IZIN','SAKIT','ALPHA') NOT NULL DEFAULT 'HADIR', "
                + "keterangan VARCHAR(255) DEFAULT NULL, "
                + "PRIMARY KEY (id_kehadiran), "
                + "UNIQUE KEY uq_kehadiran_pertemuan (id_pendaftaran, pertemuan), "
                + "CONSTRAINT fk_kehadiran_pendaftaran FOREIGN KEY (id_pendaftaran) "
                + "REFERENCES pendaftaran (id_pendaftaran)"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";
        try (Connection c = Database.getConnection(); Statement st = c.createStatement()) {
            st.executeUpdate(sql);
        }
    }

    private static final String SELECT =
            "SELECT h.id_kehadiran, h.id_pendaftaran, h.pertemuan, h.tanggal, h.status, h.keterangan, "
            + "ps.nim, ps.nama AS nama_peserta, k.nama_kelas "
            + "FROM kehadiran h "
            + "JOIN pendaftaran p ON p.id_pendaftaran = h.id_pendaftaran "
            + "JOIN peserta ps ON ps.id_peserta = p.id_peserta "
            + "JOIN kelas k ON k.id_kelas = p.id_kelas ";

    private Kehadiran map(ResultSet r) throws SQLException {
        Kehadiran x = new Kehadiran();
        x.setIdKehadiran(r.getInt("id_kehadiran"));
        x.setIdPendaftaran(r.getInt("id_pendaftaran"));
        x.setPertemuan(r.getInt("pertemuan"));
        x.setTanggal(r.getDate("tanggal"));
        x.setStatus(r.getString("status"));
        x.setKeterangan(r.getString("keterangan"));
        x.setNim(r.getString("nim"));
        x.setNamaPeserta(r.getString("nama_peserta"));
        x.setNamaKelas(r.getString("nama_kelas"));
        return x;
    }

    public boolean insert(Kehadiran x) throws SQLException {
        String sql = "INSERT INTO kehadiran(id_pendaftaran, pertemuan, tanggal, status, keterangan) VALUES(?,?,?,?,?)";
        try (Connection c = Database.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            bind(p, x);
            return p.executeUpdate() == 1;
        }
    }

    public boolean update(Kehadiran x) throws SQLException {
        String sql = "UPDATE kehadiran SET id_pendaftaran=?, pertemuan=?, tanggal=?, status=?, keterangan=? WHERE id_kehadiran=?";
        try (Connection c = Database.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            bind(p, x);
            p.setInt(6, x.getIdKehadiran());
            return p.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement p = c.prepareStatement("DELETE FROM kehadiran WHERE id_kehadiran=?")) {
            p.setInt(1, id);
            return p.executeUpdate() > 0;
        }
    }

    public List<Kehadiran> cari(String q) throws SQLException {
        List<Kehadiran> out = new ArrayList<Kehadiran>();
        String sql = SELECT + "WHERE ps.nim LIKE ? OR ps.nama LIKE ? OR k.nama_kelas LIKE ? OR h.status LIKE ? "
                + "ORDER BY h.tanggal DESC, h.id_kehadiran DESC";
        try (Connection c = Database.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            String z = "%" + (q == null ? "" : q.trim()) + "%";
            for (int i = 1; i <= 4; i++) p.setString(i, z);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) out.add(map(r));
            }
        }
        return out;
    }

    /** True bila peserta (pendaftaran) itu sudah punya catatan pada pertemuan yang sama. */
    public boolean sudahAda(int idPendaftaran, int pertemuan, int kecualiId) throws SQLException {
        String sql = "SELECT 1 FROM kehadiran WHERE id_pendaftaran=? AND pertemuan=? AND id_kehadiran<>?";
        try (Connection c = Database.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, idPendaftaran);
            p.setInt(2, pertemuan);
            p.setInt(3, kecualiId);
            try (ResultSet r = p.executeQuery()) {
                return r.next();
            }
        }
    }

    /** Pilihan Peserta/Pendaftaran: {id_pendaftaran, label}. Pendaftaran BATAL tidak ditampilkan. */
    public List<Object[]> daftarPendaftaran() throws SQLException {
        List<Object[]> out = new ArrayList<Object[]>();
        String sql = "SELECT p.id_pendaftaran, ps.nim, ps.nama, k.nama_kelas "
                + "FROM pendaftaran p JOIN peserta ps ON ps.id_peserta = p.id_peserta "
                + "JOIN kelas k ON k.id_kelas = p.id_kelas "
                + "WHERE p.status <> 'BATAL' ORDER BY k.nama_kelas, ps.nama, p.id_pendaftaran";
        try (Connection c = Database.getConnection(); PreparedStatement p = c.prepareStatement(sql);
             ResultSet r = p.executeQuery()) {
            while (r.next()) {
                out.add(new Object[]{r.getInt(1),
                    "#" + r.getInt(1) + "  " + r.getString(2) + " - " + r.getString(3) + " | " + r.getString(4)});
            }
        }
        return out;
    }

    private void bind(PreparedStatement p, Kehadiran x) throws SQLException {
        p.setInt(1, x.getIdPendaftaran());
        p.setInt(2, x.getPertemuan());
        p.setDate(3, x.getTanggal());
        p.setString(4, x.getStatus());
        p.setString(5, x.getKeterangan());
    }
}
