package perpustakaan;

/**
 * Lihat lembar soal, Bagian 2.
 */
public class Alumni extends Anggota {

    public Alumni(String id, String nama) {
        super(id, nama);
    }

    @Override
    public int maksPinjamanAktif() {
        return 1;
    }

    @Override
    protected double faktorDenda() {
        return 1.5;
    }
}
