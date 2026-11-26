package frontend;

import backend.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FrmPeminjaman extends JFrame {

    private JTextField txtId;
    private JTextField txtIdAnggota;
    private JTextField txtIdBuku;
    private JTextField txtTanggalPinjam;
    private JTextField txtTanggalKembali;
    private JButton btnCariAnggota;
    private JButton btnCariBuku;
    private JButton btnSimpan;
    private JButton btnTambahBaru;
    private JButton btnHapus;
    private JLabel lblNamaAnggota;
    private JLabel lblJudulBuku;
    private JTable tblPeminjaman;

    public FrmPeminjaman() {
        initComponents();
        tampilkanData();
        kosongkanForm();
    }

    private void initComponents() {
        setTitle("Form Peminjaman");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JLabel lblId = new JLabel("ID");
        JLabel lblIdAnggota = new JLabel("ID Anggota");
        JLabel lblIdBuku = new JLabel("ID Buku");
        JLabel lblTanggalPinjam = new JLabel("Tanggal Pinjam");
        JLabel lblTanggalKembali = new JLabel("Tanggal Kembali");

        txtId = new JTextField(10);
        txtId.setEnabled(false);
        txtIdAnggota = new JTextField(10);
        txtIdBuku = new JTextField(10);
        txtTanggalPinjam = new JTextField(18);
        txtTanggalKembali = new JTextField(18);

        btnCariAnggota = new JButton("Cari");
        btnCariBuku = new JButton("Cari");
        btnSimpan = new JButton("Simpan");
        btnTambahBaru = new JButton("Tambah Baru");
        btnHapus = new JButton("Hapus");

        lblNamaAnggota = new JLabel("Nama Anggota");
        lblJudulBuku = new JLabel("Judul Buku");
        JLabel lblFormatPinjam = new JLabel("Format: YYYY/MM/DD");
        JLabel lblFormatKembali = new JLabel("Format: YYYY/MM/DD");

        tblPeminjaman = new JTable();
        JScrollPane scrollPane = new JScrollPane(tblPeminjaman);
        scrollPane.setPreferredSize(new Dimension(560, 180));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;

        // Baris 0: ID
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(lblId, gbc);
        gbc.gridx = 1;
        formPanel.add(txtId, gbc);

        // Baris 1: ID Anggota + Cari + Nama Anggota
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(lblIdAnggota, gbc);
        gbc.gridx = 1;
        formPanel.add(txtIdAnggota, gbc);
        gbc.gridx = 2;
        formPanel.add(btnCariAnggota, gbc);
        gbc.gridx = 3;
        formPanel.add(lblNamaAnggota, gbc);

        // Baris 2: ID Buku + Cari + Judul Buku
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(lblIdBuku, gbc);
        gbc.gridx = 1;
        formPanel.add(txtIdBuku, gbc);
        gbc.gridx = 2;
        formPanel.add(btnCariBuku, gbc);
        gbc.gridx = 3;
        formPanel.add(lblJudulBuku, gbc);

        // Baris 3: Tanggal Pinjam
        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(lblTanggalPinjam, gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(txtTanggalPinjam, gbc);
        gbc.gridx = 3;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(lblFormatPinjam, gbc);

        // Baris 4: Tanggal Kembali
        gbc.gridx = 0;
        gbc.gridy = 4;
        formPanel.add(lblTanggalKembali, gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(txtTanggalKembali, gbc);
        gbc.gridx = 3;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(lblFormatKembali, gbc);

        // Baris 5: Simpan
        gbc.gridx = 0;
        gbc.gridy = 5;
        formPanel.add(btnSimpan, gbc);

        // Panel Tambah Baru & Hapus
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        actionPanel.setBorder(BorderFactory.createEmptyBorder(0, 6, 5, 6));
        actionPanel.add(btnTambahBaru);
        actionPanel.add(btnHapus);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(formPanel, BorderLayout.NORTH);
        topPanel.add(actionPanel, BorderLayout.SOUTH);

        setLayout(new BorderLayout());
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // Event Listeners
        btnCariAnggota.addActionListener(evt -> btnCariAnggotaActionPerformed(evt));
        btnCariBuku.addActionListener(evt -> btnCariBukuActionPerformed(evt));
        btnSimpan.addActionListener(evt -> btnSimpanActionPerformed(evt));
        btnTambahBaru.addActionListener(evt -> btnTambahBaruActionPerformed(evt));
        btnHapus.addActionListener(evt -> btnHapusActionPerformed(evt));
        tblPeminjaman.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                tblPeminjamanMouseClicked(evt);
            }
        });

        pack();
        setLocationRelativeTo(null);
    }

    public void kosongkanForm() {
        txtId.setText("0");
        txtIdAnggota.setText("");
        txtIdBuku.setText("");
        txtTanggalPinjam.setText("");
        txtTanggalKembali.setText("");
        lblNamaAnggota.setText("Nama Anggota");
        lblJudulBuku.setText("Judul Buku");
    }

    public void tampilkanData() {
        String[] kolom = { "ID", "Nama Anggota", "Judul Buku", "Tanggal Pinjam", "Tanggal Kembali" };
        ArrayList<Peminjaman> list = new Peminjaman().getAll();
        Object rowData[] = new Object[5];

        tblPeminjaman.setModel(new DefaultTableModel(new Object[][] {}, kolom));

        for (Peminjaman pem : list) {
            rowData[0] = pem.getIdpeminjaman();
            rowData[1] = pem.getAnggota().getNama();
            rowData[2] = pem.getBuku().getJudul();
            rowData[3] = pem.getTanggalpinjam();
            rowData[4] = pem.getTanggalkembali();

            ((DefaultTableModel) tblPeminjaman.getModel()).addRow(rowData);
        }
    }

    private void btnCariAnggotaActionPerformed(ActionEvent evt) {
        try {
            int id = Integer.parseInt(txtIdAnggota.getText().trim());
            Anggota ang = new Anggota().getById(id);
            if (ang.getIdanggota() != 0) {
                lblNamaAnggota.setText(ang.getNama());
            } else {
                lblNamaAnggota.setText("Anggota tidak ditemukan");
            }
        } catch (NumberFormatException e) {
            lblNamaAnggota.setText("ID harus angka");
        }
    }

    private void btnCariBukuActionPerformed(ActionEvent evt) {
        try {
            int id = Integer.parseInt(txtIdBuku.getText().trim());
            Buku buku = new Buku().getById(id);
            if (buku.getIdbuku() != 0) {
                lblJudulBuku.setText(buku.getJudul());
            } else {
                lblJudulBuku.setText("Buku tidak ditemukan");
            }
        } catch (NumberFormatException e) {
            lblJudulBuku.setText("ID harus angka");
        }
    }

    private void btnSimpanActionPerformed(ActionEvent evt) {
        try {
            int idAnggota = Integer.parseInt(txtIdAnggota.getText().trim());
            int idBuku = Integer.parseInt(txtIdBuku.getText().trim());

            Anggota ang = new Anggota().getById(idAnggota);
            Buku buku = new Buku().getById(idBuku);

            if (ang.getIdanggota() == 0 || buku.getIdbuku() == 0) {
                JOptionPane.showMessageDialog(this, "ID Anggota atau ID Buku tidak ditemukan!");
                return;
            }

            Peminjaman pem = new Peminjaman();
            pem.setIdpeminjaman(Integer.parseInt(txtId.getText()));
            pem.setAnggota(ang);
            pem.setBuku(buku);
            pem.setTanggalpinjam(txtTanggalPinjam.getText().trim());
            pem.setTanggalkembali(txtTanggalKembali.getText().trim());
            pem.save();

            txtId.setText(Integer.toString(pem.getIdpeminjaman()));
            tampilkanData();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Pastikan ID Anggota dan ID Buku berupa angka!");
        }
    }

    private void btnTambahBaruActionPerformed(ActionEvent evt) {
        kosongkanForm();
    }

    private void btnHapusActionPerformed(ActionEvent evt) {
        int row = tblPeminjaman.getSelectedRow();
        if (row < 0) {
            return;
        }
        DefaultTableModel model = (DefaultTableModel) tblPeminjaman.getModel();
        Peminjaman pem = new Peminjaman().getById(Integer.parseInt(model.getValueAt(row, 0).toString()));
        pem.delete();
        kosongkanForm();
        tampilkanData();
    }

    private void tblPeminjamanMouseClicked(MouseEvent evt) {
        DefaultTableModel model = (DefaultTableModel) tblPeminjaman.getModel();
        int row = tblPeminjaman.getSelectedRow();

        Peminjaman pem = new Peminjaman().getById(Integer.parseInt(model.getValueAt(row, 0).toString()));

        txtId.setText(String.valueOf(pem.getIdpeminjaman()));
        txtIdAnggota.setText(String.valueOf(pem.getAnggota().getIdanggota()));
        lblNamaAnggota.setText(pem.getAnggota().getNama());
        txtIdBuku.setText(String.valueOf(pem.getBuku().getIdbuku()));
        lblJudulBuku.setText(pem.getBuku().getJudul());
        txtTanggalPinjam.setText(pem.getTanggalpinjam() != null ? pem.getTanggalpinjam() : "");
        txtTanggalKembali.setText(pem.getTanggalkembali() != null ? pem.getTanggalkembali() : "");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new FrmPeminjaman().setVisible(true);
        });
    }
}