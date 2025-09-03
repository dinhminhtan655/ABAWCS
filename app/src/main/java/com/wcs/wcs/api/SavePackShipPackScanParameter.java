package com.wcs.wcs.api;

import java.util.UUID;

public class SavePackShipPackScanParameter extends BaseParam {

    private String ScanResult, Packages;
    private UUID CustomerID;
    private int Quantity;



    public SavePackShipPackScanParameter(String username, String deviceNumber, String ScanResult, UUID CustomerID, int Quantity, String Packages) {
        super(username, deviceNumber);
        this.ScanResult = ScanResult;
        this.CustomerID = CustomerID;
        this.Quantity = Quantity;
        this.Packages = Packages;
    }

    public SavePackShipPackScanParameter(String username, String deviceNumber, String ScanResult, UUID CustomerID) {
        super(username, deviceNumber);
        this.ScanResult = ScanResult;
        this.CustomerID = CustomerID;
    }

}
