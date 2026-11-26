package perpustakaan;

/**
 * Koleksi yang bisa dipinjam dan dibawa pulang.
 * Lihat lembar soal, Bagian 1.2.
 */
public abstract class KoleksiFisik extends Koleksi implements DapatDipinjam {

    protected KoleksiFisik(String kode, String judul, int tahunTerbit) {
        super(kode, judul, tahunTerbit);
    }

    protected long dendaMaksimum() {
        return 10 * dendaPerHari();
    }

    @Override
    public final long hitungDenda(int hariTerlambat) {
        if (hariTerlambat <= 0) {
            return 0;
        }
        long total = (long) hariTerlambat * dendaPerHari();
        return Math.min(total, dendaMaksimum());
    }
}
