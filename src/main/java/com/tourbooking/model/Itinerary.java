package com.tourbooking.model;

public class Itinerary {
    private int id;
    private int tourId;
    private int ngayThu;
    private String tieuDe;
    private String noiDung;
    private String diaDiem;
    private String thoiGian;
    private String buaAn;
    private String hinhAnh;

    public Itinerary() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getTourId() { return tourId; }
    public void setTourId(int tourId) { this.tourId = tourId; }
    
    public int getNgayThu() { return ngayThu; }
    public void setNgayThu(int ngayThu) { this.ngayThu = ngayThu; }
    
    public String getTieuDe() { return tieuDe; }
    public void setTieuDe(String tieuDe) { this.tieuDe = tieuDe; }
    
    public String getNoiDung() { return noiDung; }
    public void setNoiDung(String noiDung) { this.noiDung = noiDung; }
    
    public String getDiaDiem() { return diaDiem; }
    public void setDiaDiem(String diaDiem) { this.diaDiem = diaDiem; }
    
    public String getThoiGian() { return thoiGian; }
    public void setThoiGian(String thoiGian) { this.thoiGian = thoiGian; }
    
    public String getBuaAn() { return buaAn; }
    public void setBuaAn(String buaAn) { this.buaAn = buaAn; }
    
    public String getHinhAnh() { return hinhAnh; }
    public void setHinhAnh(String hinhAnh) { this.hinhAnh = hinhAnh; }
}
