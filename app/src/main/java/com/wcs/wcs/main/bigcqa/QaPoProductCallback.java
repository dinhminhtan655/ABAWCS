package com.wcs.wcs.main.bigcqa;

import com.wcs.wcs.main.vo.QaPoProduct;

public interface QaPoProductCallback {
    void onClick(QaPoProduct product);
    void onLongClick (QaPoProduct poProduct);
}
