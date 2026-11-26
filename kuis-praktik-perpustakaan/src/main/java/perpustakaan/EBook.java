package perpustakaan;

/**
 * Buku elektronik: bisa diunduh, tidak bisa dipinjam.
 * Lihat lembar soal, Bagian 1.4.
 */
public class EBook extends Koleksi implements DapatDiunduh {

    private final double ukuranMB;

    public EBook(String kode, String judul, int tahunTerbit, double ukuranMB) {
        super(kode, judul, tahunTerbit);
        if (ukuranMB <= 0) {
            throw new IllegalArgumentException("Ukuran E-Book harus lebih dari 0 MB");
        }
        this.ukuranMB = ukuranMB;
    }

    public double getUkuranMB() {
        return ukuranMB;
    }

    @Override
    public String jenis() {
        return "E-Book";
    }

    @Override
    public int batasUnduhanPerHari() {
        if (ukuranMB > 50) {
            return 1;
        } else {
            return 3;
        }
    }
}
