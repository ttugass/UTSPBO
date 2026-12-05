/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package id.ac.uniska.pbo2.penjualanhewan.view;

import id.ac.uniska.pbo2.penjualanhewan.dao.HewanDAO;
import id.ac.uniska.pbo2.penjualanhewan.koneksi.Koneksi;
import id.ac.uniska.pbo2.penjualanhewan.model.Hewan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;


public class HewanFrame extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(HewanFrame.class.getName());
    
    private HewanDAO hewanDAO = new HewanDAO();

    private int idHewanDipilih = 0;

    private Map<String, Integer> daftarPenjual = new HashMap<>();
    private Map<Integer, String> namaPenjual = new HashMap<>();
    /**
     * Creates new form HewanFrame
     */
    
public HewanFrame() {
    initComponents();

    setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
    setLocationRelativeTo(null);

    // Mengatur tabel
    jTable1.setModel(new DefaultTableModel(
        new Object[][]{},
        new String[]{
            "ID", "Nama Hewan", "Spesies",
            "Usia", "Harga", "Penjual"
        }
    ));

    // Menghubungkan tombol dengan fungsi CRUD
    tambahButton.addActionListener(e -> tambahHewan());
    ubahButton.addActionListener(e -> ubahHewan());
    hapusButton.addActionListener(e -> hapusHewan());
    resetButton.addActionListener(e -> resetForm());

    // Ketika baris tabel diklik
    jTable1.getSelectionModel().addListSelectionListener(e -> {
        if (!e.getValueIsAdjusting()) {
            pilihDataTabel();
        }
    });

    // Mengambil data dari database
    loadPenjual();
    loadDataHewan();
}


private void loadPenjual() {

    penjualCOmbo.removeAllItems();
    daftarPenjual.clear();
    namaPenjual.clear();

    String sql = "SELECT id_penjual, nama_penjual FROM penjual";

    try (Connection conn = Koneksi.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {

            int id = rs.getInt("id_penjual");
            String nama = rs.getString("nama_penjual");

            penjualCOmbo.addItem(nama);

            daftarPenjual.put(nama, id);
            namaPenjual.put(id, nama);
        }

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this,
                "Gagal mengambil data penjual: " + e.getMessage());
    }
}


private void loadDataHewan() {

    DefaultTableModel model =
            (DefaultTableModel) jTable1.getModel();

    model.setRowCount(0);

    List<Hewan> daftar = hewanDAO.tampilSemua();

    for (Hewan h : daftar) {

        model.addRow(new Object[]{
            h.getIdHewan(),
            h.getNama(),
            h.getSpesies(),
            h.getUsia(),
            h.getHarga(),
            namaPenjual.getOrDefault(
                h.getIdPenjual(), "Tidak diketahui")
        });
    }
}


private void tambahHewan() {

    try {
        String nama = hewanField.getText().trim();
        String spesies = spesiesField.getText().trim();
        int usia = (int) usiaSpinner.getValue();
        double harga = Double.parseDouble(hargaField.getText());

        String penjual = (String) penjualCOmbo.getSelectedItem();

        if (nama.isEmpty() || spesies.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Nama dan spesies harus diisi!");
            return;
        }

        if (usia < 0 || harga <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Usia atau harga tidak valid!");
            return;
        }

        if (penjual == null) {
            JOptionPane.showMessageDialog(this,
                    "Pilih penjual terlebih dahulu!");
            return;
        }

        int idPenjual = daftarPenjual.get(penjual);

        Hewan h = new Hewan(
                0, nama, spesies, usia, harga, idPenjual
        );

        if (hewanDAO.tambah(h)) {

            JOptionPane.showMessageDialog(this,
                    "Data hewan berhasil ditambahkan!");

            loadDataHewan();
            resetForm();

        } else {
            JOptionPane.showMessageDialog(this,
                    "Data hewan gagal ditambahkan!");
        }

    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this,
                "Harga harus berupa angka!");
    }
}


private void pilihDataTabel() {

    int baris = jTable1.getSelectedRow();

    if (baris == -1) {
        return;
    }

    int modelRow = jTable1.convertRowIndexToModel(baris);

    DefaultTableModel model =
            (DefaultTableModel) jTable1.getModel();

    idHewanDipilih = Integer.parseInt(
            model.getValueAt(modelRow, 0).toString()
    );

    hewanField.setText(
            model.getValueAt(modelRow, 1).toString()
    );

    spesiesField.setText(
            model.getValueAt(modelRow, 2).toString()
    );

    usiaSpinner.setValue(
            Integer.parseInt(
                model.getValueAt(modelRow, 3).toString()
            )
    );

    hargaField.setText(
            model.getValueAt(modelRow, 4).toString()
    );

    penjualCOmbo.setSelectedItem(
            model.getValueAt(modelRow, 5).toString()
    );
}


