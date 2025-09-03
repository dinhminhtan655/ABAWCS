package com.wcs.wcs.main.scanbarcode2;

import com.google.gson.annotations.SerializedName;

public class Product {

    @SerializedName("ProductNumber")
    public String productNumber;
    @SerializedName("ProductName")
    public String productName;
    @SerializedName("BarcodeString")
    public String barcodeString;
    @SerializedName("CartonWeight")
    public double cartonWeight;
    @SerializedName("Result")
    public String result;

    public String getProductNumber() {
        return productNumber;
    }

    public void setProductNumber(String productNumber) {
        this.productNumber = productNumber;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getBarcodeString() {
        return barcodeString;
    }

    public void setBarcodeString(String barcodeString) {
        this.barcodeString = barcodeString;
    }

    public double getCartonWeight() {
        return cartonWeight;
    }

    public void setCartonWeight(double cartonWeight) {
        this.cartonWeight = cartonWeight;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }
}
