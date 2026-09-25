package com.tourbooking.model;

import java.sql.Timestamp;

public class Review {
    private int id;
    private int tourId;
    private int taiKhoanId;
    private int datTourId;   // ID đơn đặt tour (để liên kết theo schema)
    private String trangThai; // HIEN, AN
    private int soSao;       // 1-5
    private String nhanXet;
    private Timestamp ngayDanhGia;

    // For joining
    private String tenNguoiDung;
    private String tenTour;

    public Review() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getTourId() { return tourId; }
    public void setTourId(int tourId) { this.tourId = tourId; }
    public int getTaiKhoanId() { return taiKhoanId; }
    public void setTaiKhoanId(int taiKhoanId) { this.taiKhoanId = taiKhoanId; }
    public int getDatTourId() { return datTourId; }
    public void setDatTourId(int datTourId) { this.datTourId = datTourId; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    public int getSoSao() { return soSao; }
    public void setSoSao(int soSao) { this.soSao = soSao; }
    public String getNhanXet() { return nhanXet; }
    public void setNhanXet(String nhanXet) { this.nhanXet = nhanXet; }
    public Timestamp getNgayDanhGia() { return ngayDanhGia; }
    public void setNgayDanhGia(Timestamp ngayDanhGia) { this.ngayDanhGia = ngayDanhGia; }
    public String getTenNguoiDung() { return tenNguoiDung; }
    public void setTenNguoiDung(String tenNguoiDung) { this.tenNguoiDung = tenNguoiDung; }
    public String getTenTour() { return tenTour; }
    public void setTenTour(String tenTour) { this.tenTour = tenTour; }
}
