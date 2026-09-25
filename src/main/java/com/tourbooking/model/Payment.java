package com.tourbooking.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Payment {
    private int id;
    private int datTourId;
    private String phuongThuc;
    private BigDecimal soTien;
    private Timestamp ngayThanhToan;
    private String trangThaiThanhToan;
    private String chiTietGiaoDich;
    private String anhChuyenKhoan;
    private String nganHangThanhToan;

    public Payment() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getDatTourId() { return datTourId; }
    public void setDatTourId(int datTourId) { this.datTourId = datTourId; }
    public String getPhuongThuc() { return phuongThuc; }
    public void setPhuongThuc(String phuongThuc) { this.phuongThuc = phuongThuc; }
    public BigDecimal getSoTien() { return soTien; }
    public void setSoTien(BigDecimal soTien) { this.soTien = soTien; }
    public Timestamp getNgayThanhToan() { return ngayThanhToan; }
    public void setNgayThanhToan(Timestamp ngayThanhToan) { this.ngayThanhToan = ngayThanhToan; }
    public String getTrangThaiThanhToan() { return trangThaiThanhToan; }
    public void setTrangThaiThanhToan(String trangThaiThanhToan) { this.trangThaiThanhToan = trangThaiThanhToan; }
    public String getChiTietGiaoDich() { return chiTietGiaoDich; }
    public void setChiTietGiaoDich(String chiTietGiaoDich) { this.chiTietGiaoDich = chiTietGiaoDich; }

    public String getAnhChuyenKhoan() { return anhChuyenKhoan; }
    public void setAnhChuyenKhoan(String anhChuyenKhoan) { this.anhChuyenKhoan = anhChuyenKhoan; }

    public String getNganHangThanhToan() { return nganHangThanhToan; }
    public void setNganHangThanhToan(String nganHangThanhToan) { this.nganHangThanhToan = nganHangThanhToan; }
}
