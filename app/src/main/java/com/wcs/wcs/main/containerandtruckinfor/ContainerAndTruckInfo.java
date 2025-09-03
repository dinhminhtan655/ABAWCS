package com.wcs.wcs.main.containerandtruckinfor;

import com.google.gson.annotations.SerializedName;

import java.util.UUID;

/**
 * Created by tranxuanloc on 6/17/2016.
 */
public class ContainerAndTruckInfo {
    public UUID ContInOutID;
    public UUID CustomerID;
    @SerializedName("CustomerNumber")
    public String CustomerNumber;
    @SerializedName("CustomerName")
    public String CustomerName;
    @SerializedName("ContainerNum")
    public String ContainerNum;
    @SerializedName("ContainerType")
    public String ContainerType;
    @SerializedName("Reason")
    public String Reason;
    @SerializedName("TimeIn")
    public String TimeIn;
    @SerializedName("ExpectedProcessTime")
    public String ExpectedProcessTime;
    @SerializedName("DefaultProcessTime")
    public String DefaultProcessTime;
    @SerializedName("DriverMobilePhone")
    public long DriverMobilePhone;
    @SerializedName("CustomerRequirement")
    public String CustomerRequirement;
    @SerializedName("TaskProgress")
    public int TaskProgress;
}
