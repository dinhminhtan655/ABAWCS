package com.wcs.wcs.main.scanbarcode2;

import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.JsonObject;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import com.wcs.wcs.R;
import com.wcs.wcs.api.MyRetrofit;
import com.wcs.wcs.main.ShowHomeButtonActivity;
import com.wcs.wcs.main.detailphieu.chuphinh.ScanCameraPortrait;
import com.wcs.wcs.main.emdk.ScanListener;
import com.wcs.wcs.preferences.LoginPref;
import com.wcs.wcs.utilities.Utilities;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import retrofit.Callback;
import retrofit.Response;
import retrofit.Retrofit;

public class ScanBarcode2Activity extends ShowHomeButtonActivity implements ScanListener {

    private String username, androidID;
    @BindView(R.id.rcScanBarcode2)
    public RecyclerView rcScanBarcode2;
    @BindView(R.id.et_target_scan)
    public EditText etTargetScan;
    @BindView(R.id.tv_prev_barcode)
    public TextView tvPrevBarcode;
    private ProductAdapter adapter;
    //    private Check check;
    private List<Product> list;
    boolean iCheck = false;
    private String DOSave = "";

//    public interface Check {
//        boolean checkData(boolean iHas, int iPosition);
//    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan_barcode2);
        Utilities.showBackIcon(getSupportActionBar());
        getSupportActionBar().setTitle("Scan Barcode 2");
        ButterKnife.bind(this);
        username = LoginPref.getUsername(this);
        androidID = Utilities.getAndroidID(getApplicationContext());

        adapter = new ProductAdapter();
        rcScanBarcode2.setAdapter(adapter);

        list = new ArrayList<>();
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
    }

    @Override
    public void onData(String data) {
        data = data.trim();
        tvPrevBarcode.setText(data);
        etTargetScan.setText("");
        if (data.startsWith("DO")) {
            DOSave = data;
            getProductScanDO(data);
        } else {
            if (list.size() > 0) {
                for (int i = 0; i < list.size(); i++) {
                    if (list.get(i).barcodeString.trim().equalsIgnoreCase(data)) {
                        iCheck = true;
                        break;
                    }
                }
                if (iCheck) {
                    updateProductScanDO(data,"OK", DOSave);
                    Utilities.speakingSomeThingslow("Có tồn tại", ScanBarcode2Activity.this);
                } else {
                    updateProductScanDO(data,"NO", DOSave);
                    Utilities.speakingSomeThingslow("Không tìm thấy", ScanBarcode2Activity.this);
                }
                iCheck = false;
            } else
                Utilities.speakingSomeThingslow("vui lòng scan mã DO trước", ScanBarcode2Activity.this);
        }
    }

    private void getProductScanDO(String data) {

        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("ScanResult", data);
        jsonObject.addProperty("UserName", username);
        jsonObject.addProperty("DeviceNumber", androidID);

        MyRetrofit.initRequest(this).getProductScanXuat2(jsonObject).enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Response<List<Product>> response, Retrofit retrofit) {
                if (response.isSuccess() && response.body() != null) {
                    if (response.body().size() == 0) {
                        Toast.makeText(ScanBarcode2Activity.this, "Không có dữ liệu", Toast.LENGTH_SHORT).show();
                        Utilities.speakingSomeThingslow("Không có dữ liệu", ScanBarcode2Activity.this);
                    }
                    list.clear();
                    list = response.body();
                    adapter.replace(response.body());
                    adapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(Throwable t) {
                Toast.makeText(ScanBarcode2Activity.this, "Thất bại", Toast.LENGTH_SHORT).show();
            }
        });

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
        super.onActivityResult(requestCode, resultCode, intent);
        if (requestCode == IntentIntegrator.REQUEST_CODE) {
            if (resultCode == RESULT_OK) {
                IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, intent);
                String data = result.getContents();
                onData(data);

            }
        }
    }


    private void updateProductScanDO(String data,String result, String strDO){

        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("ScanResult",data);
        jsonObject.addProperty("OrderNumber",strDO);
        jsonObject.addProperty("Result",result);
        jsonObject.addProperty("UserName","");
        jsonObject.addProperty("DeviceNumber","");

        MyRetrofit.initRequest(ScanBarcode2Activity.this).UpdateProductScanXuat2(jsonObject).enqueue(new Callback<String>() {
            @Override
            public void onResponse(Response<String> response, Retrofit retrofit) {
                if(response.isSuccess() && response.body() != null){
                    getProductScanDO(DOSave);
                }else {
                    Toast.makeText(ScanBarcode2Activity.this, "Cập nhật thất bại", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Throwable t) {
                Toast.makeText(ScanBarcode2Activity.this, "Cập nhật thất bại", Toast.LENGTH_SHORT).show();
            }
        });


    }
}