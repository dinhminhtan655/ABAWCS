package com.wcs.wcs.api;

import java.util.UUID;

public class PickAndPutAwayLocationScanParam {

    private String ScanResult;
    private UUID PalletID;
    private UUID OrderID;
    private String OrderNumber;
    private String UserName;
    private String DeviceNumber;
    private int StoreID;

    public PickAndPutAwayLocationScanParam(String scanResult, UUID palletID, UUID orderID, String orderNumber, String userName, String deviceNumber, int storeID) {
        ScanResult = scanResult;
        PalletID = palletID;
        OrderID = orderID;
        OrderNumber = orderNumber;
        UserName = userName;
        DeviceNumber = deviceNumber;
        StoreID = storeID;
    }
}

