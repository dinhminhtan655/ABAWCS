package com.wcs.wcs.main.detailphieu;

public interface IOrderDetailListener {
    void onPalletNumberClick(Item item, int position);
    void onQuantityNumberClick(Item item, int position);

    void onLabelClick(Item item, int position);
}
