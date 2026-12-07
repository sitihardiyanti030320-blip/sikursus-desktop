package util;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import javax.imageio.ImageIO;

/**
 * Menyimpan dan membaca foto profil.
 * File foto disalin ke folder "foto_profil" di dalam folder project,
 * sedangkan database hanya menyimpan nama filenya.
 */
public final class FotoUtil {

    private static final File FOLDER = new File("foto_profil");
    private static final long UKURAN_MAKSIMAL = 2L * 1024 * 1024; // 2 MB

    private FotoUtil() {}

    /** Mengembalikan pesan kesalahan, atau null jika file foto valid. */
    public static String validasi(File file) {
        String nama = file.getName().toLowerCase();

        if (!(nama.endsWith(".jpg") || nama.endsWith(".jpeg")
                || nama.endsWith(".png"))) {
            return "Foto harus berformat JPG, JPEG, atau PNG.";
        }

        if (file.length() > UKURAN_MAKSIMAL) {
            return "Ukuran foto maksimal 2 MB.";
        }

        if (baca(file) == null) {
            return "File tidak dapat dibaca sebagai gambar.";
        }

        return null;
    }

    /** Menyalin foto ke folder project dan mengembalikan nama file barunya. */
    public static String simpan(File sumber, int idUser) throws IOException {
        if (!FOLDER.exists() && !FOLDER.mkdirs()) {
            throw new IOException("Folder foto_profil gagal dibuat.");
        }

        String nama = sumber.getName();
        String ekstensi = nama.substring(nama.lastIndexOf('.')).toLowerCase();
        String namaBaru = "user_" + idUser + "_"
                + System.currentTimeMillis() + ekstensi;

        Files.copy(sumber.toPath(), new File(FOLDER, namaBaru).toPath(),
                StandardCopyOption.REPLACE_EXISTING);

        return namaBaru;
    }

    /** Membaca foto yang tersimpan. Mengembalikan null jika tidak ada. */
    public static BufferedImage muat(String namaFile) {
        if (namaFile == null || namaFile.trim().isEmpty()) {
            return null;
        }
        return baca(new File(FOLDER, namaFile));
    }

    /** Menghapus file foto di folder foto_profil. */
    public static void hapus(String namaFile) {
        if (namaFile != null && !namaFile.trim().isEmpty()) {
            new File(FOLDER, namaFile).delete();
        }
    }

    public static BufferedImage baca(File file) {
        try {
            return file.isFile() ? ImageIO.read(file) : null;
        } catch (IOException ex) {
            return null;
        }
    }
}