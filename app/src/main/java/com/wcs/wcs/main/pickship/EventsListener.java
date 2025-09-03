package com.wcs.wcs.main.pickship;

import com.wcs.wcs.main.tripdelivery.TripDelivery;

/**
 * Created by aang on 02/06/2018.
 */

public interface EventsListener<T> {
    void onClick(T item, int position);
}
