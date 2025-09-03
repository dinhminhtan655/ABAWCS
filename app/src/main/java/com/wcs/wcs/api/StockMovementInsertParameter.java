package com.wcs.wcs.api;

import java.util.UUID;

/**
 * Created by tranxuanloc on 4/6/2016.
 */
public class StockMovementInsertParameter {
    private UUID SourceLocationID;
    private UUID DestinationLocationID;
    private String DestinationLocationNumber;
    private String Reason;
    private String UserName;
    private String stringPalletID;

    public StockMovementInsertParameter(UUID destinationLocationID,
                                        String destinationLocationNumber,
                                        String reason,
                                        UUID sourceLocationID,
                                        String userName,
                                        String stringPalletID) {
        DestinationLocationID = destinationLocationID;
        DestinationLocationNumber = destinationLocationNumber;
        Reason = reason;
        SourceLocationID = sourceLocationID;
        UserName = userName;
        this.stringPalletID = stringPalletID;
    }
}
