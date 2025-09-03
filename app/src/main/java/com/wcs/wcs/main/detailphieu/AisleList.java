package com.wcs.wcs.main.detailphieu;

import com.google.gson.annotations.SerializedName;

public class AisleList {
    @SerializedName("AisleList")
    public String aisleList;
    @SerializedName("BaysList")
    public String baysList;
    @SerializedName("HighList")
    public String highList;
    @SerializedName("DeepList")
    public String deepList;
    @SerializedName("NumberOfBays")
    public int NumberOfBays;
    @SerializedName("NumberOfDeeps")
    public int NumberOfDeeps;
    @SerializedName("NumberOfHighs")
    public int NumberOfHighs;
}
