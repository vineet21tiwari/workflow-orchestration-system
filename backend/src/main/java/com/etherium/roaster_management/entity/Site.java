package com.etherium.roaster_management.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.AllArgsConstructor;


@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Site {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "client_id")
    private Client client;

    private String siteLocationName;
    private String shortName;
    private String jobRefNo;
    private Boolean status;
    private String flatBillingRate;
    private String alertNotificationRecipient;
    private String externalId;
    private String remindShiftBefore;
    private String address;
    private String geoFenceRadius;
    private double latitude;
    private double longitude;
    private String postalCode;
    private String state;
    private String timeZone;
    private String townSuburb;



    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public String getSiteLocationName() {
        return siteLocationName;
    }

    public void setSiteLocationName(String siteLocationName) {
        this.siteLocationName = siteLocationName;
    }

    public String getShortName() {
        return shortName;
    }

    public void setShortName(String shortName) {
        this.shortName = shortName;
    }

    public String getJobRefNo() {
        return jobRefNo;
    }

    public void setJobRefNo(String jobRefNo) {
        this.jobRefNo = jobRefNo;
    }

    public Boolean getStatus() {
        return status;
    }

    public void setStatus(Boolean status) {
        this.status = status;
    }

    public String getFlatBillingRate() {
        return flatBillingRate;
    }

    public void setFlatBillingRate(String flatBillingRate) {
        this.flatBillingRate = flatBillingRate;
    }

    public String getAlertNotificationRecipient() {
        return alertNotificationRecipient;
    }

    public void setAlertNotificationRecipient(String alertNotificationRecipient) {
        this.alertNotificationRecipient = alertNotificationRecipient;
    }

    public String getExternalId() {
        return externalId;
    }

    public void setExternalId(String externalId) {
        this.externalId = externalId;
    }

    public String getRemindShiftBefore() {
        return remindShiftBefore;
    }

    public void setRemindShiftBefore(String remindShiftBefore) {
        this.remindShiftBefore = remindShiftBefore;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getGeoFenceRadius() {
        return geoFenceRadius;
    }

    public void setGeoFenceRadius(String geoFenceRadius) {
        this.geoFenceRadius = geoFenceRadius;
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

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getTimeZone() {
        return timeZone;
    }

    public void setTimeZone(String timeZone) {
        this.timeZone = timeZone;
    }

    public String getTownSuburb() {
        return townSuburb;
    }

    public void setTownSuburb(String townSuburb) {
        this.townSuburb = townSuburb;
    }
}
