package com.wcs.wcs.api;


import java.util.UUID;

public class InOutToDayInfo {
    private UUID CustomerID;
    private String varDate;

    private String OrderType;
    private int storeID;

    public InOutToDayInfo(UUID customerID, String varDate, String OrderType, int storeID) {
        CustomerID = customerID;
        this.varDate = varDate;
        this.OrderType = OrderType;
        this.storeID = storeID;
    }
}
