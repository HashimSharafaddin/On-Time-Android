package com.examples.ontime.activities.student.connectToServer;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.LocationManager;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.widget.Toast;
import androidx.core.app.ActivityCompat;
import androidx.lifecycle.ViewModelProvider;

import com.examples.ontime.R;
import com.examples.ontime.activities.base.BaseActivity;
import com.examples.ontime.activities.student.main.StudentMainViewModel;
import com.examples.ontime.activities.student.submitAttendance.SubmitAttendanceActivity;
import com.examples.ontime.databinding.ActivityConnectToServerBinding;
import com.examples.ontime.event.MessageFromServerEvent;
import com.examples.ontime.nerwork.client.ConnectUsingQR;
import com.examples.ontime.nerwork.server.HotspotResponse;
import com.examples.ontime.nerwork.client.ClientMessage;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

public class ConnectToServerActivity extends BaseActivity {

    private static final String TAG = "===ConnectToServer";

    ActivityConnectToServerBinding binding;
    StudentMainViewModel mViewModel;
    String classId;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityConnectToServerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        initListeners();
        getIntentData();
    }


    @Override
    public StudentMainViewModel getViewModel() {
        mViewModel = ViewModelProvider.AndroidViewModelFactory.getInstance(getApplication()).create(StudentMainViewModel.class);
        return mViewModel;
    }


    private void getIntentData(){
        classId = getIntent().getStringExtra("c_id");
    }

    private void initListeners(){

        binding.btnConnectQr.setOnClickListener(view -> {


            WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            if (!wifiManager.isWifiEnabled()) {
                Toast.makeText(context, "Turn on WIFI please", Toast.LENGTH_LONG).show();
                wifiManager.setWifiEnabled(true); // Enable Wi-Fi if it's disabled
                startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS));
                return;
            }

            if (ActivityCompat.checkSelfPermission(getApplicationContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST);
                Toast.makeText(context, getString(R.string.all_permission), Toast.LENGTH_LONG).show();
                return;
            }


            LocationManager locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
            if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                Toast.makeText(context, getString(R.string.turn_on_location), Toast.LENGTH_LONG).show();
                Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                startActivity(intent);
                return;
            }

            openQRScanner();
        });

    }






    void openQRScanner(){
        IntentIntegrator integrator = new IntentIntegrator(this);
        integrator.setDesiredBarcodeFormats(IntentIntegrator.QR_CODE);
        integrator.setPrompt("Scan Wi-Fi QR Code");
        integrator.setCameraId(0);

        integrator.setBeepEnabled(true);
        integrator.setBarcodeImageEnabled(false);
        integrator.initiateScan();
    }




    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (result != null) {
            if (result.getContents() != null) {
                String scannedData = result.getContents();
                Log.e(TAG, "onActivityResult: " +scannedData );
                ConnectUsingQR connectUsingQR = new ConnectUsingQR(this);
                connectUsingQR.extractQrCodeData(scannedData);
            }
        }
        else {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }


    private static final int LOCATION_PERMISSION_REQUEST = 1;

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOCATION_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Location permission granted. Try connecting again.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Location permission denied. Cannot connect to Wi-Fi.", Toast.LENGTH_SHORT).show();
            }
        }
    }






    @Subscribe
    public void MessageFromServer(MessageFromServerEvent event) {
        if (event.getHotspotResponse().getResponseCode()== HotspotResponse.ResponseCodes.ConnectionAccepted.getValue()){
            Intent intent = new Intent(getApplicationContext(), SubmitAttendanceActivity.class);
            intent.putExtra("c_id", classId);
            startActivity(intent);
        }
        else  {
            Toast.makeText(getApplicationContext(), event.getHotspotResponse().getMessage(),Toast.LENGTH_SHORT).show();
        }
    }


    @Override
    public void onResume() {
        super.onResume();
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
    }


    @Override
    public void onStop() {
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
        super.onStop();
    }


    @Override
    protected void onPause() {
        super.onPause();
    }


}
