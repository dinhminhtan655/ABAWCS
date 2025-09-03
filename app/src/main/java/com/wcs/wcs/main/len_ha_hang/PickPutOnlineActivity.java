package com.wcs.wcs.main.len_ha_hang;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import androidx.recyclerview.widget.RecyclerView;
import android.text.Editable;
import android.text.SpannableString;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.JsonObject;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import com.squareup.okhttp.MediaType;
import com.squareup.okhttp.RequestBody;
import com.toptoche.searchablespinnerlibrary.SearchableSpinner;
import com.wcs.wcs.R;
import com.wcs.wcs.api.MyRetrofit;
import com.wcs.wcs.api.NoInternet;
import com.wcs.wcs.api.PickAndPutAwayLocationScanParam;
import com.wcs.wcs.api.RetrofitError;
import com.wcs.wcs.main.EmdkActivity;
import com.wcs.wcs.main.detailphieu.chuphinh.ScanCameraPortrait;
import com.wcs.wcs.main.len_ha_hang.model.Aisle;
import com.wcs.wcs.main.len_ha_hang.model.Ticket;
import com.wcs.wcs.main.vo.PalletPickPut;
import com.wcs.wcs.main.vo.PickPut;
import com.wcs.wcs.preferences.LoginPref;
import com.wcs.wcs.preferences.RadiLenHaHangPref;
import com.wcs.wcs.preferences.SpinCusPrefVin;
import com.wcs.wcs.utilities.Utilities;
import com.wcs.wcs.utilities.WifiHelper;

import java.util.ArrayList;
import java.util.List;

import butterknife.ButterKnife;
import butterknife.OnClick;
import retrofit.Callback;
import retrofit.Response;
import retrofit.Retrofit;

public class PickPutOnlineActivity extends EmdkActivity {

    public static final String TAG = "PickPutActivity";
    private String username, strOrderNumber, strRoomNumber, key;
    private PickPutAdapter adapter;
    private TextView tvPrevBarcode;
    private EditText etTargetScan;
    private int storeId, flag, strAisle;
    private TextView countRecords;
    private TextView sumCartons, tvRemain;
    private RadioButton radiPriority, radiRemain, radiFinished, radiAisle, radiTicket;
    private SearchableSpinner spinAisle;
    private SearchableSpinner spinTicket;
    private Aisle aisleSelected;
    private Ticket ticketSelected;
    View view;
    private ProgressDialog progressDialog;

    ArrayAdapter<Aisle> adapterAisle;
    ArrayAdapter<Ticket> adapterTicket;
    List<Aisle> aisles = new ArrayList<>();
    List<Ticket> tickets = new ArrayList<>();
    RecyclerView lv;

    Button btnClose;
    TextView tvResult, tvPltScannedQty,tvPalletNumber,tvLocationNumber,tvProductName,tvPackageQty,tvProductionDate,tvExpDate,tvMsg;
    EditText et_target_scan_detail;
    TextView tv_prev_barcode_detail;
    ImageView ivCameraScan_detail;
    PalletPickPut pallet;
    private int timeScanToCreateLocation;

