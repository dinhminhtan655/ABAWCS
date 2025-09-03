package com.wcs.wcs.main.detailphieu;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

public class RoomList {
    @SerializedName("RoomID")
    public String roomID;
    @SerializedName("RoomNumber")
    public String roomNumber;
    @SerializedName("RoomDescription")
    public String roomDescription;

    @NonNull
    @Override
    public String toString() {
        return roomNumber;
    }
}
