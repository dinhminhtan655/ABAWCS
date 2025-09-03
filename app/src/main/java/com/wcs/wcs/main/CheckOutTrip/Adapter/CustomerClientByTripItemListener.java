package com.wcs.wcs.main.CheckOutTrip.Adapter;

import com.wcs.wcs.api.checkouttrip.response.TripCarton;

public interface CustomerClientByTripItemListener {
    void onClick(TripCarton item, int position);
}
