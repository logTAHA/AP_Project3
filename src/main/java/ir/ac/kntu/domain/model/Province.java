package ir.ac.kntu.domain.model;

import java.sql.Timestamp;

public class Province {
    private int provinceId;
    private String name;
    private double latitude;
    private double longitude;
    private Timestamp createdAt;

    public int getId() {
        return provinceId;
    }

    public void setId(int provinceId) {
        this.provinceId = provinceId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
