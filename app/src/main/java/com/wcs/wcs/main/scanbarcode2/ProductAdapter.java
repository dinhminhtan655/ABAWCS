package com.wcs.wcs.main.scanbarcode2;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.core.content.ContextCompat;
import androidx.databinding.DataBindingUtil;

import com.wcs.wcs.R;
import com.wcs.wcs.databinding.ItemProductBinding;
import com.wcs.wcs.recyclerviewadapter.DataBoundListAdapter;

public class ProductAdapter extends DataBoundListAdapter<Product, ItemProductBinding> {

    private int altColor;
    private int iPosition;
    private boolean isCheck;

    @Override
    protected ItemProductBinding createBinding(ViewGroup parent, int viewType) {
        Context context = parent.getContext();
        altColor = ContextCompat.getColor(context, R.color.colorAlternativeRow);

        return DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.item_product, parent, false);
    }

    @Override
    protected void bind(ItemProductBinding binding, Product item, int position) {
        binding.setItem(item);
        View root = binding.getRoot();

        binding.getRoot().setBackgroundColor(position % 2 == 0 ? altColor : Color.WHITE);
        binding.getRoot().setBackgroundColor(Color.argb(255, 255, 238, 88));

        if (item.getResult().equalsIgnoreCase("OK"))
            binding.getRoot().setBackgroundColor(Color.GRAY);
        else if (item.getResult().equalsIgnoreCase("NO"))
            binding.getRoot().setBackgroundColor(Color.RED);

    }

    @Override
    protected boolean areItemsTheSame(Product oldItem, Product newItem) {
        return false;
    }

    @Override
    protected boolean areContentsTheSame(Product oldItem, Product newItem) {
        return false;
    }

//    @Override
//    public boolean checkData(boolean isHas, int iPosition) {
//        isCheck = isHas;
//        this.iPosition = iPosition;
//        return isCheck;
//    }
}
