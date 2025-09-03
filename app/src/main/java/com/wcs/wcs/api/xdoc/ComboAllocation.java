package com.wcs.wcs.api.xdoc;

import com.google.gson.annotations.SerializedName;

import java.util.UUID;

public class ComboAllocation {

    @SerializedName("LocationID")
    private UUID LocationID;
    @SerializedName("LocationNumberShort")
    private String LocationNumberShort;
    @SerializedName("LocationNumber")
    private String LocationNumber;
    @SerializedName("Qty")
    private int Qty;
    @SerializedName("Remark")
    private String Remark;

    public ComboAllocation() {
    }

    public ComboAllocation(UUID locationID, String locationNumberShort, String locationNumber, int qty, String remark) {
        LocationID = locationID;
        LocationNumberShort = locationNumberShort;
        LocationNumber = locationNumber;
        Qty = qty;
        Remark = remark;
    }

    public UUID getLocationID() {
        return LocationID;
    }

    public void setLocationID(UUID locationID) {
        LocationID = locationID;
    }

    public String getLocationNumberShort() {
        return LocationNumberShort;
    }

    public void setLocationNumberShort(String locationNumberShort) {
        LocationNumberShort = locationNumberShort;
    }

    public String getLocationNumber() {
        return LocationNumber;
    }

    public void setLocationNumber(String locationNumber) {
        LocationNumber = locationNumber;
    }

    public int getQty() {
        return Qty;
    }

    public void setQty(int qty) {
        Qty = qty;
    }

    public String getRemark() {
        return Remark;
    }

    public void setRemark(String remark) {
        Remark = remark;
    }

    @Override
    public String toString() {
        return
                LocationNumberShort+" - "+LocationNumber
               ;
    }
}
