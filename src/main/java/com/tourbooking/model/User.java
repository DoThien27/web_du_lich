package com.tourbooking.model;

import java.sql.Timestamp;

public class User {
    private int id;
    private String hoTen;
    private String email;
    private String matKhau;
    private String soDienThoai;
    private String diaChi;
    private String vaiTro;
    private String phongBan; // SALE, CSKH, DIEU_HANH, KE_TOAN
    private String trangThai;
    private String hangThanhVien; // NONE, BAC, VANG, KIM_CUONG
    private java.math.BigDecimal tongChiTieu;
    private Timestamp ngayTao;

    private String gioiTinh;
    private java.sql.Date ngaySinh;
    private String avatar;
    private String cccd;

    public User() {
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getMatKhau() { return matKhau; }
    public void setMatKhau(String matKhau) { this.matKhau = matKhau; }
    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }
    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }
    public String getVaiTro() { return vaiTro; }
    public void setVaiTro(String vaiTro) { this.vaiTro = vaiTro; }
    public String getPhongBan() { return phongBan; }
    public void setPhongBan(String phongBan) { this.phongBan = phongBan; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    public String getHangThanhVien() { return hangThanhVien != null ? hangThanhVien : "NONE"; }
    public void setHangThanhVien(String hangThanhVien) { this.hangThanhVien = hangThanhVien; }
    public java.math.BigDecimal getTongChiTieu() { return tongChiTieu != null ? tongChiTieu : java.math.BigDecimal.ZERO; }
    public void setTongChiTieu(java.math.BigDecimal tongChiTieu) { this.tongChiTieu = tongChiTieu; }
    public Timestamp getNgayTao() { return ngayTao; }
    public void setNgayTao(Timestamp ngayTao) { this.ngayTao = ngayTao; }

    public String getGioiTinh() { return gioiTinh; }
    public void setGioiTinh(String gioiTinh) { this.gioiTinh = gioiTinh; }
    
    public java.sql.Date getNgaySinh() { return ngaySinh; }
    public void setNgaySinh(java.sql.Date ngaySinh) { this.ngaySinh = ngaySinh; }
    
    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
    
    public String getCccd() { return cccd; }
    public void setCccd(String cccd) { this.cccd = cccd; }

    /** Trả về tên hiển thị hạng thành viên */
    public String getHangDisplayName() {
        if (hangThanhVien == null) return "Chưa xếp hạng";
        switch (hangThanhVien) {
            case "BAC":       return "🥈 Bạc";
            case "VANG":      return "🥇 Vàng";
            case "KIM_CUONG": return "💎 Kim Cương";
            default:          return "👤 Thành viên";
        }
    }
}
