package com.tourbooking.model;

import java.sql.Timestamp;

public class AuditLog {
    private int id;
    private int taiKhoanId;
    private String vaiTro;
    private String hanhDong;
    private String noiDungChiTiet;
    private String diaChiIp;
    private Timestamp thoiGian;

    public AuditLog() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getTaiKhoanId() { return taiKhoanId; }
    public void setTaiKhoanId(int taiKhoanId) { this.taiKhoanId = taiKhoanId; }
    public String getVaiTro() { return vaiTro; }
    public void setVaiTro(String vaiTro) { this.vaiTro = vaiTro; }
    public String getHanhDong() { return hanhDong; }
    public void setHanhDong(String hanhDong) { this.hanhDong = hanhDong; }
    public String getNoiDungChiTiet() { return noiDungChiTiet; }
    public void setNoiDungChiTiet(String noiDungChiTiet) { this.noiDungChiTiet = noiDungChiTiet; }
    public String getDiaChiIp() { return diaChiIp; }
    public void setDiaChiIp(String diaChiIp) { this.diaChiIp = diaChiIp; }
    public Timestamp getThoiGian() { return thoiGian; }
    public void setThoiGian(Timestamp thoiGian) { this.thoiGian = thoiGian; }
}
