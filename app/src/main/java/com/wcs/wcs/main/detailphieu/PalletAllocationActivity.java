package com.wcs.wcs.main.detailphieu;

import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.JsonObject;
import com.toptoche.searchablespinnerlibrary.SearchableSpinner;
import com.wcs.wcs.R;
import com.wcs.wcs.api.ComboCustomerResult;
import com.wcs.wcs.api.MyRetrofit;
import com.wcs.wcs.api.NoInternet;
import com.wcs.wcs.api.RetrofitError;
import com.wcs.wcs.api.xdoc.ComboAllocation;
import com.wcs.wcs.databinding.ActivityPalletAllocationBinding;
import com.wcs.wcs.main.BaseActivity;
import com.wcs.wcs.preferences.LoginPref;
import com.wcs.wcs.utilities.Utilities;
import com.wcs.wcs.utilities.WifiHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import butterknife.BindView;
import butterknife.ButterKnife;
import retrofit.Callback;
import retrofit.Response;
import retrofit.Retrofit;

public class PalletAllocationActivity extends BaseActivity implements View.OnClickListener {

    public static final String TAG = PalletAllocationActivity.class.getSimpleName();
    ActivityPalletAllocationBinding binding;

    @BindView(R.id.btnF)
    Button btnF;

    @BindView(R.id.btnB)
    Button btnB;

    @BindView(R.id.btnA)
    Button btnA;
    @BindView(R.id.btnGanTuDong)
    Button btnGanTuDong;

    @BindView(R.id.edtDay)
    EditText edtDay;

    @BindView(R.id.edtHangO)
    EditText edtHangO;

    @BindView(R.id.edtTang)
    EditText edtTang;

    @BindView(R.id.edtSau)
    EditText edtSau;

    @BindView(R.id.checkboxDon)
    CheckBox checkboxDon;


    @BindView(R.id.checkboxCap)
    CheckBox checkboxCap;


    @BindView(R.id.sp_list_id_location)
    SearchableSpinner searchableSpinner;
    @BindView(R.id.sp_list_room_1)
    SearchableSpinner searchableSpinnerListRoom1;
    @BindView(R.id.sp_list_room_2)
    SearchableSpinner searchableSpinnerListRoom2;
    @BindView(R.id.tvLocation)
    TextView tvLocation;

//    @BindView(R.id.tvChonViTri)
//    TextView tvChonViTri;


    ArrayAdapter<ComboAllocation> spineradapter = null;
    ArrayAdapter<RoomList> spinerRoom1Adapter = null;
    ArrayAdapter<RoomList> spinerRoom2Adapter = null;

    List<ComboAllocation> comboAllocation = new ArrayList<>();

    private String  strType  = "",strStoreID = "", strLocationID = "", strIDRoom1 = "", strIDRoom2 = "", strAisleList1 = "",
            strAisleList2 = "", strBayList1 = "", strBayList2 = "", strHighList1 = "",strHighList2 = "",strDeepList1 = "",strDeepList2 = "";
    private int numberOfBays1 = 0,numberOfBays2 = 0;
    private int numberOfDeeps1 = 0,numberOfDeeps2 = 0;
    private int numberOfHighs1 = 0,numberOfHighs2 = 0;
    boolean boolCheckBoxDon = false, boolCheckBoxCap = false;

    UUID customerId, palletID, productID, receivingOrderId;

    List<RoomList> roomLists = new ArrayList<>();
    List<AisleList> aisleLists = new ArrayList<>();
    List<AisleList> aisleLists2 = new ArrayList<>();

    private int isClick = 0;

    private int room2FirstSelect = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_pallet_allocation);
        Utilities.showBackIcon(getSupportActionBar());
        ButterKnife.bind(this);

        Intent intent = getIntent();
        if(intent != null){
            receivingOrderId = UUID.fromString(getIntent().getStringExtra("RECEIVING_ORDER_ID"));
            productID = UUID.fromString(getIntent().getStringExtra("PRODUCT_ID"));
            customerId = UUID.fromString(getIntent().getStringExtra("CUSTOMER_ID"));
            palletID = UUID.fromString(getIntent().getStringExtra("PALLET_ID"));


        }

        checkboxCap.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if(isChecked){
                    boolCheckBoxCap = true;
                }else{
                    boolCheckBoxCap = false;
                }

            }
        });

        checkboxDon.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if(isChecked){
                    boolCheckBoxDon = true;
                }else{
                    boolCheckBoxDon = false;
                }

            }
        });


        strStoreID = String.valueOf(LoginPref.getStoreId(this));
        strType = "F";
        fetchPalletAllocationList();
        fetchRoomList();
        btnA.setOnClickListener(this);
        btnB.setOnClickListener(this);
        btnF.setOnClickListener(this);
