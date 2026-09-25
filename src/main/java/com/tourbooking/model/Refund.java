package com.tourbooking.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Refund {
    private int id;
    private int datTourId;
    private BigDecimal soTienHoan;
    private String lyDo;
    private Timestamp ngayYeuCau;
    private String trangThaiHoan;
    private Integer nguoiDuyetId;

    public Refund() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getDatTourId() { return datTourId; }
    public void setDatTourId(int datTourId) { this.datTourId = datTourId; }
    public BigDecimal getSoTienHoan() { return soTienHoan; }
    public void setSoTienHoan(BigDecimal soTienHoan) { this.soTienHoan = soTienHoan; }
    public String getLyDo() { return lyDo; }
    public void setLyDo(String lyDo) { this.lyDo = lyDo; }
    public Timestamp getNgayYeuCau() { return ngayYeuCau; }
    public void setNgayYeuCau(Timestamp ngayYeuCau) { this.ngayYeuCau = ngayYeuCau; }
    public String getTrangThaiHoan() { return trangThaiHoan; }
    public void setTrangThaiHoan(String trangThaiHoan) { this.trangThaiHoan = trangThaiHoan; }
    public Integer getNguoiDuyetId() { return nguoiDuyetId; }
    public void setNguoiDuyetId(Integer nguoiDuyetId) { this.nguoiDuyetId = nguoiDuyetId; }
}
