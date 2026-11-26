package frontend;

import backend.*;

public class TestBackendAnggota {
    public static void main(String[] args) {
        Anggota ang1 = new Anggota("Budi", "Malang", "081234567890");
        Anggota ang2 = new Anggota("Siti", "Surabaya", "082345678901");
        Anggota ang3 = new Anggota("Andi", "Blitar", "083456789012");

        // test insert
        ang1.save();
        ang2.save();
        ang3.save();

        // test update
        ang2.setAlamat("Sidoarjo");
        ang2.save();

        // test delete
        ang3.delete();

        // test select all
        for (Anggota a : new Anggota().getAll()) {
            System.out.println("Nama: " + a.getNama() + ", Alamat: " + a.getAlamat() + ", Telp: " + a.getTelepon());
        }

        // test search
        for (Anggota a : new Anggota().search("Malang")) {
            System.out.println("Nama: " + a.getNama() + ", Alamat: " + a.getAlamat() + ", Telp: " + a.getTelepon());
        }
    }
}