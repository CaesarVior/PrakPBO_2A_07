package backend;

import java.sql.*;
import java.util.ArrayList;

public class Peminjaman {
    private int idpeminjaman;
    private Anggota anggota = new Anggota();
    private Buku buku = new Buku();
    private String tanggalpinjam;
    private String tanggalkembali;

    public int getIdpeminjaman() {
        return idpeminjaman;
    }

    public void setIdpeminjaman(int idpeminjaman) {
        this.idpeminjaman = idpeminjaman;
    }

    public Anggota getAnggota() {
        return anggota;
    }

    public void setAnggota(Anggota anggota) {
        this.anggota = anggota;
    }

    public Buku getBuku() {
        return buku;
    }

    public void setBuku(Buku buku) {
        this.buku = buku;
    }

    public String getTanggalpinjam() {
        return tanggalpinjam;
    }

    public void setTanggalpinjam(String tanggalpinjam) {
        this.tanggalpinjam = tanggalpinjam;
    }

    public String getTanggalkembali() {
        return tanggalkembali;
    }

    public void setTanggalkembali(String tanggalkembali) {
        this.tanggalkembali = tanggalkembali;
    }

    public Peminjaman() {
    }

    public Peminjaman(Anggota anggota, Buku buku, String tanggalpinjam, String tanggalkembali) {
        this.anggota = anggota;
        this.buku = buku;
        this.tanggalpinjam = tanggalpinjam;
        this.tanggalkembali = tanggalkembali;
    }

