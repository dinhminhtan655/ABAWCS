package com.wcs.wcs.main.detailphieu;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import java.util.List;

public class OrderDetailAdapter extends ArrayAdapter<Item> {
    private IOrderDetailListener listener;
//    private String customerNumber;

    public OrderDetailAdapter(Context context, List<Item> objects, IOrderDetailListener listener, String customerNumber) {
        super(context, 0, objects);
        this.listener = listener;
//        this.customerNumber = customerNumber;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        Item info = getItem(position);
//        return info.getItem(getContext(), inflater, convertView, listener, customerNumber);
        return info.getItem(getContext(), inflater, convertView, listener);
    }

}
