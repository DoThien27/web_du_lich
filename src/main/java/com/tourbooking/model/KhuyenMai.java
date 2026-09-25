package com.tourbooking.model;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;

public class KhuyenMai {
    private int id;
    private String maKm;
    private String tenKm;
    private String moTa;
    private String loaiGiam;   // PHAN_TRAM | SO_TIEN
    private BigDecimal giaTri;
    private BigDecimal giaTriGiamToiDa; // nullable
    private int soLanSuDungToiDa; // 0 = unlimited
    private int soLanDaDung;
    private Date ngayBatDau;
    private Date ngayKetThuc;
    private String hangApDung;  // TAT_CA | BAC | VANG | KIM_CUONG
    private String trangThai;   // HOAT_DONG | TAT
    private Timestamp ngayTao;

    public KhuyenMai() {}

    /** Kiểm tra mã còn hiệu lực không */
    public boolean isValid(String hangKhachHang) {
        if (!"HOAT_DONG".equals(trangThai)) return false;
        java.sql.Date today = new java.sql.Date(System.currentTimeMillis());
        if (ngayBatDau != null && today.before(ngayBatDau)) return false;
        if (ngayKetThuc != null && today.after(ngayKetThuc)) return false;
        if (soLanSuDungToiDa > 0 && soLanDaDung >= soLanSuDungToiDa) return false;
        // Kiểm tra hạng
        if (!"TAT_CA".equals(hangApDung)) {
            int requiredLevel = getTierLevel(hangApDung);
            int userLevel = getTierLevel(hangKhachHang);
            if (userLevel < requiredLevel) return false;
        }
        return true;
    }

    /** Chuyển đổi tên hạng thành cấp độ số */
    private int getTierLevel(String hang) {
        if (hang == null) return 0;
        switch (hang) {
            case "KIM_CUONG": return 3;
            case "VANG": return 2;
            case "BAC": return 1;
            default: return 0; // TAT_CA or NONE
        }
    }

    /** Tính số tiền giảm thực tế */
    public BigDecimal tinhGiamGia(BigDecimal giaTour) {
        if ("PHAN_TRAM".equals(loaiGiam)) {
            BigDecimal giam = giaTour.multiply(giaTri).divide(BigDecimal.valueOf(100));
            if (giaTriGiamToiDa != null && giam.compareTo(giaTriGiamToiDa) > 0) {
                return giaTriGiamToiDa;
            }
            return giam;
        } else {
            return giaTri.min(giaTour); // không giảm âm
        }
    }

    // --- Getters & Setters ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getMaKm() { return maKm; }
    public void setMaKm(String maKm) { this.maKm = maKm; }
    public String getTenKm() { return tenKm; }
    public void setTenKm(String tenKm) { this.tenKm = tenKm; }
    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }
    public String getLoaiGiam() { return loaiGiam; }
    public void setLoaiGiam(String loaiGiam) { this.loaiGiam = loaiGiam; }
    public BigDecimal getGiaTri() { return giaTri; }
    public void setGiaTri(BigDecimal giaTri) { this.giaTri = giaTri; }
    public BigDecimal getGiaTriGiamToiDa() { return giaTriGiamToiDa; }
    public void setGiaTriGiamToiDa(BigDecimal giaTriGiamToiDa) { this.giaTriGiamToiDa = giaTriGiamToiDa; }
    public int getSoLanSuDungToiDa() { return soLanSuDungToiDa; }
    public void setSoLanSuDungToiDa(int soLanSuDungToiDa) { this.soLanSuDungToiDa = soLanSuDungToiDa; }
    public int getSoLanDaDung() { return soLanDaDung; }
    public void setSoLanDaDung(int soLanDaDung) { this.soLanDaDung = soLanDaDung; }
    public Date getNgayBatDau() { return ngayBatDau; }
    public void setNgayBatDau(Date ngayBatDau) { this.ngayBatDau = ngayBatDau; }
    public Date getNgayKetThuc() { return ngayKetThuc; }
    public void setNgayKetThuc(Date ngayKetThuc) { this.ngayKetThuc = ngayKetThuc; }
    public String getHangApDung() { return hangApDung; }
    public void setHangApDung(String hangApDung) { this.hangApDung = hangApDung; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    public Timestamp getNgayTao() { return ngayTao; }
    public void setNgayTao(Timestamp ngayTao) { this.ngayTao = ngayTao; }
}
