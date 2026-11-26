package perpustakaan;

/**
 * Induk semua jenis anggota perpustakaan.
 * Lihat lembar soal, Bagian 2.
 */
public abstract class Anggota {

    private final String id;
    private final String nama;

    protected Anggota(String id, String nama) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID anggota tidak boleh kosong");
        }
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama anggota tidak boleh kosong");
        }
        this.id = id.trim();
        this.nama = nama.trim();
    }

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public abstract int maksPinjamanAktif();

    protected abstract double faktorDenda();

    public final long hitungDendaAkhir(long dendaDasar) {
        if (dendaDasar <= 0) {
            return 0;
        }
        long hasil = Math.round(dendaDasar * faktorDenda());
        if (hasil <= 0) {
            return 0;
        }
        return ((hasil + 99) / 100) * 100;
    }
}
