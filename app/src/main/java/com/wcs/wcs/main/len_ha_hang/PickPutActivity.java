package com.wcs.wcs.main.len_ha_hang;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.SpannableString;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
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

import androidx.recyclerview.widget.RecyclerView;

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
import com.wcs.wcs.main.QLKhayRo.models.PickPutAwaySync;
import com.wcs.wcs.main.QLKhayRo.models.PickPutSyncBarcodeScan;
import com.wcs.wcs.main.detailphieu.chuphinh.ScanCameraPortrait;
import com.wcs.wcs.main.len_ha_hang.model.Aisle;
import com.wcs.wcs.main.len_ha_hang.model.Ticket;
import com.wcs.wcs.main.vo.PalletPickPut;
import com.wcs.wcs.main.vo.PickPut;
import com.wcs.wcs.preferences.LoginPref;
import com.wcs.wcs.preferences.RadiLenHaHangPref;
import com.wcs.wcs.preferences.SpinCusPrefVin;
import com.wcs.wcs.roomdb.database.AppDatabase;
import com.wcs.wcs.roomdb.models.BarcodeScanOrderDetail;
import com.wcs.wcs.roomdb.models.PickPutDetailOffline;
import com.wcs.wcs.roomdb.models.PickPutOrderDetailRequest;
import com.wcs.wcs.utilities.Utilities;
import com.wcs.wcs.utilities.WifiHelper;

import java.util.ArrayList;
import java.util.List;

import butterknife.ButterKnife;
import butterknife.OnClick;
import retrofit.Callback;
import retrofit.Response;
import retrofit.Retrofit;


public class PickPutActivity extends EmdkActivity {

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
    TextView tvResult, tvPltScannedQty, tvPalletNumber, tvLocationNumber, tvProductName, tvPackageQty, tvProductionDate, tvExpDate, tvMsg;
    EditText et_target_scan_detail;
    TextView tv_prev_barcode_detail;
    ImageView ivCameraScan_detail;
    PalletPickPut pallet;
    private int timeScanToCreateLocation;

    private StringBuilder locationBuilder = new StringBuilder();
    String deviceNumber;

