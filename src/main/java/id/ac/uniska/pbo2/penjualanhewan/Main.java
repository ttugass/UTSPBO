package id.ac.uniska.pbo2.penjualanhewan;

import id.ac.uniska.pbo2.penjualanhewan.koneksi.Koneksi;
import java.sql.Connection;
import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {

        try {
            Connection conn = Koneksi.getConnection();

            System.out.println("Koneksi Database Berhasil!");

            conn.close();

        } catch (SQLException e) {
            System.out.println("Koneksi Database Gagal!");
            System.out.println(e.getMessage());
        }
    }
}