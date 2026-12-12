package model;

import java.sql.Date;

/** Kehadiran peserta pada satu pertemuan kelas (UAS III). */
public class Kehadiran {
    public static final String[] STATUS = {"HADIR", "IZIN", "SAKIT", "ALPHA"};

    private int idKehadiran;
    private int idPendaftaran;
    private int pertemuan;
    private Date tanggal;
    private String status;
    private String keterangan;
    private String nim;
    private String namaPeserta;
    private String namaKelas;

    public int getIdKehadiran() { return idKehadiran; }
    public void setIdKehadiran(int idKehadiran) { this.idKehadiran = idKehadiran; }
    public int getIdPendaftaran() { return idPendaftaran; }
    public void setIdPendaftaran(int idPendaftaran) { this.idPendaftaran = idPendaftaran; }
    public int getPertemuan() { return pertemuan; }
    public void setPertemuan(int pertemuan) {
        if (pertemuan < 1 || pertemuan > 40) throw new IllegalArgumentException("Pertemuan harus antara 1 dan 40");
        this.pertemuan = pertemuan;
    }
    public Date getTanggal() { return tanggal; }
    public void setTanggal(Date tanggal) {
        if (tanggal == null) throw new IllegalArgumentException("Tanggal wajib diisi");
        this.tanggal = tanggal;
    }
    public String getStatus() { return status; }
    public void setStatus(String status) {
        String value = status == null ? "" : status.trim().toUpperCase();
        for (String s : STATUS) {
            if (s.equals(value)) { this.status = value; return; }
        }
        throw new IllegalArgumentException("Status kehadiran tidak valid");
    }
    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) {
        String v = keterangan == null ? "" : keterangan.trim();
        if (v.length() > 255) throw new IllegalArgumentException("Keterangan maksimal 255 karakter");
        this.keterangan = v.isEmpty() ? null : v;
    }
    public String getNim() { return nim; }
    public void setNim(String nim) { this.nim = nim; }
    public String getNamaPeserta() { return namaPeserta; }
    public void setNamaPeserta(String namaPeserta) { this.namaPeserta = namaPeserta; }
    public String getNamaKelas() { return namaKelas; }
    public void setNamaKelas(String namaKelas) { this.namaKelas = namaKelas; }
}
