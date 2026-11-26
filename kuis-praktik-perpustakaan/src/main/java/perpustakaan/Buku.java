package perpustakaan;

/**
 * Lihat lembar soal, Bagian 1.3.
 */
public class Buku extends KoleksiFisik {

    public Buku(String kode, String judul, int tahunTerbit) {
        super(kode, judul, tahunTerbit);
    }

    @Override
    public String jenis() {
        return "Buku";
    }

    @Override
    public int batasHariPinjam() {
        return getTahunTerbit() < 2000 ? 7 : 14;
    }

    @Override
    public long dendaPerHari() {
        return getTahunTerbit() < 2000 ? 3000 : 1000;
    }
}
