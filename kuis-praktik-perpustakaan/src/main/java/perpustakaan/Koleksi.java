package perpustakaan;

import java.util.Objects;

/**
 * Induk semua koleksi perpustakaan.
 * Lihat lembar soal, Bagian 1.1.
 */
public abstract class Koleksi {

    private final String kode;
    private final String judul;
    private final int tahunTerbit;

    protected Koleksi(String kode, String judul, int tahunTerbit) {
        if (kode == null || kode.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode koleksi tidak boleh kosong");
        }
        if (judul == null || judul.trim().isEmpty()) {
            throw new IllegalArgumentException("Judul koleksi tidak boleh kosong");
        }
        if (tahunTerbit < 1900) {
            throw new IllegalArgumentException("Tahun terbit minimal 1900");
        }
        this.kode = kode.trim().toUpperCase();
        this.judul = judul.trim();
        this.tahunTerbit = tahunTerbit;
    }

    public String getKode() {
        return kode;
    }

    public String getJudul() {
        return judul;
    }

    public int getTahunTerbit() {
        return tahunTerbit;
    }

    /** Nama jenis koleksi, misalnya "Buku". */
    public abstract String jenis();

    public String info() {
        return String.format("[%s] %s - %s (%d)", jenis(), kode, judul, tahunTerbit);
    }

    @Override
    public final boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Koleksi other)) {
            return false;
        }
        return Objects.equals(kode, other.kode);
    }

    @Override
    public final int hashCode() {
        return Objects.hash(kode);
    }
}
