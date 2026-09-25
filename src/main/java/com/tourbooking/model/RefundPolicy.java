package com.tourbooking.model;

public class RefundPolicy {
    private int id;
    private int soNgayTruocKhoiHanh;
    private int phanTramHoanTien;
    private String moTa;

    public RefundPolicy() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getSoNgayTruocKhoiHanh() { return soNgayTruocKhoiHanh; }
    public void setSoNgayTruocKhoiHanh(int soNgayTruocKhoiHanh) { this.soNgayTruocKhoiHanh = soNgayTruocKhoiHanh; }
    
    public int getPhanTramHoanTien() { return phanTramHoanTien; }
    public void setPhanTramHoanTien(int phanTramHoanTien) { this.phanTramHoanTien = phanTramHoanTien; }
    
    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }
}
