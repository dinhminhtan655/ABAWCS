package com.wcs.wcs.main.vo;

import com.wcs.wcs.utilities.Utilities;

import java.util.UUID;

public class PalletPickPut {

    public UUID OrderID;
    public String OrderNumber;
    public String  OrderDate;
    public String CustomerNumber;
    public String SpecialRequirement;
    public String ProductNumber;
    public String ProductName;
    public String LocationNumber;
    public UUID PalletID;
    public int PalletNumber;
    public int Cartons;
    public String  ProductionDate;
    public String  UseByDate;
    public String CustomerRef;
    public String ScannedBy;
    public byte Status;
    public String returnResult;
    public String UserID;
    public String PltScannedQty;
    public String returnStatus;

    public String getOrderDate() {
        return Utilities.formatDate_ddMMyy(OrderDate);
    }

    public String getProductionDate() {
        return Utilities.formatDate_ddMMyy(ProductionDate);
    }

    public String getUseByDate() {
        return Utilities.formatDate_ddMMyy(UseByDate);
    }
}