//        btnUpload.setOnClickListener(this);


        btnGanTuDong.setOnClickListener(this);


    }

    void fetchAisleList(String roomID, int roomType){
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("RoomID",roomID);
        MyRetrofit.initRequest(this).FetchComboAisleList(jsonObject).enqueue(new Callback<List<AisleList>>() {
            @Override
            public void onResponse(Response<List<AisleList>> response, Retrofit retrofit) {
                if(response.isSuccess() && response.body() != null){

                    aisleLists.clear();
                    aisleLists2.clear();
                    edtDay.setText("");
                    edtHangO.setText("");
                    edtTang.setText("");
                    edtSau.setText("");
                    if(roomType == 1){
                        aisleLists.addAll(response.body());
                        strAisleList1 = aisleLists.get(0).aisleList;
                        strBayList1 = aisleLists.get(0).baysList;
                        strHighList1 = aisleLists.get(0).highList;
                        strDeepList1 = aisleLists.get(0).deepList;
                        numberOfBays1 = aisleLists.get(0).NumberOfBays;
                        numberOfHighs1 = aisleLists.get(0).NumberOfHighs;
                        numberOfDeeps1 = aisleLists.get(0).NumberOfDeeps;
                    }else{
                        aisleLists2.addAll(response.body());
                        strAisleList2 = aisleLists2.get(0).aisleList;
                        strBayList2 = aisleLists2.get(0).baysList;
                        strHighList2 = aisleLists2.get(0).highList;
                        strDeepList2 = aisleLists2.get(0).deepList;
                        numberOfBays2 = aisleLists2.get(0).NumberOfBays;
                        numberOfHighs2 = aisleLists2.get(0).NumberOfHighs;
                        numberOfDeeps2 = aisleLists2.get(0).NumberOfDeeps;

                    }
                    if(room2FirstSelect > 1){
                        edtDay.setText(strAisleList1+","+strAisleList2);
                    }else{
                        edtDay.setText(strAisleList1);
                        room2FirstSelect++;
                    }

                    edtHangO.setText(numberOfBays1 > numberOfBays2 ?  strBayList1 : strBayList2);
                    edtTang.setText(numberOfHighs1 > numberOfHighs2 ? strHighList1 : strHighList2);
                    edtSau.setText(numberOfDeeps1 > numberOfDeeps2 ? strDeepList1 : strDeepList2);


                }
            }

            @Override
            public void onFailure(Throwable t) {

            }
        });
    }

    void fetchRoomList(){
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("StoreID",strStoreID);
        MyRetrofit.initRequest(this).FetchComboRoomList(jsonObject).enqueue(new Callback<List<RoomList>>() {
            @Override
            public void onResponse(Response<List<RoomList>> response, Retrofit retrofit) {
                if(response.isSuccess() && response.body() != null){
                    roomLists.addAll(response.body());
                    spinerRoom1Adapter = new ArrayAdapter<RoomList>(getBaseContext(), android.R.layout.simple_spinner_dropdown_item, roomLists);
                    spinerRoom2Adapter = new ArrayAdapter<RoomList>(getBaseContext(), android.R.layout.simple_spinner_dropdown_item, roomLists);

                    searchableSpinnerListRoom1.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                            strIDRoom1 = roomLists.get(position).roomID;
                            fetchAisleList(strIDRoom1,1);
                        }

                        @Override
                        public void onNothingSelected(AdapterView<?> parent) {

                        }
                    });

                    searchableSpinnerListRoom1.setAdapter(spinerRoom1Adapter);
                    searchableSpinnerListRoom1.setSelection(0);

                    searchableSpinnerListRoom2.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                            strIDRoom2 = roomLists.get(position).roomID;
                            fetchAisleList(strIDRoom2,2);
                        }

                        @Override
                        public void onNothingSelected(AdapterView<?> parent) {

                        }
                    });

                    searchableSpinnerListRoom2.setAdapter(spinerRoom2Adapter);
                    searchableSpinnerListRoom2.setSelection(1);

                }
            }

            @Override
            public void onFailure(Throwable t) {
                Toast.makeText(PalletAllocationActivity.this, t.toString(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    void fetchPalletAllocationList(){
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("ReceivingOrderID",receivingOrderId.toString());
        jsonObject.addProperty("ProductID",productID.toString());
        jsonObject.addProperty("HomeRoom1","00000000-0000-0000-0000-000000000000");
        jsonObject.addProperty("HomeRoom2","00000000-0000-0000-0000-000000000000");
        jsonObject.addProperty("Type",strType);
        jsonObject.addProperty("StoreID", strStoreID);
        jsonObject.addProperty("CustomerID",customerId.toString());
        MyRetrofit.initRequest(this).FetchPalletAllocationList(jsonObject).enqueue(new Callback<List<ComboAllocation>>() {
            @Override
            public void onResponse(Response<List<ComboAllocation>> response, Retrofit retrofit) {
                if (response.isSuccess() && response.body() != null){
                    comboAllocation = response.body();
                    spineradapter = new ArrayAdapter<ComboAllocation>(getBaseContext(), android.R.layout.simple_spinner_dropdown_item, comboAllocation);
                    searchableSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                            tvLocation.setText(comboAllocation.get(position).getLocationNumber());
                            strLocationID = comboAllocation.get(position).getLocationID().toString();
                            if(isClick != 0){
                                final ProgressDialog dialog = Utilities.getProgressDialog(PalletAllocationActivity.this, getString(R.string.loading_data));
                                dialog.show();
                                if (!WifiHelper.isConnected(PalletAllocationActivity.this)) {
                                    dismissDialog(dialog);
                                    Toast.makeText(PalletAllocationActivity.this, "No Internet", Toast.LENGTH_SHORT).show();
                                    return;
                                }
                                JsonObject jsonObject = new JsonObject();
                                jsonObject.addProperty("LocationID",strLocationID);
                                jsonObject.addProperty("PalletID",palletID.toString());
                                jsonObject.addProperty("UserName",LoginPref.getUsername(PalletAllocationActivity.this));
                                jsonObject.addProperty("DeviceNumber","");

                                MyRetrofit.initRequest(PalletAllocationActivity.this).UpdatePalletAllocationList(jsonObject).enqueue(new Callback<String>() {

                                    @Override
                                    public void onResponse(Response<String> response, Retrofit retrofit) {
                                        if(response.isSuccess() && response.body() != null){

                                            Toast.makeText(PalletAllocationActivity.this, response.body(), Toast.LENGTH_SHORT).show();
                                        }else {

                                            Toast.makeText(PalletAllocationActivity.this,response.code() + response.message(), Toast.LENGTH_SHORT).show();
                                        }
                                        dismissDialog(dialog);
                                    }

                                    @Override
                                    public void onFailure(Throwable t) {
                                        dismissDialog(dialog);
                                        Toast.makeText(PalletAllocationActivity.this, t.toString(), Toast.LENGTH_SHORT).show();
                                    }
                                });
                            }
                            isClick++;

                        }

                        @Override
                        public void onNothingSelected(AdapterView<?> parent) {

                        }
                    });



                    searchableSpinner.setAdapter(spineradapter);
                }
            }

            @Override
            public void onFailure(Throwable t) {
                Toast.makeText(PalletAllocationActivity.this, t.toString(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()){
            case R.id.btnF:
                strType = "F";
//                tvChonViTri.setText("Vị trí trống");
                isClick = 0;
                fetchPalletAllocationList();
                break;
            case R.id.btnB:
                strType = "B";
//                tvChonViTri.setText("Vị trí Có hàng");
                isClick = 0;
                fetchPalletAllocationList();
                break;
            case R.id.btnA:
                strType = "A";
//                tvChonViTri.setText("Tất cả vị trí");
                isClick = 0;
                fetchPalletAllocationList();
                break;

            case R.id.btnGanTuDong:
                updateGanTuDong();
                break;


        }
    }

    void updateGanTuDong(){
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("PalletID", String.valueOf(palletID));
        jsonObject.addProperty("HomeRoom1",strIDRoom1);
        jsonObject.addProperty("HomeRoom2",strIDRoom2);
        jsonObject.addProperty("varLowHigh",0);
        jsonObject.addProperty("varFirstTop",0);
        jsonObject.addProperty("varAisleList",edtDay.getText().toString());
        jsonObject.addProperty("varJoinSmallPallet",boolCheckBoxDon);
        jsonObject.addProperty("varPairs",boolCheckBoxCap);
        jsonObject.addProperty("varBays",edtHangO.getText().toString());
        jsonObject.addProperty("varHigh",edtTang.getText().toString());
        jsonObject.addProperty("varDeep",edtSau.getText().toString());
        jsonObject.addProperty("UserName",LoginPref.getUsername(this));
        jsonObject.addProperty("DeviceNumber","");
        MyRetrofit.initRequest(this).UpdatePalletsAllocation(jsonObject).enqueue(new Callback<String>() {
            @Override
            public void onResponse(Response<String> response, Retrofit retrofit) {
                if(response.isSuccess() && response.body() != null){
                    Toast.makeText(PalletAllocationActivity.this, "OK", Toast.LENGTH_SHORT).show();
                }else {
                    Toast.makeText(PalletAllocationActivity.this, response.message().toString(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Throwable t) {
                Toast.makeText(PalletAllocationActivity.this, t.getMessage().toString(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}