    private StringBuilder locationBuilder = new StringBuilder();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pick_put_online);
        Utilities.showBackIcon(getSupportActionBar());
        ButterKnife.bind(this);

        username = LoginPref.getUsername(this);
        storeId = LoginPref.getStoreId(this);

        Bundle b = getIntent().getExtras();
        if (b != null) {
            key = b.getString("lenha");
        }

        adapter = new PickPutAdapter(PickPutOnlineActivity.this);
        lv = (RecyclerView) findViewById(R.id.lv_pick_put);

        countRecords = (TextView) findViewById(R.id.tv_pick_put_count);
        sumCartons = (TextView) findViewById(R.id.tv_pick_put_sum);
        tvRemain = (TextView) findViewById(R.id.tvRemain);
        etTargetScan = (EditText) findViewById(R.id.et_target_scan);
        radiPriority = findViewById(R.id.radiPriority);
        radiRemain = findViewById(R.id.radiRemain);
        radiFinished = findViewById(R.id.radiFinished);
        radiAisle = findViewById(R.id.radiAisle);
        radiTicket = findViewById(R.id.radiTicket);
        spinAisle = findViewById(R.id.spinAisle);
        spinTicket = findViewById(R.id.spinTicket);
        etTargetScan.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                String contents = s.toString();
                if (contents.contains("\n")) {
                    onData(contents.replaceAll("\n", ""));
                }
            }
        });

        tvPrevBarcode = (TextView) findViewById(R.id.tv_prev_barcode);

        RadioGroup rg = (RadioGroup) findViewById(R.id.rg_pick_put);

        getAisle();
        getTicket();

        radiCheckedOrder();

        if (radiPriority.isChecked()) {
            spinAisle.setEnabled(false);
            spinTicket.setEnabled(false);
            loadPickAndPutAwayView(username, 1, null, -1);
        }

        rg.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                switch (checkedId) {
                    case R.id.radiPriority:
                        spinAisle.setEnabled(false);
                        spinTicket.setEnabled(false);
                        RadiLenHaHangPref.saveOrderRadi(PickPutOnlineActivity.this, 1);
                        loadPickAndPutAwayView(username, 1, null, -1);
                        break;
                    case R.id.radiRemain:
                        spinAisle.setEnabled(false);
                        spinTicket.setEnabled(false);
                        RadiLenHaHangPref.saveOrderRadi(PickPutOnlineActivity.this, 2);
                        loadPickAndPutAwayView(username, 2, null, -1);
                        break;
                    case R.id.radiFinished:
                        spinAisle.setEnabled(false);
                        spinTicket.setEnabled(false);
                        RadiLenHaHangPref.saveOrderRadi(PickPutOnlineActivity.this, 3);
                        loadPickAndPutAwayView(username, 3, null, -1);
                        break;
                    case R.id.radiAisle:
                        spinAisle.setEnabled(true);
                        spinTicket.setEnabled(false);
                        RadiLenHaHangPref.saveOrderRadi(PickPutOnlineActivity.this, 4);
                        loadPickAndPutAwayView(username, 4, null, strAisle);
                        break;
                    case R.id.radiTicket:
                        spinAisle.setEnabled(false);
                        spinTicket.setEnabled(true);
                        RadiLenHaHangPref.saveOrderRadi(PickPutOnlineActivity.this, 5);
                        loadPickAndPutAwayView(username, 5, strOrderNumber, -1);
                        break;
                }
            }
        });
    }

    private void loadPickAndPutAwayView(String username, int flag, String strOrderNumber, int strAisle) {
//        MediaType mediaType = MediaType.parse("application/x-www-form-urlencoded");
//        RequestBody body = RequestBody.create(mediaType, String.format(Locale.getDefault(), "UserName=%s&StoreID=%d&Flag=%d", username, storeId,flag));
//        String strOrderNumber = null;
//        String strAisle = "-1";

        progressDialog = Utilities.getProgressDialog(PickPutOnlineActivity.this, "Đang tải...");
        progressDialog.show();

        if (!WifiHelper.isConnected(PickPutOnlineActivity.this)) {
            RetrofitError.errorNoAction(PickPutOnlineActivity.this, new NoInternet(), TAG, view);
            Utilities.dismissDialog(progressDialog);
            return;
        }

        JsonObject jsonObject1 = new JsonObject();
        jsonObject1.addProperty("UserName", username);
        jsonObject1.addProperty("StoreID", storeId);
        jsonObject1.addProperty("OrderNumber", strOrderNumber);
        jsonObject1.addProperty("Aisle", strAisle);
        jsonObject1.addProperty("Flag", flag);
        jsonObject1.addProperty("OrderType", key);
        MyRetrofit.initRequest(this).loadPickAndPutAwayView(jsonObject1).enqueue(new Callback<List<PickPut>>() {
            @Override
            public void onResponse(Response<List<PickPut>> response, Retrofit retrofit) {
                if (response.isSuccess() && response.body() != null) {
                    List<PickPut> pickPutList = response.body();
//                    if (pickPutList.size() > 0) {
                    int totalQty = 0, totalRemain = 0;
                    for (PickPut pickPut : pickPutList) {
                        totalQty += pickPut.cartons;
                        if (pickPut.scannedBy.equals("")) {
                            totalRemain++;
                        }
                    }

                    countRecords.setText(String.valueOf(pickPutList.size()));
                    sumCartons.setText(String.valueOf(totalQty));
                    tvRemain.setText(String.valueOf(totalRemain));
                    adapter.replace(pickPutList);
                    lv.setAdapter(adapter);
//                    }

                }
                Utilities.dismissDialog(progressDialog);
            }

            @Override
            public void onFailure(Throwable t) {
                Utilities.dismissDialog(progressDialog);
            }
        });
//        MyRetrofit.initRequest(this).loadPickAndPutAwayView(jsonObject).enqueue(new Callback<List<PickPut>>() {
//            @Override
//            public void onResponse(Response<List<PickPut>> response, Retrofit retrofit) {
//                if (response.isSuccess() && response != null) {
//                    List<PickPut> pickPutList = response.body();
//                    if (pickPutList.size() > 0) {
//                        int totalQty = 0;
//                        for (PickPut pickPut : pickPutList) {
//                            totalQty += pickPut.cartons;
//                        }
//                        countRecords.setText(String.valueOf(pickPutList.size()));
//                        sumCartons.setText(String.valueOf(totalQty));
//                        adapter.replace(pickPutList);
//                        lv.setAdapter(adapter);
//                    }
//                }
//            }
//
//            @Override
//            public void onFailure(Throwable t) {
//
//            }
//        });
    }

    private void getAisle() {
        //khoi tao doi tuong jsonObject
        JsonObject jsonObject = new JsonObject();
        //dua vao kieu tra ve
        jsonObject.addProperty("StoreID", storeId);
        jsonObject.addProperty("UserName", username);
        jsonObject.addProperty("OrderType", key);
        //goi API
        MyRetrofit.initRequest(this).loadPickAndPutAwayByAisleView(jsonObject).enqueue(new Callback<List<Aisle>>() {
            @Override
            public void onResponse(Response<List<Aisle>> response, Retrofit retrofit) {
                if (response.isSuccess() && response.body() != null) {
                    aisles = response.body();
                    adapterAisle = new ArrayAdapter<>(getBaseContext(), android.R.layout.simple_spinner_dropdown_item, aisles);
                    spinAisle.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                            aisleSelected = aisles.get(i);
                            strAisle = aisleSelected.Aisle;
                            strRoomNumber = aisleSelected.RoomNumber;
                            SpinCusPrefVin.SaveIntVin(PickPutOnlineActivity.this, i);
                            if (radiAisle.isChecked()) {
                                loadPickAndPutAwayView(username, 4, null, strAisle);
                            }

                        }

                        @Override
                        public void onNothingSelected(AdapterView<?> adapterView) {

                        }
                    });
                    spinAisle.setAdapter(adapterAisle);

                    if (SpinCusPrefVin.LoadInt(PickPutOnlineActivity.this) >= aisles.size()) {
                        spinAisle.setSelection(0);
                    } else {
                        spinAisle.setSelection(SpinCusPrefVin.LoadInt(PickPutOnlineActivity.this));
                    }
                }
            }

            @Override
            public void onFailure(Throwable t) {
                AlertDialog.Builder alert = new AlertDialog.Builder(PickPutOnlineActivity.this);
                alert.setTitle("Thông Báo");
                alert.setMessage("Không lấy được thông tin khách hàng!");
                alert.setPositiveButton("OK", null);
                alert.show();
            }
        });
    }


    private void getTicket() {
        //khoi tao doi tuong jsonObject
        JsonObject jsonObject = new JsonObject();
        //dua vao kieu tra ve
        jsonObject.addProperty("StoreID", storeId);
        jsonObject.addProperty("UserName", username);
        jsonObject.addProperty("OrderType", key);
        //goi API
        MyRetrofit.initRequest(this).loadPickAndPutAwayByOrderView(jsonObject).enqueue(new Callback<List<Ticket>>() {
            @Override
            public void onResponse(Response<List<Ticket>> response, Retrofit retrofit) {
                if (response.isSuccess() && response.body() != null) {
                    tickets = response.body();

                    adapterTicket = new ArrayAdapter<>(getBaseContext(), android.R.layout.simple_spinner_dropdown_item, tickets);
                    spinTicket.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                            ticketSelected = tickets.get(i);
                            strOrderNumber = ticketSelected.OrderNumber;
                            SpinCusPrefVin.SaveIntProduct(PickPutOnlineActivity.this, i);
                            if (radiTicket.isChecked()) {
                                loadPickAndPutAwayView(username, 5, strOrderNumber, 0);
                            }

                        }

                        @Override
                        public void onNothingSelected(AdapterView<?> adapterView) {

                        }
                    });
                    spinTicket.setAdapter(adapterTicket);

                    if (SpinCusPrefVin.LoadIntProduct(PickPutOnlineActivity.this) >= tickets.size()) {
                        spinTicket.setSelection(0);
                    } else {
                        spinTicket.setSelection(SpinCusPrefVin.LoadIntProduct(PickPutOnlineActivity.this));
                    }
                }
            }

            @Override
            public void onFailure(Throwable t) {
                AlertDialog.Builder alert = new AlertDialog.Builder(PickPutOnlineActivity.this);
                alert.setTitle("Thông Báo");
                alert.setMessage("Không lấy được thông tin khách hàng!");
                alert.setPositiveButton("OK", null);
                alert.show();
            }
        });
    }


    private void getRoomNumber() {

    }

    @Override
    public void onData(String data) {
        data = data.trim();
        etTargetScan.setText("");
        tvPrevBarcode.setText(data);
        navigateToDetail(data);
    }

    private void navigateToDetail(String data) {
//        Intent intent = new Intent(this, PickPutDetailActivity.class);
//        intent.putExtra(PickPutDetailActivity.PALLET_BARCODE, data);
//        startActivity(intent);
        loadPickAndPutAwayPalletScan(data);
        showDialog();
    }

    @OnClick(R.id.ivCameraScan)
    public void cameraScan() {
        IntentIntegrator integrator = new IntentIntegrator(this);
        integrator.setDesiredBarcodeFormats(IntentIntegrator.ONE_D_CODE_TYPES);
        integrator.setCameraId(0);
        integrator.setBeepEnabled(false);
        integrator.setBarcodeImageEnabled(true);
        integrator.setCaptureActivity(ScanCameraPortrait.class);
        integrator.initiateScan();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent intent) {
        if (requestCode == IntentIntegrator.REQUEST_CODE) {
            if (resultCode == RESULT_OK) {
                IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, intent);
                String data = result.getContents();
                onData(data);
            }
        }
    }


    @Override
    protected void onRestart() {
        super.onRestart();
        radiCheckedOrder2();
        Toast.makeText(this, "I'm back", Toast.LENGTH_SHORT).show();
    }

    private void radiCheckedOrder2() {
        if (RadiLenHaHangPref.loadOrderRadi(PickPutOnlineActivity.this) == 1) {
            radiPriority.setChecked(true);
            loadPickAndPutAwayView(username, 1, null, -1);
        } else if (RadiLenHaHangPref.loadOrderRadi(PickPutOnlineActivity.this) == 2) {
            radiRemain.setChecked(true);
            loadPickAndPutAwayView(username, 2, null, -1);
        }
        else if (RadiLenHaHangPref.loadOrderRadi(PickPutOnlineActivity.this) == 3) {
            radiFinished.setChecked(true);
            loadPickAndPutAwayView(username, 3, null, -1);
        }
        else if (RadiLenHaHangPref.loadOrderRadi(PickPutOnlineActivity.this) == 4){
            radiAisle.setChecked(true);
            loadPickAndPutAwayView(username, 4, null, strAisle);
        }
        else if (RadiLenHaHangPref.loadOrderRadi(PickPutOnlineActivity.this) == 5) {
            radiTicket.setChecked(true);
            loadPickAndPutAwayView(username, 5, strOrderNumber, -1);
        }
    }






    private void radiCheckedOrder() {
        if (RadiLenHaHangPref.loadOrderRadi(PickPutOnlineActivity.this) == 1)
            radiPriority.setChecked(true);
        else if (RadiLenHaHangPref.loadOrderRadi(PickPutOnlineActivity.this) == 2)
            radiRemain.setChecked(true);
        else if (RadiLenHaHangPref.loadOrderRadi(PickPutOnlineActivity.this) == 3)
            radiFinished.setChecked(true);
        else if (RadiLenHaHangPref.loadOrderRadi(PickPutOnlineActivity.this) == 4)
            radiAisle.setChecked(true);
        else if (RadiLenHaHangPref.loadOrderRadi(PickPutOnlineActivity.this) == 5)
            radiTicket.setChecked(true);
    }


    private void showDialog(){
        final AlertDialog.Builder builder = new AlertDialog.Builder(PickPutOnlineActivity.this);
        builder.setCancelable(false);
        LayoutInflater inflater = getLayoutInflater();
        @SuppressLint("ResourceType") View dialogView = inflater.inflate(R.layout.layout_pick_put_detail, (ViewGroup) findViewById(R.layout.activity_dispatching_order_packing));
        builder.setView(dialogView);
        final Dialog dialog2 = builder.create();

        btnClose = dialogView.findViewById(R.id.btnClose);

        tvResult = dialogView.findViewById(R.id.tvResult);
        tvPltScannedQty = dialogView.findViewById(R.id.tvPltScannedQty);
        tvPalletNumber = dialogView.findViewById(R.id.tvPalletNumber);
        tvLocationNumber = dialogView.findViewById(R.id.tvLocationNumber);
        tvProductName = dialogView.findViewById(R.id.tvProductName);
        tvPackageQty = dialogView.findViewById(R.id.tvPackageQty);
        tvProductionDate = dialogView.findViewById(R.id.tvProductionDate);
        tvExpDate = dialogView.findViewById(R.id.tvExpDate);
        et_target_scan_detail = view.findViewById(R.id.et_target_scan_detail);
        tv_prev_barcode_detail = view.findViewById(R.id.tv_prev_barcode_detail);
        tvMsg = view.findViewById(R.id.tv_msg);

        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog2.dismiss();
            }
        });
        et_target_scan_detail.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {

                View view = dialog2.getCurrentFocus();
                if (view != null) {
                    InputMethodManager inputManager = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                    inputManager.hideSoftInputFromWindow(view.getWindowToken(), 1);
                }

                String data = s.toString();
                data.trim();
                if (data.contains("\n")) {
                    if (data.length() > 2) {
                        String type = data.substring(0, 2);
                        if (type.equalsIgnoreCase("LO")) {
//                loadPickAndPutAwayLocationScan(data);
                            locationBuilder.append(data.substring(2));
                            tvMsg.setText(R.string.pick_put_updating);
                            loadPickAndPutAwayLocationScan("LO000" + locationBuilder.toString());
                        } else if (type.equalsIgnoreCase("PI")) {
                            loadPickAndPutAwayPalletScan(data);
                        } else {
                            String stringNumber = data.substring(2);
                            if (type.equalsIgnoreCase("RK")) {
                                if (timeScanToCreateLocation == 0) {
                                    locationBuilder.append(stringNumber);
                                } else {
                                    locationBuilder = new StringBuilder();
                                    locationBuilder.append(stringNumber);
                                    timeScanToCreateLocation = 0;
                                }
                                tvMsg.setText(String.format(getString(R.string.pick_put_rk), stringNumber));
                                timeScanToCreateLocation++;
                            } else if (type.equalsIgnoreCase("HI")) {
                                if (timeScanToCreateLocation == 1) {
                                    locationBuilder.append(stringNumber);
                                    tvMsg.setText(R.string.pick_put_updating);
                                    loadPickAndPutAwayLocationScan("LO000" + locationBuilder.toString());

                                    timeScanToCreateLocation = 0;
                                    locationBuilder = new StringBuilder();
                                }
                            }
                        }
                    }
                }
            }
        });

        ivCameraScan_detail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                IntentIntegrator integrator = new IntentIntegrator(PickPutOnlineActivity.this);
                integrator.setCameraId(0);
                integrator.setBeepEnabled(false);
                integrator.setCaptureActivity(ScanCameraPortrait.class);
                integrator.initiateScan();
            }
        });
        dialog2.show();
    }

    private void loadPickAndPutAwayPalletScan(String barcode) {
        String username = LoginPref.getUsername(this);
        String androidID = Utilities.getAndroidID(this);
        Integer storeId = LoginPref.getStoreId(this);
        MediaType mediaType = MediaType.parse("application/x-www-form-urlencoded");
        RequestBody body = RequestBody.create(mediaType, String.format("UserName=%s&ScanResult=%s&DeviceNumber=%s", username, barcode, androidID));
        MyRetrofit.initRequest(this).loadPickAndPutAwayPalletScan(body).enqueue(new Callback<List<PalletPickPut>>() {
            @Override
            public void onResponse(Response<List<PalletPickPut>> response, Retrofit retrofit) {
                if (response.isSuccess()) {
                    List<PalletPickPut> data = response.body();
                    if (data != null && data.size() > 0) {
                        pallet = data.get(0);
                        //tvResult, tvPltScannedQty,tvPalletNumber,tvLocationNumber,tvProductName,tvPackageQty,tvProductionDate,tvExpDate;
                        tvResult.setText(pallet.returnResult);
                        tvPltScannedQty.setText(pallet.PltScannedQty);
                        tvPalletNumber.setText(pallet.PalletNumber +"");
                        tvLocationNumber.setText(pallet.LocationNumber);
                        tvProductName.setText(pallet.ProductName);
                        tvPackageQty.setText(pallet.Cartons+"");
                        tvProductionDate.setText(pallet.ProductionDate);
                        tvExpDate.setText(pallet.UseByDate);
                    }
                }
            }

            @Override
            public void onFailure(Throwable t) {

            }
        });
    }

    private void loadPickAndPutAwayLocationScan(String barcode) {
        if (pallet == null) {
            return;
        }
        final String oldLocation = pallet.LocationNumber;
        final PickAndPutAwayLocationScanParam param = new PickAndPutAwayLocationScanParam(barcode, pallet.PalletID, pallet.OrderID, pallet.OrderNumber, username, Utilities.getAndroidID(this), storeId);
        MyRetrofit.initRequest(this).loadPickAndPutAwayLocationScan(param).enqueue(new Callback<List<PalletPickPut>>() {
            @Override
            public void onResponse(Response<List<PalletPickPut>> response, Retrofit retrofit) {
                if (response.isSuccess()) {
                    List<PalletPickPut> data = response.body();
                    if (data != null && data.size() > 0) {
                        pallet = data.get(0);
                        tvResult.setText(pallet.returnResult);
                        tvPltScannedQty.setText(pallet.PltScannedQty);
                        tvPalletNumber.setText(pallet.PalletNumber +"");
                        tvLocationNumber.setText(pallet.LocationNumber);
                        tvProductName.setText(pallet.ProductName);
                        tvPackageQty.setText(pallet.Cartons+"");
                        tvProductionDate.setText(pallet.ProductionDate);
                        tvExpDate.setText(pallet.UseByDate);

                        updateMsgDone(oldLocation, pallet.LocationNumber, pallet.returnStatus);
                    } else {
                        tvMsg.setText(R.string.pick_put_update_failed);
                    }
                } else {
                    tvMsg.setText(R.string.pick_put_update_failed);
                }
            }

            @Override
            public void onFailure(Throwable t) {
                tvMsg.setText(R.string.pick_put_update_failed);
            }
        });
    }

    private void updateMsgDone(String oldLocation, String newLocation, String returnStatus) {
        String msg = String.format(getString(R.string.pick_put_ab_hi), oldLocation, newLocation, returnStatus);
        int start1 = msg.indexOf(oldLocation);
        int start2 = msg.indexOf(newLocation);
        int start3 = msg.indexOf(returnStatus);

        SpannableString span = new SpannableString(msg);
        span.setSpan(new ForegroundColorSpan(Color.RED), start1, start1 + oldLocation.length(), SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE);
        span.setSpan(new ForegroundColorSpan(Color.RED), start2, start2 + newLocation.length(), SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE);
        span.setSpan(new ForegroundColorSpan(Color.RED), start3, start3 + returnStatus.length(), SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE);
        Utilities.speakingSomeThingslow(returnStatus, PickPutOnlineActivity.this);

        tvMsg.setText(span);
    }
}