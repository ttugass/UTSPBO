
package id.ac.uniska.pbo2.penjualanhewan.model;

public class Hewan {

    private int idHewan;
    private String nama;
    private String spesies;
    private int usia;
    private double harga;
    private int idPenjual;

    // Constructor kosong
    public Hewan() {
    }

    // Constructor dengan parameter
    public Hewan(int idHewan, String nama, String spesies,
                 int usia, double harga, int idPenjual) {

        this.idHewan = idHewan;
        this.nama = nama;
        this.spesies = spesies;
        this.usia = usia;
        this.harga = harga;
        this.idPenjual = idPenjual;
    }

    // Getter dan Setter
    public int getIdHewan() {
        return idHewan;
    }

    public void setIdHewan(int idHewan) {
        this.idHewan = idHewan;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getSpesies() {
        return spesies;
    }

    public void setSpesies(String spesies) {
        this.spesies = spesies;
    }

    public int getUsia() {
        return usia;
    }

    public void setUsia(int usia) {
        this.usia = usia;
    }

    public double getHarga() {
        return harga;
    }

    public void setHarga(double harga) {
        this.harga = harga;
    }

    public int getIdPenjual() {
        return idPenjual;
    }

    public void setIdPenjual(int idPenjual) {
        this.idPenjual = idPenjual;
    }
}
