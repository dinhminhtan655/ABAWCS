package com.wcs.wcs.main;

import com.google.gson.annotations.SerializedName;
import com.wcs.wcs.utilities.Utilities;

/**
 * Created by xuanloc on 1/5/2017.
 */
public class TimeServer {
    @SerializedName("GetDateTime")
    private String time;

    public long getTime() {
        return Utilities.getMillisecondFromDate(time);
    }
}
