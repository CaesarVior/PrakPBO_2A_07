package perpustakaan;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Logika peminjaman dan pengembalian.
 * Lihat lembar soal, Bagian 3.
 */
public class LayananPeminjaman {

    private final RepositoriPeminjaman repositori;
    private final Notifikasi notifikasi;

    public LayananPeminjaman(RepositoriPeminjaman repositori, Notifikasi notifikasi) {
        if (repositori == null) {
            throw new IllegalArgumentException("Repositori tidak boleh null");
        }
        if (notifikasi == null) {
            throw new IllegalArgumentException("Notifikasi tidak boleh null");
        }
        this.repositori = repositori;
        this.notifikasi = notifikasi;
    }

    public Peminjaman pinjam(Anggota anggota, KoleksiFisik koleksi, LocalDate tanggal) {
        if (anggota == null || koleksi == null || tanggal == null) {
            throw new IllegalArgumentException("Anggota, koleksi, dan tanggal tidak boleh null");
        }
        if (sedangDipinjam(koleksi)) {
            throw new IllegalStateException("Koleksi sedang dipinjam");
        }
        if (jumlahPinjamanAktif(anggota.getId()) >= anggota.maksPinjamanAktif()) {
            throw new IllegalStateException("Batas pinjaman tercapai");
        }

        LocalDate jatuhTempo = tanggal.plusDays(koleksi.batasHariPinjam());
        Peminjaman peminjaman = new Peminjaman(anggota, koleksi, tanggal, jatuhTempo);
        repositori.simpan(peminjaman);
        return peminjaman;
    }

    public long kembalikan(String kodeKoleksi, LocalDate tanggalKembali) {
        if (kodeKoleksi == null || kodeKoleksi.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode koleksi tidak boleh kosong");
        }
        if (tanggalKembali == null) {
            throw new IllegalArgumentException("Tanggal kembali tidak boleh null");
        }

        String kode = kodeKoleksi.trim().toUpperCase();
        Peminjaman aktif = cariPinjamanAktif(kode);
        if (aktif == null) {
            throw new IllegalArgumentException("Koleksi tidak sedang dipinjam: " + kode);
        }
        if (tanggalKembali.isBefore(aktif.getTanggalPinjam())) {
            throw new IllegalArgumentException("Tanggal kembali tidak boleh sebelum tanggal pinjam");
        }

        long hariTerlambat = ChronoUnit.DAYS.between(aktif.getJatuhTempo(), tanggalKembali);
        long dendaDasar = aktif.getKoleksi().hitungDenda((int) Math.max(0, hariTerlambat));
        long dendaAkhir = aktif.getAnggota().hitungDendaAkhir(dendaDasar);

        aktif.selesai(tanggalKembali, dendaAkhir);

        if (dendaAkhir > 0) {
            String pesan = String.format(
                    "Denda Rp%s untuk \"%s\", terlambat %d hari",
                    formatRibuan(dendaAkhir),
                    aktif.getKoleksi().getJudul(),
                    hariTerlambat);
            notifikasi.kirim(aktif.getAnggota(), pesan);
        }

        return dendaAkhir;
    }

    public int jumlahPinjamanAktif(String idAnggota) {
        String id = validasiIdAnggota(idAnggota);
        int jumlah = 0;
        for (Peminjaman p : repositori.semua()) {
            if (p.isAktif() && p.getAnggota().getId().equals(id)) {
                jumlah++;
            }
        }
        return jumlah;
    }

    public long totalDenda(String idAnggota) {
        String id = validasiIdAnggota(idAnggota);
        long total = 0;
        for (Peminjaman p : repositori.semua()) {
            if (!p.isAktif() && p.getAnggota().getId().equals(id)) {
                total += p.getDenda();
            }
        }
        return total;
    }

    public List<Peminjaman> daftarTerlambat(LocalDate hariIni) {
        if (hariIni == null) {
            throw new IllegalArgumentException("Tanggal hari ini tidak boleh null");
        }
        return repositori.semua().stream()
                .filter(p -> p.isAktif() && p.getJatuhTempo().isBefore(hariIni))
                .sorted(Comparator.comparing(Peminjaman::getJatuhTempo)
                        .thenComparing(p -> p.getKoleksi().getKode()))
                .toList();
    }

    private boolean sedangDipinjam(KoleksiFisik koleksi) {
        for (Peminjaman p : repositori.semua()) {
            if (p.isAktif() && p.getKoleksi().equals(koleksi)) {
                return true;
            }
        }
        return false;
    }

    private Peminjaman cariPinjamanAktif(String kodeNormal) {
        for (Peminjaman p : repositori.semua()) {
            if (p.isAktif() && p.getKoleksi().getKode().equals(kodeNormal)) {
                return p;
            }
        }
        return null;
    }

    private String validasiIdAnggota(String idAnggota) {
        if (idAnggota == null || idAnggota.trim().isEmpty()) {
            throw new IllegalArgumentException("ID anggota tidak boleh kosong");
        }
        return idAnggota.trim();
    }

    private String formatRibuan(long nominal) {
        return NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")).format(nominal);
    }
}
