package com.wcs.wcs.main.chuyenhang;

import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import com.google.android.material.snackbar.Snackbar;
import androidx.appcompat.widget.AppCompatAutoCompleteTextView;
import androidx.appcompat.widget.AppCompatSpinner;
import androidx.appcompat.widget.Toolbar;
import android.view.KeyEvent;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import com.wcs.wcs.R;
import com.wcs.wcs.api.ListLocationParameter;
import com.wcs.wcs.api.MyRetrofit;
import com.wcs.wcs.api.NoInternet;
import com.wcs.wcs.api.RetrofitError;
import com.wcs.wcs.api.StockMovementInsertParameter;
import com.wcs.wcs.api.StockMovementParameter;
import com.wcs.wcs.api.StockMovementReversedParameter;
import com.wcs.wcs.main.EmdkActivity;
import com.wcs.wcs.main.chuyenhang.lichsu.LichSuChuyenHangActivity;
import com.wcs.wcs.preferences.LoginPref;
import com.wcs.wcs.utilities.Const;
import com.wcs.wcs.utilities.Utilities;
import com.wcs.wcs.utilities.WifiHelper;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import retrofit.Callback;
import retrofit.Response;
import retrofit.Retrofit;

public class ChuyenHangActivity extends EmdkActivity implements TextView.OnEditorActionListener, View.OnFocusChangeListener {
    @BindView(R.id.listViewFrom)
    ListView listViewFrom;
    @BindView(R.id.listViewTo)
    ListView listViewTo;
    @BindView(R.id.acs_chuyen_hang_reason)
    AppCompatSpinner acsReason;
    @BindView(R.id.acactv_chuyen_hang_from)
    AppCompatAutoCompleteTextView acactvFrom;
    @BindView(R.id.acactv_chuyen_hang_to)
    AppCompatAutoCompleteTextView acactvTo;
    @BindView(R.id.acactv_chuyen_hang_pallet_id)
    AppCompatAutoCompleteTextView acactvPalletId;
    @BindView(R.id.tv_chuyen_hang_original_from)
    TextView tvOriginalFrom;
    @BindView(R.id.tv_chuyen_hang_original_to)
    TextView tvOriginalTo;

