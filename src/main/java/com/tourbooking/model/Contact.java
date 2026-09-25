package com.tourbooking.model;

import java.sql.Timestamp;

public class Contact {
    private int id;
    private Integer taiKhoanId; // Có thể null
    private String hoTen;
    private String email;
    private String tieuDe;
    private String noiDung;
    private String phanHoiCuaAdmin;
    private String trangThai; // CHO_PHAN_HOI, DA_PHAN_HOI
    private Timestamp ngayGui;
    private Timestamp ngayPhanHoi;
    private Integer nguoiPhanHoiId;

    public Contact() {
    }

    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public Integer getTaiKhoanId() {
        return taiKhoanId;
    }
    public void setTaiKhoanId(Integer taiKhoanId) {
        this.taiKhoanId = taiKhoanId;
    }
    public String getHoTen() {
        return hoTen;
    }
    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public String getTieuDe() {
        return tieuDe;
    }
    public void setTieuDe(String tieuDe) {
        this.tieuDe = tieuDe;
    }
    public String getNoiDung() {
        return noiDung;
    }
    public void setNoiDung(String noiDung) {
        this.noiDung = noiDung;
    }
    public String getPhanHoiCuaAdmin() {
        return phanHoiCuaAdmin;
    }
    public void setPhanHoiCuaAdmin(String phanHoiCuaAdmin) {
        this.phanHoiCuaAdmin = phanHoiCuaAdmin;
    }
    public String getTrangThai() {
        return trangThai;
    }
    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }
    public Timestamp getNgayGui() {
        return ngayGui;
    }
    public void setNgayGui(Timestamp ngayGui) {
        this.ngayGui = ngayGui;
    }
    public Timestamp getNgayPhanHoi() {
        return ngayPhanHoi;
    }
    public void setNgayPhanHoi(Timestamp ngayPhanHoi) {
        this.ngayPhanHoi = ngayPhanHoi;
    }
    public Integer getNguoiPhanHoiId() {
        return nguoiPhanHoiId;
    }
    public void setNguoiPhanHoiId(Integer nguoiPhanHoiId) {
        this.nguoiPhanHoiId = nguoiPhanHoiId;
    }
}