    public Peminjaman getById(int id) {
        Peminjaman pem = new Peminjaman();
        ResultSet rs = DBHelper.selectQuery("SELECT "
                + "     p.idpeminjaman AS idpeminjaman, "
                + "     p.tanggalpinjam AS tanggalpinjam, "
                + "     p.tanggalkembali AS tanggalkembali, "
                + "     a.idanggota AS idanggota, "
                + "     a.nama AS nama, "
                + "     a.alamat AS alamat, "
                + "     a.telepon AS telepon, "
                + "     b.idbuku AS idbuku, "
                + "     b.judul AS judul, "
                + "     b.penerbit AS penerbit, "
                + "     b.penulis AS penulis "
                + "     FROM peminjaman p "
                + "     LEFT JOIN anggota a ON p.idanggota = a.idanggota "
                + "     LEFT JOIN buku b ON p.idbuku = b.idbuku "
                + "     WHERE p.idpeminjaman = '" + id + "'");

        try {
            while (rs.next()) {
                pem = new Peminjaman();
                pem.setIdpeminjaman(rs.getInt("idpeminjaman"));
                pem.getAnggota().setIdanggota(rs.getInt("idanggota"));
                pem.getAnggota().setNama(rs.getString("nama"));
                pem.getAnggota().setAlamat(rs.getString("alamat"));
                pem.getAnggota().setTelepon(rs.getString("telepon"));
                pem.getBuku().setIdbuku(rs.getInt("idbuku"));
                pem.getBuku().setJudul(rs.getString("judul"));
                pem.getBuku().setPenerbit(rs.getString("penerbit"));
                pem.getBuku().setPenulis(rs.getString("penulis"));
                pem.setTanggalpinjam(rs.getString("tanggalpinjam"));
                pem.setTanggalkembali(rs.getString("tanggalkembali"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return pem;
    }

    public ArrayList<Peminjaman> getAll() {
        ArrayList<Peminjaman> ListPeminjaman = new ArrayList();

        ResultSet rs = DBHelper.selectQuery("SELECT "
                + "     p.idpeminjaman AS idpeminjaman, "
                + "     p.tanggalpinjam AS tanggalpinjam, "
                + "     p.tanggalkembali AS tanggalkembali, "
                + "     a.idanggota AS idanggota, "
                + "     a.nama AS nama, "
                + "     a.alamat AS alamat, "
                + "     a.telepon AS telepon, "
                + "     b.idbuku AS idbuku, "
                + "     b.judul AS judul, "
                + "     b.penerbit AS penerbit, "
                + "     b.penulis AS penulis "
                + "     FROM peminjaman p "
                + "     LEFT JOIN anggota a ON p.idanggota = a.idanggota "
                + "     LEFT JOIN buku b ON p.idbuku = b.idbuku ");

        try {
            while (rs.next()) {
                Peminjaman pem = new Peminjaman();
                pem.setIdpeminjaman(rs.getInt("idpeminjaman"));
                pem.getAnggota().setIdanggota(rs.getInt("idanggota"));
                pem.getAnggota().setNama(rs.getString("nama"));
                pem.getAnggota().setAlamat(rs.getString("alamat"));
                pem.getAnggota().setTelepon(rs.getString("telepon"));
                pem.getBuku().setIdbuku(rs.getInt("idbuku"));
                pem.getBuku().setJudul(rs.getString("judul"));
                pem.getBuku().setPenerbit(rs.getString("penerbit"));
                pem.getBuku().setPenulis(rs.getString("penulis"));
                pem.setTanggalpinjam(rs.getString("tanggalpinjam"));
                pem.setTanggalkembali(rs.getString("tanggalkembali"));

                ListPeminjaman.add(pem);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return ListPeminjaman;
    }

    public ArrayList<Peminjaman> search(String keyword) {
        ArrayList<Peminjaman> ListPeminjaman = new ArrayList();

        ResultSet rs = DBHelper.selectQuery("SELECT "
                + "     p.idpeminjaman AS idpeminjaman, "
                + "     p.tanggalpinjam AS tanggalpinjam, "
                + "     p.tanggalkembali AS tanggalkembali, "
                + "     a.idanggota AS idanggota, "
                + "     a.nama AS nama, "
                + "     a.alamat AS alamat, "
                + "     a.telepon AS telepon, "
                + "     b.idbuku AS idbuku, "
                + "     b.judul AS judul, "
                + "     b.penerbit AS penerbit, "
                + "     b.penulis AS penulis "
                + "     FROM peminjaman p "
                + "     LEFT JOIN anggota a ON p.idanggota = a.idanggota "
                + "     LEFT JOIN buku b ON p.idbuku = b.idbuku "
                + "     WHERE a.nama LIKE '%" + keyword + "%' "
                + "         OR b.judul LIKE '%" + keyword + "%' "
                + "         OR p.tanggalpinjam LIKE '%" + keyword + "%' "
                + "         OR p.tanggalkembali LIKE '%" + keyword + "%' ");

        try {
            while (rs.next()) {
                Peminjaman pem = new Peminjaman();
                pem.setIdpeminjaman(rs.getInt("idpeminjaman"));
                pem.getAnggota().setIdanggota(rs.getInt("idanggota"));
                pem.getAnggota().setNama(rs.getString("nama"));
                pem.getAnggota().setAlamat(rs.getString("alamat"));
                pem.getAnggota().setTelepon(rs.getString("telepon"));
                pem.getBuku().setIdbuku(rs.getInt("idbuku"));
                pem.getBuku().setJudul(rs.getString("judul"));
                pem.getBuku().setPenerbit(rs.getString("penerbit"));
                pem.getBuku().setPenulis(rs.getString("penulis"));
                pem.setTanggalpinjam(rs.getString("tanggalpinjam"));
                pem.setTanggalkembali(rs.getString("tanggalkembali"));

                ListPeminjaman.add(pem);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return ListPeminjaman;
    }

    public void save() {
        String tglKembaliSql = (this.tanggalkembali == null || this.tanggalkembali.trim().isEmpty())
                ? "NULL"
                : "'" + this.tanggalkembali + "'";

        if (getById(idpeminjaman).getIdpeminjaman() == 0) {
            String SQL = "INSERT INTO peminjaman (idanggota, idbuku, tanggalpinjam, tanggalkembali) VALUES("
                    + "     '" + this.getAnggota().getIdanggota() + "', "
                    + "     '" + this.getBuku().getIdbuku() + "', "
                    + "     '" + this.tanggalpinjam + "', "
                    + "     " + tglKembaliSql + " "
                    + "     )";
            this.idpeminjaman = DBHelper.insertQueryGetId(SQL);
        } else {
            String SQL = "UPDATE peminjaman SET "
                    + "     idanggota = '" + this.getAnggota().getIdanggota() + "', "
                    + "     idbuku = '" + this.getBuku().getIdbuku() + "', "
                    + "     tanggalpinjam = '" + this.tanggalpinjam + "', "
                    + "     tanggalkembali = " + tglKembaliSql + " "
                    + "     WHERE idpeminjaman = '" + this.idpeminjaman + "'";
            DBHelper.executeQuery(SQL);
        }
    }

    public void delete() {
        String SQL = "DELETE FROM peminjaman WHERE idpeminjaman = '" + this.idpeminjaman + "'";
        DBHelper.executeQuery(SQL);
    }
}