    private final String TAG = ChuyenHangActivity.class.getSimpleName();
    private String userName, location, reason = "", stringPalletID;
    private LocationAdapter adapterFrom, adapterTo;
    private ListLocationInfo locationInfoFrom, locationInfoTo;
    private int object, adapterFromSize, adapterToSize, funcion;
    private int storeId;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chuyen_hang);
        ButterKnife.bind(this);
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        Utilities.showBackIcon(getSupportActionBar());
        initUI();
    }

    private void initUI() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, getResources().getStringArray(R.array.reason));
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        acsReason.setAdapter(adapter);
        acactvFrom.setOnEditorActionListener(this);
        acactvTo.setOnEditorActionListener(this);
        acactvFrom.setOnFocusChangeListener(this);
        acactvTo.setOnFocusChangeListener(this);

        userName = LoginPref.getUsername(this);
        storeId = LoginPref.getStoreId(this);

        adapterFrom = new LocationAdapter(this, new ArrayList<LocationInfo>());
        listViewFrom.setAdapter(adapterFrom);
        adapterTo = new LocationAdapter(this, new ArrayList<LocationInfo>());
        listViewTo.setAdapter(adapterTo);
    }

    public void getLocation() {
        MyRetrofit.initRequest(this).getLocation(new ListLocationParameter(location, storeId)).enqueue(new Callback<List<ListLocationInfo>>() {
            @Override
            public void onResponse(Response<List<ListLocationInfo>> response, Retrofit retrofit) {
                List<ListLocationInfo> body = response.body();
                if (response.isSuccess() && body != null) {
                    if (body.size() > 0) {
                        if (object == 1) {
                            locationInfoFrom = body.get(0);
                            tvOriginalFrom.setText(locationInfoFrom.getLocationNumber());
                        } else if (object == 2) {
                            locationInfoTo = body.get(0);
                            tvOriginalTo.setText(locationInfoTo.getLocationNumber());
                            if (funcion == 1) {
                                int amountFrom = 0;
                                StringBuilder builderFrom = new StringBuilder("(");
                                for (int i = 0; i < adapterFromSize; i++) {
                                    LocationInfo info = adapterFrom.getItem(i);
                                    if (info.isChecked()) {
                                        builderFrom.append(info.PalletID);
                                        builderFrom.append(",");
                                        amountFrom++;
                                    }
                                }
                                builderFrom.deleteCharAt(builderFrom.length() - 1);
                                builderFrom.append(")");
                                stringPalletID = builderFrom.toString();
                                reason = "Reversed";
                                if (amountFrom == 0) {
                                    Snackbar.make(listViewFrom, "Không có Pallet nào được chọn", Snackbar.LENGTH_SHORT).show();
                                } else {
                                    executeStockMovementReversed(listViewFrom);

                                }
                            }
                        }

                    } else {
                        if (object == 1) {
                            tvOriginalFrom.setText("");

                        } else if (object == 2) {
                            tvOriginalTo.setText("");
                        }
                    }
                }
            }

            @Override
            public void onFailure(Throwable t) {
            }
        });
    }


    private void getStockMovement(final View view) {
        Utilities.hideKeyboard(this);
        final ProgressDialog dialog = Utilities.getProgressDialog(this, getString(R.string.loading_data));
        dialog.show();
        if (!WifiHelper.isConnected(this)) {
            RetrofitError.errorNoAction(this, new NoInternet(), TAG, view);
            dismissDialog(dialog);
        }
        StockMovementParameter parameter = new StockMovementParameter(location, userName, storeId);
        MyRetrofit.initRequest(this).getStockMovement(parameter).enqueue(new Callback<List<LocationInfo>>() {
            @Override
            public void onResponse(Response<List<LocationInfo>> response, Retrofit retrofit) {
                if (response.isSuccess() && response.body() != null) {
                    if (object == 1) {
                        adapterFrom.clear();
                        adapterFrom.addAll(response.body());
                        adapterFromSize = response.body().size();
                        if (funcion == 2) {
                            object = 2;
                            location = acactvTo.getText().toString();
                            getStockMovement(listViewFrom);
                        }
                        acactvTo.requestFocus();
                    } else if (object == 2) {
                        adapterTo.clear();
                        adapterTo.addAll(response.body());
                        adapterToSize = response.body().size();
                        acactvFrom.requestFocus();
                    }
                }
                dismissDialog(dialog);
            }

            @Override
            public void onFailure(Throwable t) {
                RetrofitError.errorNoAction(ChuyenHangActivity.this, t, TAG, view);
                dismissDialog(dialog);

            }
        });
    }

    private void executeStockMovementInsert(final View view) {
        Utilities.hideKeyboard(this);
        final ProgressDialog dialog = Utilities.getProgressDialog(this, "Đang chuyển...");
        dialog.show();
        if (!WifiHelper.isConnected(this)) {
            RetrofitError.errorNoAction(this, new NoInternet(), TAG, view);
            dismissDialog(dialog);
        }
        StockMovementInsertParameter parameter = new StockMovementInsertParameter(
                locationInfoTo.LocationID,
                locationInfoTo.getLocationNumber(),
                reason,
                locationInfoFrom.LocationID,
                userName,
                stringPalletID
        );
        MyRetrofit.initRequest(this).executeStockMovementInsert(parameter).enqueue(new Callback<String>() {
            @Override
            public void onResponse(Response<String> response, Retrofit retrofit) {
                if (response.isSuccess() && response.body() != null) {
                    funcion = 2;
                    object = 1;
                    location = acactvFrom.getText().toString();
                    getStockMovement(listViewFrom);
                }
                dismissDialog(dialog);
            }

            @Override
            public void onFailure(Throwable t) {
                RetrofitError.errorNoAction(ChuyenHangActivity.this, t, TAG, view);
                dismissDialog(dialog);

            }
        });
    }

    private void executeStockMovementReversed(final View view) {
        Utilities.hideKeyboard(this);
        final ProgressDialog dialog = Utilities.getProgressDialog(this, "Đang đảo...");
        dialog.show();
        if (!WifiHelper.isConnected(this)) {
            RetrofitError.errorNoAction(this, new NoInternet(), TAG, view);
            dismissDialog(dialog);
        }
        StockMovementReversedParameter parameter = new StockMovementReversedParameter(
                locationInfoTo.LocationID,
                locationInfoTo.getLocationNumber(),
                0,
                reason,
                locationInfoFrom.LocationID,
                locationInfoFrom.getLocationNumber(),
                userName
        );
        MyRetrofit.initRequest(this).executeStockMovementReversed(parameter).enqueue(new Callback<String>() {
            @Override
            public void onResponse(Response<String> response, Retrofit retrofit) {
                if (response.isSuccess() && response.body() != null) {
                    funcion = 2;
                    object = 1;
                    location = acactvFrom.getText().toString();
                    getStockMovement(listViewFrom);

                }
                dismissDialog(dialog);
            }

            @Override
            public void onFailure(Throwable t) {
                RetrofitError.errorNoAction(ChuyenHangActivity.this, t, TAG, view);
                dismissDialog(dialog);

            }
        });
    }

    @OnClick(R.id.bt_chuyen_hang_history)
    public void history(View view) {
        funcion = 0;
        startActivity(new Intent(this, LichSuChuyenHangActivity.class));
    }

    @OnClick(R.id.bt_chuyen_hang_move)
    public void move(View view) {
        funcion = 0;
        if (tvOriginalFrom.getText().toString().equals("")) {
            Snackbar.make(view, "Bạn chưa chọn vị trí ban đầu", Snackbar.LENGTH_SHORT).show();
            acactvFrom.requestFocus();
            return;
        }
        if (tvOriginalTo.getText().toString().equals("")) {
            Snackbar.make(view, "Bạn chưa chọn vị trí đích", Snackbar.LENGTH_SHORT).show();
            acactvTo.requestFocus();
            return;
        }

        int amountFrom = 0;
        StringBuilder builderFrom = new StringBuilder("(");
        for (int i = 0; i < adapterFromSize; i++) {
            LocationInfo info = adapterFrom.getItem(i);
            if (info.isChecked()) {
                builderFrom.append(info.PalletNumber);
                builderFrom.append(",");
                amountFrom++;
            }
        }
        builderFrom.deleteCharAt(builderFrom.length() - 1);
        builderFrom.append(")");
        stringPalletID = builderFrom.toString();
        reason = ((TextView) acsReason.getSelectedView()).getText().toString();

        if (amountFrom == 0) {
            Snackbar.make(view, "Không có Pallet nào được chọn", Snackbar.LENGTH_SHORT).show();
        } else {
            Utilities.basicDialog(this, "Bạn có muốn chuyển không?", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    executeStockMovementInsert(listViewFrom);
                }
            });
        }
    }

    @OnClick(R.id.bt_chuyen_hang_reverse)
    public void reverse(View view) {
        funcion = 0;
        if (tvOriginalFrom.getText().toString().equals("")) {
            Snackbar.make(view, "Bạn chưa chọn vị trí ban đầu", Snackbar.LENGTH_SHORT).show();
            acactvFrom.requestFocus();
            return;
        }
        if (tvOriginalTo.getText().toString().equals("")) {
            Snackbar.make(view, "Bạn chưa chọn vị trí đích", Snackbar.LENGTH_SHORT).show();
            acactvTo.requestFocus();
            return;
        }
        Utilities.basicDialog(this, "Bạn có muốn đảo không?", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                executeStockMovementReversed(listViewFrom);
            }
        });
    }

    @OnClick(R.id.bt_chuyen_hang_one_to_two)
    public void oneToTwo(View view) {
        funcion = 1;
        if (tvOriginalFrom.getText().toString().equals("")) {
            Snackbar.make(view, "Bạn chưa chọn vị trí ban đầu", Snackbar.LENGTH_SHORT).show();
            acactvFrom.requestFocus();
            return;
        }
        String location = acactvFrom.getText().toString();
        if (location.length() == 6) {
            if (location.substring(5).equals("1")) {
                acactvTo.requestFocus();
                acactvTo.setText(String.format("%s2", location.substring(0, 5)));
                getStockMovement();
            } else if (location.substring(5).equals("2")) {
                acactvTo.requestFocus();
                acactvTo.setText(String.format("%s1", location.substring(0, 5)));
                getStockMovement();
            } else {
                Snackbar.make(view, "Chỉ đảo vị trí 1 <-> 2", Snackbar.LENGTH_LONG).show();
            }
        }


    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == android.R.id.home)
            onBackPressed();
        return true;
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
    public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
        if (actionId == EditorInfo.IME_ACTION_DONE) {
            funcion = 0;
            getStockMovement();
            return true;
        }
        return false;
    }

    private void getStockMovement() {
        if (object == 1) {
            location = acactvFrom.getText().toString();
        } else if (object == 2) {
            location = acactvTo.getText().toString();
        }
        getLocation();
        getStockMovement(listViewFrom);
    }

    @Override
    public void onFocusChange(View v, boolean hasFocus) {
        if (hasFocus) {
            if (v == acactvFrom)
                object = 1;
            else if (v == acactvTo)
                object = 2;
        }
    }

    @Override
    public void onData(String data) {
    }
}
