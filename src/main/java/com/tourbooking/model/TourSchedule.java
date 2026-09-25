package com.tourbooking.model;

import java.sql.Date;

public class TourSchedule {
    private int id;
    private int tourId;
    private Date ngayKhoiHanh;
    private int soChoConLai;
    private String trangThai;

    public TourSchedule() {
    }

    public TourSchedule(int id, int tourId, Date ngayKhoiHanh, int soChoConLai, String trangThai) {
        this.id = id;
        this.tourId = tourId;
        this.ngayKhoiHanh = ngayKhoiHanh;
        this.soChoConLai = soChoConLai;
        this.trangThai = trangThai;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getTourId() {
        return tourId;
    }

    public void setTourId(int tourId) {
        this.tourId = tourId;
    }

    public Date getNgayKhoiHanh() {
        return ngayKhoiHanh;
    }

    public void setNgayKhoiHanh(Date ngayKhoiHanh) {
        this.ngayKhoiHanh = ngayKhoiHanh;
    }

    public int getSoChoConLai() {
        return soChoConLai;
    }

    public void setSoChoConLai(int soChoConLai) {
        this.soChoConLai = soChoConLai;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }
}
