
package id.ac.uniska.pbo2.penjualanhewan.dao;

import id.ac.uniska.pbo2.penjualanhewan.koneksi.Koneksi;
import id.ac.uniska.pbo2.penjualanhewan.model.Hewan;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HewanDAO {

    // CREATE: Menambahkan data hewan
    public boolean tambah(Hewan hewan) {

        String sql = "INSERT INTO hewan "
                + "(nama, spesies, usia, harga, id_penjual) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, hewan.getNama());
            ps.setString(2, hewan.getSpesies());
            ps.setInt(3, hewan.getUsia());
            ps.setDouble(4, hewan.getHarga());
            ps.setInt(5, hewan.getIdPenjual());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal menambahkan: " + e.getMessage());
            return false;
        }
    }

    // READ: Menampilkan semua data hewan
    public List<Hewan> tampilSemua() {

        List<Hewan> daftar = new ArrayList<>();

        String sql = "SELECT * FROM hewan ORDER BY id_hewan ASC";

        try (Connection conn = Koneksi.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                Hewan h = new Hewan();

                h.setIdHewan(rs.getInt("id_hewan"));
                h.setNama(rs.getString("nama"));
                h.setSpesies(rs.getString("spesies"));
                h.setUsia(rs.getInt("usia"));
                h.setHarga(rs.getDouble("harga"));
                h.setIdPenjual(rs.getInt("id_penjual"));

                daftar.add(h);
            }

        } catch (SQLException e) {
            System.out.println("Gagal mengambil data: " + e.getMessage());
        }

        return daftar;
    }

    // UPDATE: Mengubah data hewan
    public boolean ubah(Hewan hewan) {

        String sql = "UPDATE hewan SET nama=?, spesies=?, "
                + "usia=?, harga=?, id_penjual=? "
                + "WHERE id_hewan=?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, hewan.getNama());
            ps.setString(2, hewan.getSpesies());
            ps.setInt(3, hewan.getUsia());
            ps.setDouble(4, hewan.getHarga());
            ps.setInt(5, hewan.getIdPenjual());
            ps.setInt(6, hewan.getIdHewan());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal mengubah: " + e.getMessage());
            return false;
        }
    }

    // DELETE: Menghapus data hewan
    public boolean hapus(int idHewan) {

        String sql = "DELETE FROM hewan WHERE id_hewan=?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idHewan);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal menghapus: " + e.getMessage());
            return false;
        }
    }
}
