package com.wcs.wcs.main.kiemvitri;

import android.app.ProgressDialog;
import androidx.databinding.DataBindingUtil;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import com.wcs.wcs.R;
import com.wcs.wcs.api.LocationCheckingParameter;
import com.wcs.wcs.api.MyRetrofit;
import com.wcs.wcs.api.NoInternet;
import com.wcs.wcs.api.RetrofitError;
import com.wcs.wcs.databinding.ActivityKiemViTriBinding;
import com.wcs.wcs.main.EmdkActivity;
import com.wcs.wcs.utilities.Const;
import com.wcs.wcs.utilities.Utilities;
import com.wcs.wcs.utilities.WifiHelper;

import java.util.ArrayList;
import java.util.List;

import retrofit.Callback;
import retrofit.Response;
import retrofit.Retrofit;

public class KiemViTriNoEMDKActivity extends EmdkActivity {
    private final String TAG = KiemViTriNoEMDKActivity.class.getSimpleName();

    private KiemViTriAdapter adapter;
    private ActivityKiemViTriBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Utilities.showBackIcon(getSupportActionBar());
        binding = DataBindingUtil.setContentView(this, R.layout.activity_kiem_vi_tri);
        setUpScan();

        adapter = new KiemViTriAdapter(KiemViTriNoEMDKActivity.this, new ArrayList<LocationCheckingInfo>());
        binding.lvKiemViTri.setAdapter(adapter);

        if (getIntent().hasExtra("ARGS")) {
            Bundle args = getIntent().getBundleExtra("ARGS");
            onData(args.getString("BARCODE"));
        }
    }


    @Override
    protected void onResume() {
        Const.isActivating = true;
        super.onResume();
    }


    @Override
    protected void onStop() {
        Const.isActivating = false;
        super.onStop();
    }

    @Override
    public void onData(String data) {
        super.onData(data);
        getLocationChecking(binding.lvKiemViTri, data);
        Log.e("hahe", data);
    }

    public void getLocationChecking(final View view, String locationCheck) {
        final ProgressDialog dialog = Utilities.getProgressDialog(this, getString(R.string.loading_data));
        dialog.show();
        if (!WifiHelper.isConnected(this)) {
            dismissDialog(dialog);
            RetrofitError.errorNoAction(this, new NoInternet(), TAG, view);
            return;
        }
        MyRetrofit.initRequest(this).getLocationChecking(new LocationCheckingParameter(locationCheck)).enqueue(new Callback<List<LocationCheckingInfo>>() {

            @Override
            public void onResponse(Response<List<LocationCheckingInfo>> response, Retrofit retrofit) {
                if (response.isSuccess() && response.body() != null && response.body().size() > 0) {
                    adapter.clear();
                    adapter.addAll(response.body());
                    int totalCarton = 0;
                    for (LocationCheckingInfo info : response.body())
                        totalCarton += info.getCurrentQuantity();

                    binding.setTotalCarton(totalCarton);
                }
                dismissDialog(dialog);
            }

            @Override
            public void onFailure(Throwable t) {
                dismissDialog(dialog);
                RetrofitError.errorNoAction(KiemViTriNoEMDKActivity.this, t, TAG, view);
            }
        });
    }
}