private void ubahHewan() {

    if (idHewanDipilih == 0) {
        JOptionPane.showMessageDialog(this,
                "Pilih data hewan dari tabel terlebih dahulu!");
        return;
    }

    try {
        String nama = hewanField.getText().trim();
        String spesies = spesiesField.getText().trim();
        int usia = (int) usiaSpinner.getValue();
        double harga = Double.parseDouble(hargaField.getText());

        String penjual = (String) penjualCOmbo.getSelectedItem();

        if (nama.isEmpty() || spesies.isEmpty()
                || penjual == null || usia < 0 || harga <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Periksa kembali data yang dimasukkan!");
            return;
        }

        int idPenjual = daftarPenjual.get(penjual);

        Hewan h = new Hewan(
                idHewanDipilih,
                nama,
                spesies,
                usia,
                harga,
                idPenjual
        );

        if (hewanDAO.ubah(h)) {

            JOptionPane.showMessageDialog(this,
                    "Data hewan berhasil diubah!");

            loadDataHewan();
            resetForm();

        } else {
            JOptionPane.showMessageDialog(this,
                    "Data hewan gagal diubah!");
        }

    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this,
                "Harga harus berupa angka!");
    }
}


private void hapusHewan() {

    if (idHewanDipilih == 0) {
        JOptionPane.showMessageDialog(this,
                "Pilih data yang ingin dihapus!");
        return;
    }

    int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Apakah kamu yakin ingin menghapus data ini?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION
    );

    if (konfirmasi == JOptionPane.YES_OPTION) {

        if (hewanDAO.hapus(idHewanDipilih)) {

            JOptionPane.showMessageDialog(this,
                    "Data berhasil dihapus!");

            loadDataHewan();
            resetForm();

        } else {
            JOptionPane.showMessageDialog(this,
                    "Data gagal dihapus! "
                    + "Mungkin sudah digunakan dalam transaksi.");
        }
    }
}


private void resetForm() {

    hewanField.setText("");
    spesiesField.setText("");
    usiaSpinner.setValue(1);
    hargaField.setText("");

    if (penjualCOmbo.getItemCount() > 0) {
        penjualCOmbo.setSelectedIndex(0);
    }

    idHewanDipilih = 0;

    jTable1.clearSelection();
}


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane2 = new javax.swing.JScrollPane();
        atasPanel = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        hewanField = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        spesiesField = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        usiaSpinner = new javax.swing.JSpinner();
        jLabel4 = new javax.swing.JLabel();
        hargaField = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        penjualCOmbo = new javax.swing.JComboBox<>();
        tombolPanel = new javax.swing.JPanel();
        tambahButton = new javax.swing.JButton();
        ubahButton = new javax.swing.JButton();
        hapusButton = new javax.swing.JButton();
        resetButton = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Kelola Data Hewan");

        atasPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        atasPanel.setLayout(new java.awt.GridLayout(0, 1));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel6.setText("Form Data Hewan");
        atasPanel.add(jLabel6);

        jLabel1.setText("Nama Hewan");
        atasPanel.add(jLabel1);

        hewanField.addActionListener(this::hewanFieldActionPerformed);
        atasPanel.add(hewanField);

        jLabel2.setText("Spesies");
        atasPanel.add(jLabel2);
        atasPanel.add(spesiesField);

        jLabel3.setText("Usia (Tahun)");
        atasPanel.add(jLabel3);
        atasPanel.add(usiaSpinner);

        jLabel4.setText("Harga (Rp)");
        atasPanel.add(jLabel4);
        atasPanel.add(hargaField);

        jLabel5.setText("Penjual");
        atasPanel.add(jLabel5);

        penjualCOmbo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        atasPanel.add(penjualCOmbo);

        getContentPane().add(atasPanel, java.awt.BorderLayout.PAGE_START);

        tombolPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        tombolPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 5));

        tambahButton.setText("Tambah");
        tombolPanel.add(tambahButton);

        ubahButton.setText("Ubah");
        tombolPanel.add(ubahButton);

        hapusButton.setText("Hapus");
        tombolPanel.add(hapusButton);

        resetButton.setText("Reset");
        tombolPanel.add(resetButton);

        getContentPane().add(tombolPanel, java.awt.BorderLayout.SOUTH);

        jScrollPane3.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane3.setViewportView(jTable1);

        getContentPane().add(jScrollPane3, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void hewanFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_hewanFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_hewanFieldActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new HewanFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel atasPanel;
    private javax.swing.JButton hapusButton;
    private javax.swing.JTextField hargaField;
    private javax.swing.JTextField hewanField;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTable jTable1;
    private javax.swing.JComboBox<String> penjualCOmbo;
    private javax.swing.JButton resetButton;
    private javax.swing.JTextField spesiesField;
    private javax.swing.JButton tambahButton;
    private javax.swing.JPanel tombolPanel;
    private javax.swing.JButton ubahButton;
    private javax.swing.JSpinner usiaSpinner;
    // End of variables declaration//GEN-END:variables
}
