package com.tourbooking.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Booking {
    private int id;
    private String maDonHang;
    private int taiKhoanId;
    private int tourId;
    private int soLuongNguoi;
    private BigDecimal giaMoiNguoi;
    private BigDecimal tongTien;
    private BigDecimal giamGia;
    private String maKhuyenMai;
    private Timestamp ngayDat;
    private String trangThai;
    private String ghiChu;
    
    // For joining data
    private Tour tour;
    private User user;
    private Integer nguoiXuLyId;

    public Booking() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getMaDonHang() { return maDonHang; }
    public void setMaDonHang(String maDonHang) { this.maDonHang = maDonHang; }
    public int getTaiKhoanId() { return taiKhoanId; }
    public void setTaiKhoanId(int taiKhoanId) { this.taiKhoanId = taiKhoanId; }
    public int getTourId() { return tourId; }
    public void setTourId(int tourId) { this.tourId = tourId; }
    public int getSoLuongNguoi() { return soLuongNguoi; }
    public void setSoLuongNguoi(int soLuongNguoi) { this.soLuongNguoi = soLuongNguoi; }
    public BigDecimal getGiaMoiNguoi() { return giaMoiNguoi; }
    public void setGiaMoiNguoi(BigDecimal giaMoiNguoi) { this.giaMoiNguoi = giaMoiNguoi; }
    public BigDecimal getTongTien() { return tongTien; }
    public void setTongTien(BigDecimal tongTien) { this.tongTien = tongTien; }
    public BigDecimal getGiamGia() { return giamGia != null ? giamGia : BigDecimal.ZERO; }
    public void setGiamGia(BigDecimal giamGia) { this.giamGia = giamGia; }
    public String getMaKhuyenMai() { return maKhuyenMai; }
    public void setMaKhuyenMai(String maKhuyenMai) { this.maKhuyenMai = maKhuyenMai; }
    public Timestamp getNgayDat() { return ngayDat; }
    public void setNgayDat(Timestamp ngayDat) { this.ngayDat = ngayDat; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }
    public Tour getTour() { return tour; }
    public void setTour(Tour tour) { this.tour = tour; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Integer getNguoiXuLyId() { return nguoiXuLyId; }
    public void setNguoiXuLyId(Integer nguoiXuLyId) { this.nguoiXuLyId = nguoiXuLyId; }
    
    private String hoTenNguoiDat;
    private String sdtNguoiDat;
    private String emailNguoiDat;
    private String yeuCauDacBiet;

    private int slNguoiLon;
    private int slTreEm;
    private int slEmBe;
    private BigDecimal giaTreEm;
    private BigDecimal giaEmBe;
    private String ngayKhoiHanh;

    public int getSlNguoiLon() { return slNguoiLon; }
    public void setSlNguoiLon(int slNguoiLon) { this.slNguoiLon = slNguoiLon; }

    public int getSlTreEm() { return slTreEm; }
    public void setSlTreEm(int slTreEm) { this.slTreEm = slTreEm; }

    public int getSlEmBe() { return slEmBe; }
    public void setSlEmBe(int slEmBe) { this.slEmBe = slEmBe; }

    public BigDecimal getGiaTreEm() { return giaTreEm; }
    public void setGiaTreEm(BigDecimal giaTreEm) { this.giaTreEm = giaTreEm; }

    public BigDecimal getGiaEmBe() { return giaEmBe; }
    public void setGiaEmBe(BigDecimal giaEmBe) { this.giaEmBe = giaEmBe; }

    public String getNgayKhoiHanh() { return ngayKhoiHanh; }
    public void setNgayKhoiHanh(String ngayKhoiHanh) { this.ngayKhoiHanh = ngayKhoiHanh; }

    public String getHoTenNguoiDat() { return hoTenNguoiDat; }
    public void setHoTenNguoiDat(String hoTenNguoiDat) { this.hoTenNguoiDat = hoTenNguoiDat; }

    public String getSdtNguoiDat() { return sdtNguoiDat; }
    public void setSdtNguoiDat(String sdtNguoiDat) { this.sdtNguoiDat = sdtNguoiDat; }

    public String getEmailNguoiDat() { return emailNguoiDat; }
    public void setEmailNguoiDat(String emailNguoiDat) { this.emailNguoiDat = emailNguoiDat; }

    public String getYeuCauDacBiet() { return yeuCauDacBiet; }
    public void setYeuCauDacBiet(String yeuCauDacBiet) { this.yeuCauDacBiet = yeuCauDacBiet; }
}
