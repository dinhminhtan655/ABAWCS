package com.wcs.wcs.main.packingscan.save_package2;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.databinding.DataBindingUtil;

import com.wcs.wcs.R;
import com.wcs.wcs.databinding.ItemSavePackageHnBinding;
import com.wcs.wcs.databinding.ItemScanFixWeightBinding;
import com.wcs.wcs.main.packingscan.save_package.SavePackageHN;
import com.wcs.wcs.recyclerviewadapter.DataBoundListAdapter;
import com.wcs.wcs.recyclerviewadapter.RecyclerViewItemListener;

public class ScanFixWeightAdapter extends DataBoundListAdapter<ScanFixWeight, ItemScanFixWeightBinding> {

    private RecyclerViewItemListener<ScanFixWeight> itemListener;

    @Override
    protected ItemScanFixWeightBinding createBinding(ViewGroup parent, int viewType) {
        Context context = parent.getContext();
        return DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.item_scan_fix_weight, parent, false);
    }

    @Override
    protected void bind(ItemScanFixWeightBinding binding, ScanFixWeight item, int position) {
        binding.setItem(item);

        View root = binding.getRoot();

        root.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                itemListener.onClick(item, position);
            }
        });

        root.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View view) {
                itemListener.onLongClick(item, position);
                return true;
            }
        });
    }

    @Override
    protected boolean areItemsTheSame(ScanFixWeight oldItem, ScanFixWeight newItem) {
        return false;
    }

    @Override
    protected boolean areContentsTheSame(ScanFixWeight oldItem, ScanFixWeight newItem) {
        return false;
    }
}