    // Dương Add 13/12/2021
    AppDatabase database;
    PickPutDetailOffline pickPutDetailOffline;
    String rackingCode;
    String hiCode;
    // Dương Add 13/12/2021

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pick_put);
        Utilities.showBackIcon(getSupportActionBar());
        ButterKnife.bind(this);

        // Dương Add 13/12/2021 (init local database)
        database = AppDatabase.getInstance(PickPutActivity.this);
        // Dương Add 13/12/2021


        username = LoginPref.getUsername(this);
        storeId = LoginPref.getStoreId(this);
        deviceNumber = LoginPref.getRingDeviceName(this);


        Bundle b = getIntent().getExtras();
        if (b != null) {
            key = b.getString("lenha");
        }

        adapter = new PickPutAdapter(PickPutActivity.this);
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
        syncDataFromNetworkToLocal();
        radiCheckedOrder();

        if (radiPriority.isChecked()) {
            spinAisle.setEnabled(false);
            spinTicket.setEnabled(false);
            loadDataFromLocal(1);
        }

        rg.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                switch (checkedId) {
                    case R.id.radiPriority:
                        spinAisle.setEnabled(false);
                        spinTicket.setEnabled(false);
                        RadiLenHaHangPref.saveOrderRadi(PickPutActivity.this, 1);
                        loadDataFromLocal(1);
                        break;
                    case R.id.radiRemain:
                        spinAisle.setEnabled(false);
                        spinTicket.setEnabled(false);
                        RadiLenHaHangPref.saveOrderRadi(PickPutActivity.this, 2);
                        loadDataFromLocal(2);
                        break;
                    case R.id.radiFinished:
                        spinAisle.setEnabled(false);
                        spinTicket.setEnabled(false);
                        RadiLenHaHangPref.saveOrderRadi(PickPutActivity.this, 3);
                        loadDataFromLocal(3);
                        break;
                    case R.id.radiAisle:
                        spinAisle.setEnabled(true);
                        spinTicket.setEnabled(false);
                        RadiLenHaHangPref.saveOrderRadi(PickPutActivity.this, 4);
                        loadDataFromLocal(4);
                        break;
                    case R.id.radiTicket:
                        spinAisle.setEnabled(false);
                        spinTicket.setEnabled(true);
                        RadiLenHaHangPref.saveOrderRadi(PickPutActivity.this, 5);
                        loadDataFromLocal(5);
                        break;
                }
            }
        });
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

                    // Dương Add 13/12/2021 (insert từ api về local)
                    for (int i = 0; i < response.body().size(); i++) {
                        database.aisleDao().insert(response.body().get(i));
                    }
                    aisles = database.aisleDao().getAll();
                    //aisles = response.body();
                    // Dương Add 13/12/2021

                    adapterAisle = new ArrayAdapter<>(getBaseContext(), android.R.layout.simple_spinner_dropdown_item, aisles);
                    spinAisle.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                            aisleSelected = aisles.get(i);
                            strAisle = aisleSelected.Aisle;
                            strRoomNumber = aisleSelected.RoomNumber;
                            SpinCusPrefVin.SaveIntVin(PickPutActivity.this, i);
                            if (radiAisle.isChecked()) {
                                //loadPickAndPutAwayView(username, 4, null, strAisle);
                                database.pickPutDao().getAllByKeyAndAisle(4, strAisle);
                            }

                        }

                        @Override
                        public void onNothingSelected(AdapterView<?> adapterView) {

                        }
                    });
                    spinAisle.setAdapter(adapterAisle);

                    if (SpinCusPrefVin.LoadInt(PickPutActivity.this) >= aisles.size()) {
                        spinAisle.setSelection(0);
                    } else {
                        spinAisle.setSelection(SpinCusPrefVin.LoadInt(PickPutActivity.this));
                    }
                }
            }

            @Override
            public void onFailure(Throwable t) {
                AlertDialog.Builder alert = new AlertDialog.Builder(PickPutActivity.this);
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

                    // Dương Add 13/12/2021 (insert từ api về local)
                    for (int i = 0; i < response.body().size(); i++) {
                        database.ticketDao().insert(response.body().get(i));
                    }
                    tickets = database.ticketDao().getAll();
                    //tickets = response.body();
                    // Dương Add 13/12/2021

                    adapterTicket = new ArrayAdapter<>(getBaseContext(), android.R.layout.simple_spinner_dropdown_item, tickets);
                    spinTicket.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                            ticketSelected = tickets.get(i);
                            strOrderNumber = ticketSelected.OrderNumber;
                            SpinCusPrefVin.SaveIntProduct(PickPutActivity.this, i);
                            if (radiTicket.isChecked()) {
                                //loadPickAndPutAwayView(username, 5, strOrderNumber, 0);
                                database.pickPutDao().getAllByKeyAndOrderNumber(5, strOrderNumber);
                            }

                        }

                        @Override
                        public void onNothingSelected(AdapterView<?> adapterView) {

                        }
                    });
                    spinTicket.setAdapter(adapterTicket);

                    if (SpinCusPrefVin.LoadIntProduct(PickPutActivity.this) >= tickets.size()) {
                        spinTicket.setSelection(0);
                    } else {
                        spinTicket.setSelection(SpinCusPrefVin.LoadIntProduct(PickPutActivity.this));
                    }
                }
            }

            @Override
            public void onFailure(Throwable t) {
                AlertDialog.Builder alert = new AlertDialog.Builder(PickPutActivity.this);
                alert.setTitle("Thông Báo");
                alert.setMessage("Không lấy được thông tin khách hàng!");
                alert.setPositiveButton("OK", null);
                alert.show();
            }
        });
    }

    @Override
    public void onData(String data) {
        data = data.trim();
        etTargetScan.setText("");
        tvPrevBarcode.setText(data);
        navigateToDetail(data);
    }

    private void navigateToDetail(String data) {
        if (data.contains("PI")) {
            showDialog();
            loadPickPutDetail(data);
        } else {
            tv_prev_barcode_detail.setText(tvPrevBarcode.getText().toString());
        }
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
        if (RadiLenHaHangPref.loadOrderRadi(PickPutActivity.this) == 1) {
            radiPriority.setChecked(true);
            //loadPickAndPutAwayView(username, 1, null, -1);
            loadDataFromLocal(1);
        } else if (RadiLenHaHangPref.loadOrderRadi(PickPutActivity.this) == 2) {
            radiRemain.setChecked(true);
            //loadPickAndPutAwayView(username, 2, null, -1);
            loadDataFromLocal(2);
        } else if (RadiLenHaHangPref.loadOrderRadi(PickPutActivity.this) == 3) {
            radiFinished.setChecked(true);
            //loadPickAndPutAwayView(username, 3, null, -1);
            loadDataFromLocal(3);
        } else if (RadiLenHaHangPref.loadOrderRadi(PickPutActivity.this) == 4) {
            radiAisle.setChecked(true);
            //loadPickAndPutAwayView(username, 4, null, strAisle);
            loadDataFromLocal(4);
        } else if (RadiLenHaHangPref.loadOrderRadi(PickPutActivity.this) == 5) {
            radiTicket.setChecked(true);
            loadDataFromLocal(5);
            //loadPickAndPutAwayView(username, 5, strOrderNumber, -1);
        }
    }

    private void radiCheckedOrder() {
        if (RadiLenHaHangPref.loadOrderRadi(PickPutActivity.this) == 1)
            radiPriority.setChecked(true);
        else if (RadiLenHaHangPref.loadOrderRadi(PickPutActivity.this) == 2)
            radiRemain.setChecked(true);
        else if (RadiLenHaHangPref.loadOrderRadi(PickPutActivity.this) == 3)
            radiFinished.setChecked(true);
        else if (RadiLenHaHangPref.loadOrderRadi(PickPutActivity.this) == 4)
            radiAisle.setChecked(true);
        else if (RadiLenHaHangPref.loadOrderRadi(PickPutActivity.this) == 5)
            radiTicket.setChecked(true);
    }

    private void showDialog() {
        final AlertDialog.Builder builder = new AlertDialog.Builder(PickPutActivity.this);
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
        et_target_scan_detail = dialogView.findViewById(R.id.et_target_scan_detail);
        tv_prev_barcode_detail = dialogView.findViewById(R.id.tv_prev_barcode_detail);
        ivCameraScan_detail = dialogView.findViewById(R.id.ivCameraScan_detail);
        tvMsg = dialogView.findViewById(R.id.tv_msg);

        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog2.dismiss();
            }
        });


        tv_prev_barcode_detail.addTextChangedListener(new TextWatcher() {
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

                String data = s.toString().trim();

                if (data.length() > 2) {
                    String type = data.substring(0, 2);
                    if (type.equalsIgnoreCase("LO")) {
                        if (tvResult.getText().toString().equalsIgnoreCase("OK") && key.equalsIgnoreCase("RO")) {
                            rackingCode = data.replace("LO", "");
                            // Call function update
                            pickPutDetailOffline.setStoreId(storeId);
                            pickPutDetailOffline.setLabel("Label");
                            pickPutDetailOffline.setReference("Reference");
                            pickPutDetailOffline.setStatus(2);
                            pickPutDetailOffline.setPutAwayScannedBy(username);
                            pickPutDetailOffline.setPutAwayScannedTime(Utilities.getCurrentDateTime());
                            int result = database.pickPutDetailDao().updateScan(pickPutDetailOffline);

                            if (result == 1) {
                                String stringNumber = data.substring(2);
                                locationBuilder.append(stringNumber);
                                tvMsg.setText(String.format(getString(R.string.pick_put_rk), stringNumber));
                                Log.d("DUONG_PALLET_ID", pickPutDetailOffline.palletId);
                            }

                            // Call function insert
                            BarcodeScanOrderDetail barcodeScanOrderDetail = new BarcodeScanOrderDetail();
                            barcodeScanOrderDetail.setBarcodeDataScan(data);
                            barcodeScanOrderDetail.setDataId(pickPutDetailOffline.palletId);
                            barcodeScanOrderDetail.setOrderNumber(pickPutDetailOffline.orderNumber);
                            barcodeScanOrderDetail.setResult("OK");
                            barcodeScanOrderDetail.setScannedBy(username);
                            barcodeScanOrderDetail.setOrderType("LO");
                            barcodeScanOrderDetail.setScannedType(8);
                            barcodeScanOrderDetail.setDeviceNumber(deviceNumber);
                            database.barcodeScanOrderDetailDao().insert(barcodeScanOrderDetail);
                        }
                        else {
                            // hạ hàng
                            rackingCode = data.replace("LO", "");
                            // Call function update
                            pickPutDetailOffline.setStoreId(storeId);
                            pickPutDetailOffline.setLabel("Label");
                            pickPutDetailOffline.setReference("Reference");
                            pickPutDetailOffline.setStatus(1);
                            pickPutDetailOffline.setPutAwayScannedBy(username);
                            pickPutDetailOffline.setPutAwayScannedTime(Utilities.getCurrentDateTime());
                            int result = database.pickPutDetailDao().updateScan(pickPutDetailOffline);

                            if (result == 1) {
                                String stringNumber = data.substring(2);
                                locationBuilder.append(stringNumber);
                                tvMsg.setText(String.format(getString(R.string.pick_put_rk), stringNumber));
                                Log.d("DUONG_PALLET_ID", pickPutDetailOffline.palletId);
                            }

                            // Call function insert
                            BarcodeScanOrderDetail barcodeScanOrderDetail = new BarcodeScanOrderDetail();
                            barcodeScanOrderDetail.setBarcodeDataScan(data);
                            barcodeScanOrderDetail.setDataId(pickPutDetailOffline.palletId);
                            barcodeScanOrderDetail.setOrderNumber(pickPutDetailOffline.orderNumber);
                            barcodeScanOrderDetail.setResult("OK");
                            barcodeScanOrderDetail.setScannedBy(username);
                            barcodeScanOrderDetail.setOrderType("LO");
                            barcodeScanOrderDetail.setScannedType(8);
                            barcodeScanOrderDetail.setDeviceNumber(deviceNumber);
                            database.barcodeScanOrderDetailDao().insert(barcodeScanOrderDetail);
                        }
                    }
                    else if (type.equalsIgnoreCase("PI")) {
                        loadPickPutDetail(data);
                    }
                    else if (type.equalsIgnoreCase("RK")) {
                        if (tvResult.getText().toString().equalsIgnoreCase("OK") && key.equalsIgnoreCase("RO")) {
                            rackingCode = data.replace("RK", "");
                            // Call function update
                            pickPutDetailOffline.setStoreId(storeId);
                            pickPutDetailOffline.setLabel("Label");
                            pickPutDetailOffline.setReference("Reference");
                            pickPutDetailOffline.setStatus(2);
                            pickPutDetailOffline.setPutAwayScannedBy(username);
                            pickPutDetailOffline.setPutAwayScannedTime(Utilities.getCurrentDateTime());
                            int result = database.pickPutDetailDao().updateScan(pickPutDetailOffline);

                            if (result == 1) {
                                String stringNumber = data.substring(2);
                                locationBuilder.append(stringNumber);
                                tvMsg.setText(String.format(getString(R.string.pick_put_rk), stringNumber));
                                PickPutDetailOffline test;
                                test = database.pickPutDetailDao().getDataByPalletId(pickPutDetailOffline.palletId);
                                Log.d("DUONG_PALLET_ID", test.getPutAwayScannedBy());
                            }

                            // Call function insert
                            BarcodeScanOrderDetail barcodeScanOrderDetail = new BarcodeScanOrderDetail();
                            barcodeScanOrderDetail.setBarcodeDataScan(data);
                            barcodeScanOrderDetail.setDataId(pickPutDetailOffline.palletId);
                            barcodeScanOrderDetail.setOrderNumber(pickPutDetailOffline.orderNumber);
                            barcodeScanOrderDetail.setResult("OK");
                            barcodeScanOrderDetail.setScannedBy(username);
                            barcodeScanOrderDetail.setOrderType("RK");
                            barcodeScanOrderDetail.setScannedType(8);
                            barcodeScanOrderDetail.setDeviceNumber(deviceNumber);
                            database.barcodeScanOrderDetailDao().insert(barcodeScanOrderDetail);
                        }
                        else {
                            // hạ hàng
                            rackingCode = data.replace("RK", "");
                            // Call function update
                            pickPutDetailOffline.setStoreId(storeId);
                            pickPutDetailOffline.setLabel("Label");
                            pickPutDetailOffline.setReference("Reference");
                            pickPutDetailOffline.setStatus(1);
                            pickPutDetailOffline.setPutAwayScannedBy(username);
                            pickPutDetailOffline.setPutAwayScannedTime(Utilities.getCurrentDateTime());
                            int result = database.pickPutDetailDao().updateScan(pickPutDetailOffline);

                            if (result == 1) {
                                String stringNumber = data.substring(2);
                                locationBuilder.append(stringNumber);
                                tvMsg.setText(String.format(getString(R.string.pick_put_rk), stringNumber));
                                Log.d("DUONG_PALLET_ID", pickPutDetailOffline.palletId);
                            }

                            // Call function insert
                            BarcodeScanOrderDetail barcodeScanOrderDetail = new BarcodeScanOrderDetail();
                            barcodeScanOrderDetail.setBarcodeDataScan(data);
                            barcodeScanOrderDetail.setDataId(pickPutDetailOffline.palletId);
                            barcodeScanOrderDetail.setOrderNumber(pickPutDetailOffline.orderNumber);
                            barcodeScanOrderDetail.setResult("OK");
                            barcodeScanOrderDetail.setScannedBy(username);
                            barcodeScanOrderDetail.setOrderType("RK");
                            barcodeScanOrderDetail.setScannedType(8);
                            barcodeScanOrderDetail.setDeviceNumber(deviceNumber);
                            database.barcodeScanOrderDetailDao().insert(barcodeScanOrderDetail);
                        }
                    }
                    else if (type.equalsIgnoreCase("HI")) {
                        hiCode = data.replace("HI", "");

                        Log.d("DUONG_PALLET_ID", rackingCode+hiCode);

                        BarcodeScanOrderDetail barcodeScanOrderDetail = new BarcodeScanOrderDetail();
                        barcodeScanOrderDetail.setBarcodeDataScan(rackingCode+hiCode);
                        barcodeScanOrderDetail.setDataId(pickPutDetailOffline.palletId);
                        barcodeScanOrderDetail.setOrderNumber(pickPutDetailOffline.orderNumber);
                        barcodeScanOrderDetail.setResult("OK");
                        barcodeScanOrderDetail.setScannedBy(username);
                        barcodeScanOrderDetail.setOrderType("HI");
                        barcodeScanOrderDetail.setScannedType(8);
                        barcodeScanOrderDetail.setDeviceNumber(deviceNumber);
                        database.barcodeScanOrderDetailDao().insert(barcodeScanOrderDetail);

                        String stringNumber = data.substring(2);
                        StringBuilder locationBuilder = new StringBuilder();
                        locationBuilder.append(stringNumber);
                        tvMsg.setText("OK. Đã chuyển đến vị trí "+pickPutDetailOffline.locationNumber);

                        BarcodeScanOrderDetail test;
                        test = database.barcodeScanOrderDetailDao().getAll().get(0);
                        Log.d("DUONG_PALLET_ID", test.getBarcodeDataScan());
                    }
                }

//                if (data.length() > 2) {
//
//                    Log.d("DUONG", type);
//                    if (type.equalsIgnoreCase("LO")) {
////                loadPickAndPutAwayLocationScan(data);
//                        locationBuilder.append(data.substring(2));
//                        tvMsg.setText(R.string.pick_put_updating);
//                        loadPickAndPutAwayLocationScan("LO000" + locationBuilder.toString());
//                    } else if (type.equalsIgnoreCase("PI")) {
//                        loadPickAndPutAwayPalletScan(data);
//                    } else {
//                        String stringNumber = data.substring(2);
//                        Log.d("Duong", stringNumber);
//                        if (type.equalsIgnoreCase("RK")) {
//                            if (timeScanToCreateLocation == 0) {
//                                locationBuilder.append(stringNumber);
//                            } else {
//                                locationBuilder = new StringBuilder();
//                                locationBuilder.append(stringNumber);
//                                timeScanToCreateLocation = 0;
//                            }
//                            tvMsg.setText(String.format(getString(R.string.pick_put_rk), stringNumber));
//                            timeScanToCreateLocation++;
//                        } else if (type.equalsIgnoreCase("HI")) {
//                            if (timeScanToCreateLocation == 1) {
//                                locationBuilder.append(stringNumber);
//                                tvMsg.setText(R.string.pick_put_updating);
//                                loadPickAndPutAwayLocationScan("LO000" + locationBuilder.toString());
//
//                                timeScanToCreateLocation = 0;
//                                locationBuilder = new StringBuilder();
//                            }
//                        }
//                    }
//                }
            }
        });

        ivCameraScan_detail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                IntentIntegrator integrator = new IntentIntegrator(PickPutActivity.this);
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
                        tvPalletNumber.setText(pallet.PalletNumber + "");
                        tvLocationNumber.setText(pallet.LocationNumber);
                        tvProductName.setText(pallet.ProductName);
                        tvPackageQty.setText(pallet.Cartons + "");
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
                        tvPalletNumber.setText(pallet.PalletNumber + "");
                        tvLocationNumber.setText(pallet.LocationNumber);
                        tvProductName.setText(pallet.ProductName);
                        tvPackageQty.setText(pallet.Cartons + "");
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
        Utilities.speakingSomeThingslow(returnStatus, PickPutActivity.this);

        tvMsg.setText(span);
    }

    // Local Database
    private void syncDataFromNetworkToLocal() {

        database.pickPutDao().deleteAll();
        database.ticketDao().deleteAll();
        database.aisleDao().deleteAll();
        database.pickPutDetailDao().deleteAll();
        database.barcodeScanOrderDetailDao().deleteAll();

        progressDialog = Utilities.getProgressDialog(PickPutActivity.this, "Đang tải...");
        progressDialog.show();

        if (!WifiHelper.isConnected(PickPutActivity.this)) {
            RetrofitError.errorNoAction(PickPutActivity.this, new NoInternet(), TAG, view);
            Utilities.dismissDialog(progressDialog);
            return;
        }

        JsonObject jsonObject1 = new JsonObject();
        jsonObject1.addProperty("UserName", username);
        jsonObject1.addProperty("StoreID", storeId);
        jsonObject1.addProperty("OrderNumber", "");
        jsonObject1.addProperty("Aisle", 1);
        jsonObject1.addProperty("Flag", 0);
        jsonObject1.addProperty("OrderType", key);

        PickPutOrderDetailRequest request = new PickPutOrderDetailRequest();
        request.setUserName(username);
        request.setStoreId(storeId);

        MyRetrofit.initRequest(this).loadPickAndPutAwayView(jsonObject1).enqueue(new Callback<List<PickPut>>() {
            @Override
            public void onResponse(Response<List<PickPut>> response, Retrofit retrofit) {
                if (response.isSuccess() && response.body() != null) {
                    if (response.body().size() > 0) {
                        for (int i = 0; i < response.body().size(); i++) {
                            database.pickPutDao().insert(response.body().get(i));
                        }
                    }
                }
            }

            @Override
            public void onFailure(Throwable t) {
                Utilities.dismissDialog(progressDialog);
            }
        });

        // Insert detail
        MyRetrofit.initRequest(this).getPickPutOrderDetail(request).enqueue(new Callback<List<PickPutDetailOffline>>() {
            @Override
            public void onResponse(Response<List<PickPutDetailOffline>> response, Retrofit retrofit) {
                if (response.isSuccess() && response.body() != null) {
                    if (response.body().size() > 0) {
                        for (int i = 0; i < response.body().size(); i++) {
                            database.pickPutDetailDao().insert(response.body().get(i));
                        }
                    }
                }
            }

            @Override
            public void onFailure(Throwable t) {

            }
        });

        Utilities.dismissDialog(progressDialog);
    }

    private void loadDataFromLocal(int flag) {
        List<PickPut> pickPutList;

        pickPutList = database.pickPutDao().getAllByKey(flag);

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
    }

    private void loadPickPutDetail(String barCode) {
        int palletNumber = Integer.parseInt(barCode.replace("PI", ""));

        // lên hàng
        if (key.equalsIgnoreCase("RO")) {
            pickPutDetailOffline = database.pickPutDetailDao().getByPalletNumber(palletNumber);

            if (barCode != null && pickPutDetailOffline != null) {
                tvResult.setText(pickPutDetailOffline.returnResult == null ? "" : pickPutDetailOffline.returnResult);
                tvPltScannedQty.setText(pickPutDetailOffline.PltScannedQty);
                tvPalletNumber.setText(pickPutDetailOffline.palletNumber + "");
                tvLocationNumber.setText(pickPutDetailOffline.locationNumber);
                tvProductName.setText(pickPutDetailOffline.productName);
                tvPackageQty.setText(pickPutDetailOffline.cartons + "");
                tvProductionDate.setText(pickPutDetailOffline.productionDate);
                tvExpDate.setText(pickPutDetailOffline.useByDate);
            } else {
                tvResult.setText("NO - Không lên / hạ");
                tvPltScannedQty.setText("0/0");
                tvPalletNumber.setText("0");
                tvLocationNumber.setText("");
                tvProductName.setText("");
                tvPackageQty.setText("0");
                tvProductionDate.setText("");
                tvExpDate.setText("");
            }
        }
        else {
            int result = database.pickPutDetailDao().countQtyPalletId(palletNumber);
            Log.d("DUONG_NE", String.valueOf(result));
            // hạ hàng
            if (barCode != null && result > 0) {
                pickPutDetailOffline = database.pickPutDetailDao().getByPalletNumber(palletNumber);
                tvResult.setText(pickPutDetailOffline.returnResult == null ? "" : pickPutDetailOffline.returnResult);
                tvPltScannedQty.setText(pickPutDetailOffline.PltScannedQty);
                tvPalletNumber.setText(pickPutDetailOffline.palletNumber + "");
                tvLocationNumber.setText(pickPutDetailOffline.locationNumber);
                tvProductName.setText(pickPutDetailOffline.productName);
                tvPackageQty.setText(pickPutDetailOffline.cartons + "");
                tvProductionDate.setText(pickPutDetailOffline.productionDate);
                tvExpDate.setText(pickPutDetailOffline.useByDate);
            } else {
                tvResult.setText("NO - Không lên / hạ");
                tvPltScannedQty.setText("0/0");
                tvPalletNumber.setText("0");
                tvLocationNumber.setText("");
                tvProductName.setText("");
                tvPackageQty.setText("0");
                tvProductionDate.setText("");
                tvExpDate.setText("");
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.mdnu_sync_data, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case R.id.action_sync_data:
                syncData();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    public void syncData() {
        final ProgressDialog dialog;
        List<BarcodeScanOrderDetail> syncDataList;
        List<PickPutDetailOffline> syncDataList1;

        syncDataList = database.barcodeScanOrderDetailDao().getAll();
        syncDataList1 = database.pickPutDetailDao().syncDataPickPutOffline();

        if (syncDataList != null) {

            dialog = Utilities.getProgressDialog(this, getString(R.string.loading_data));
            dialog.show();

            for(int i = 0; i < syncDataList.size(); i++) {
                // sync data of pickput detail offline
                PickPutSyncBarcodeScan pickPutSyncBarcodeScan = new PickPutSyncBarcodeScan();
                pickPutSyncBarcodeScan.setUsername(username);
                pickPutSyncBarcodeScan.setDeviceNumber(deviceNumber);
                pickPutSyncBarcodeScan.setOrderNumber(syncDataList.get(i).getOrderNumber() == null ? "" : syncDataList.get(i).getOrderNumber());
                pickPutSyncBarcodeScan.setOrderType(syncDataList.get(i).getOrderType());
                pickPutSyncBarcodeScan.setBarcodeDataScanned(syncDataList.get(i).getBarcodeDataScan());
                pickPutSyncBarcodeScan.setCreatedTime(Utilities.getCurrentDateTime1());
                pickPutSyncBarcodeScan.setScannedBy(username);
                pickPutSyncBarcodeScan.setRemark("");
                pickPutSyncBarcodeScan.setResult(syncDataList.get(i).getResult());
                pickPutSyncBarcodeScan.setUpdatedBy(username);
                pickPutSyncBarcodeScan.setScannedType(syncDataList.get(i).getScannedType());
                pickPutSyncBarcodeScan.setDataId("");

                MyRetrofit.initRequest(this).syncDataBarcodeScan(pickPutSyncBarcodeScan).enqueue(new Callback<String>() {
                    @Override
                    public void onResponse(Response<String> response, Retrofit retrofit) {

                        Log.d("DUONG_SYNC_DATA", response.raw().request().urlString());
                        Log.d("DUONG_SYNC_DATA", String.valueOf(response.code()));

                        if (response.isSuccess()) {
                            Toast.makeText(PickPutActivity.this, "Sync data Barcode Success", Toast.LENGTH_SHORT).show();
                        }
                        else {
                            Toast.makeText(PickPutActivity.this, "Sync data Barcode Failed", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Throwable t) {
                        Log.d("DUONG_SYNC_DATA", t.getMessage());
                        Utilities.dismissDialog(dialog);
                    }
                });
            }

            if (syncDataList1 != null) {

                for(int i = 0; i < syncDataList1.size(); i++) {
                    PickPutAwaySync pickPutAwaySync = new PickPutAwaySync();
                    pickPutAwaySync.setUsername(username);
                    pickPutAwaySync.setDeviceNumber(deviceNumber);
                    pickPutAwaySync.setOrderId(syncDataList1.get(i).orderID == null ? "" : syncDataList1.get(i).orderID);
                    pickPutAwaySync.setOrderNumber(syncDataList1.get(i).orderNumber == null ? "" : syncDataList1.get(i).orderNumber);
                    pickPutAwaySync.setOrderDate(Utilities.getCurrentDateTime1());
                    pickPutAwaySync.setCustomerName(syncDataList1.get(i).customerNumber == null ? "" : syncDataList1.get(i).customerNumber);
                    pickPutAwaySync.setSpecialRequirement(syncDataList1.get(i).specialRequirement == null ? "" : syncDataList1.get(i).specialRequirement);
                    pickPutAwaySync.setLocationNumber(syncDataList1.get(i).locationNumber == null ? "" : syncDataList1.get(i).locationNumber);
                    pickPutAwaySync.setProductNumber(syncDataList1.get(i).productNumber == null ? "" : syncDataList1.get(i).productNumber);
                    pickPutAwaySync.setProductName(syncDataList1.get(i).productName == null ? "" : syncDataList1.get(i).productName);
                    pickPutAwaySync.setPalletId(syncDataList1.get(i).palletId == null ? "" : syncDataList1.get(i).palletId);
                    pickPutAwaySync.setPalletNumber(syncDataList1.get(i).palletNumber == 0 ? 0 : syncDataList1.get(i).palletNumber);
                    pickPutAwaySync.setOriginalQty(syncDataList1.get(i).originalQuantity == 0 ? 0 : syncDataList1.get(i).originalQuantity);
                    pickPutAwaySync.setCartons(syncDataList1.get(i).cartons == 0 ? 0 : syncDataList1.get(i).cartons);
                    pickPutAwaySync.setProductionDate(syncDataList1.get(i).productionDate == null ? "" : syncDataList1.get(i).productionDate);
                    pickPutAwaySync.setUseByDate(syncDataList1.get(i).useByDate == null ? "" : syncDataList1.get(i).useByDate);
                    pickPutAwaySync.setCustomerRef(syncDataList1.get(i).customerRef == null ? "" : syncDataList1.get(i).customerRef);
                    pickPutAwaySync.setScannedBy(syncDataList1.get(i).scannedBy == null ? "" : syncDataList1.get(i).scannedBy);
                    pickPutAwaySync.setStatus(syncDataList1.get(i).status == 0 ? 0 : syncDataList1.get(i).status);
                    pickPutAwaySync.setReturnResult(syncDataList1.get(i).returnResult == null ? "" : syncDataList1.get(i).returnResult);
                    pickPutAwaySync.setUserId(syncDataList1.get(i).userId == null ? "" : syncDataList1.get(i).userId);
                    pickPutAwaySync.setPltScannedQty(syncDataList1.get(i).getPltScannedQty());
                    pickPutAwaySync.setDispatchingOrderDetailId("");
                    pickPutAwaySync.setCreatedTime(Utilities.getCurrentDateTime1());
                    pickPutAwaySync.setPutAwayScannedBy(syncDataList1.get(i).putAwayScannedBy == null ? "" : syncDataList1.get(i).putAwayScannedBy);
                    pickPutAwaySync.setPutAwayScannedTime(syncDataList1.get(i).putAwayScannedTime == null ? "" : syncDataList1.get(i).putAwayScannedTime);
                    pickPutAwaySync.setAfterDPQty(syncDataList1.get(i).afterDPQuantity == 0 ? 0 : syncDataList1.get(i).afterDPQuantity);
                    pickPutAwaySync.setCurrentQty(syncDataList1.get(i).currentQuantity == 0 ? 0 : syncDataList1.get(i).currentQuantity);
                    pickPutAwaySync.setLocationId(syncDataList1.get(i).locationId == null ? "" : syncDataList1.get(i).locationId);
                    pickPutAwaySync.setLabel(syncDataList1.get(i).label == null ? "" : syncDataList1.get(i).label);

                    MyRetrofit.initRequest(this).syncDataPickPut(pickPutAwaySync).enqueue(new Callback<String>() {
                        @Override
                        public void onResponse(Response<String> response, Retrofit retrofit) {
                            if (response.isSuccess()) {
                                Log.d("DUONG_SYNC_DATA", "-----------------------------------------");
                                Log.d("DUONG_SYNC_DATA", response.raw().request().urlString());
                                Log.d("DUONG_SYNC_DATA", String.valueOf(response.code()));

                                Toast.makeText(PickPutActivity.this, "Sync data Barcode Success", Toast.LENGTH_SHORT).show();
                            }
                            else {
                                Toast.makeText(PickPutActivity.this, "Sync data Barcode Failed", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Throwable t) {
                            Log.d("DUONG_SYNC_DATA", t.getMessage());
                            Utilities.dismissDialog(dialog);
                        }
                    });
                }

                Utilities.dismissDialog(dialog);
            }
            else {
                Log.d("DUONG_SYNC_DATA", "NO DATA");
                return;
            }
        }
        else {
            Log.d("DUONG_SYNC_DATA", "NO DATA");
            return;
        }


    }

}
