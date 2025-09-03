package com.wcs.wcs.main.len_ha_hang;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.ImageButton;

import com.wcs.wcs.R;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class UpDownActivity extends AppCompatActivity {

    @BindView(R.id.btnUp)
    ImageButton btnUp;
    @BindView(R.id.btnDown)
    ImageButton btnDown;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_up_down);
        ButterKnife.bind(this);
    }

    @OnClick(R.id.btnUp)
    public void UpStock(){
        Intent intent = new Intent(UpDownActivity.this, PickPutActivity.class);
        intent.putExtra("lenha", "RO");
        startActivity(intent);
    }

    @OnClick(R.id.btnDown)
    public void DownStock() {
        Intent intent = new Intent(UpDownActivity.this, PickPutActivity.class);
        intent.putExtra("lenha", "DO");
        startActivity(intent);
    }
}