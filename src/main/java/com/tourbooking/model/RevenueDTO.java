package com.tourbooking.model;

import java.math.BigDecimal;

public class RevenueDTO {
    private String timePeriod; // "MM/yyyy" or "yyyy"
    private int totalBookings;
    private int totalTickets;
    private BigDecimal totalRevenue;
    
    public RevenueDTO() {}
    
    public RevenueDTO(String timePeriod, int totalBookings, int totalTickets, BigDecimal totalRevenue) {
        this.timePeriod = timePeriod;
        this.totalBookings = totalBookings;
        this.totalTickets = totalTickets;
        this.totalRevenue = totalRevenue;
    }
    
    public String getTimePeriod() { return timePeriod; }
    public void setTimePeriod(String timePeriod) { this.timePeriod = timePeriod; }
    
    public int getTotalBookings() { return totalBookings; }
    public void setTotalBookings(int totalBookings) { this.totalBookings = totalBookings; }
    
    public int getTotalTickets() { return totalTickets; }
    public void setTotalTickets(int totalTickets) { this.totalTickets = totalTickets; }
    
    public BigDecimal getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }
}
