package com.wcs.wcs.api;

public class PickPackShipCartonDeleteParameter extends BaseParam{
    private int DispatchingProductCartonID;

    public PickPackShipCartonDeleteParameter(String username, String deviceNumber, int dispatchingProductCartonID) {
        super(username, deviceNumber);
        DispatchingProductCartonID = dispatchingProductCartonID;
    }
}
