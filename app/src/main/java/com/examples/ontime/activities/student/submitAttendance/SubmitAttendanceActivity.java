package com.examples.ontime.activities.student.submitAttendance;

import static com.examples.ontime.nerwork.utils.WifiUtils.getHotspotIpAddress;
import static com.examples.ontime.util.SharedPreferenceHelper.studentAcademicNo;
import static com.examples.ontime.util.SharedPreferenceHelper.studentID;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.app.ActivityCompat;
import androidx.lifecycle.ViewModelProvider;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiManager;
import android.net.wifi.rtt.RangingRequest;
import android.net.wifi.rtt.RangingResult;
import android.net.wifi.rtt.RangingResultCallback;
import android.net.wifi.rtt.WifiRttManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.examples.ontime.activities.base.BaseActivity;
import com.examples.ontime.activities.student.main.StudentMainActivity;
import com.examples.ontime.activities.student.main.StudentMainViewModel;

import com.examples.ontime.databinding.ActivitySubmitAttendanceBinding;
import com.examples.ontime.event.MessageFromServerEvent;
import com.examples.ontime.nerwork.client.ClientMessage;
import com.examples.ontime.nerwork.client.ClientSocketManager;
import com.examples.ontime.nerwork.client.ConnectUsingQR;
import com.examples.ontime.nerwork.server.HotspotResponse;
import com.examples.ontime.util.SharedPreferenceHelper;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.ArrayList;
import java.util.List;

public class SubmitAttendanceActivity extends BaseActivity implements SensorEventListener {
    ActivitySubmitAttendanceBinding binding;
    StudentMainViewModel mViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySubmitAttendanceBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        initListeners();
    }

    @Override
    public StudentMainViewModel getViewModel() {
        mViewModel = ViewModelProvider.AndroidViewModelFactory.getInstance(getApplication()).create(StudentMainViewModel.class);
        return mViewModel;
    }



    void initListeners(){
        binding.btnPresent.setOnClickListener(view -> {
            sendAttendanceMessage();
//            initCalculations();

        });

        binding.btnFinish.setOnClickListener(view -> {
            startActivity(new Intent(getApplicationContext(), StudentMainActivity.class));
            finish();
        });
    }


    private final Handler handler = new Handler();

    void sendMsgToHost(String message){
        handler.postDelayed(() -> {ClientSocketManager.getInstance().sendMessage(message);}, 500);
    }


    void sendAttendanceMessage(){
        String sId = SharedPreferenceHelper.getSharedPreferenceString(this,studentID,"");
        String sAcademicNo = SharedPreferenceHelper.getSharedPreferenceString(this,studentAcademicNo,"");
        String classID = getIntent().getStringExtra("c_id");
        String msg = "class_id="+classID+"&user_id="+sId+"&academic_no="+sAcademicNo;

        ClientMessage message = new ClientMessage(ClientMessage.MessageCodes.SubmitPresent.getValue(),msg,studentAcademicNo);
        message.setDistance(distanceMeters);
        message.setDirection(azimuth);

        binding.ivProgress.setVisibility(View.VISIBLE);
        sendMsgToHost(message.toJSON());
    }


    void sendFinishMessage(){
        String msg = "Finish";
        ClientMessage message = new ClientMessage(ClientMessage.MessageCodes.FiniShConnection.getValue(),msg,studentAcademicNo);
        sendMsgToHost(message.toJSON());
    }



    @Subscribe
    public void MessageFromServer(MessageFromServerEvent event) {
        if (event.getHotspotResponse().getResponseCode()== HotspotResponse.ResponseCodes.PresentConfirm.getValue()){
            binding.llPresent.setVisibility(View.GONE);
            binding.llSuccess.setVisibility(View.VISIBLE);
            sendFinishMessage();
        }
        else {
            binding.ivProgress.setVisibility(View.GONE);
            Toast.makeText(getApplicationContext(), event.getHotspotResponse().getMessage(),Toast.LENGTH_SHORT).show();
        }
    }




/////////////////////////////////////////////////////////////

    private WifiRttManager rttManager;
    private WifiManager wifiManager;
    private SensorManager sensorManager;
    private Sensor accelerometer, magnetometer;
    private float[] gravity, geomagnetic;
    private float azimuth; // Direction (° from North)
    private double distanceMeters = -1;
    private final int INTERVAL_MS = 3000; // how often to send updates




    void  initCalculations(){
        wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            rttManager = (WifiRttManager) getSystemService(Context.WIFI_RTT_RANGING_SERVICE);
        }
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
        sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI);
        sensorManager.registerListener(this, magnetometer, SensorManager.SENSOR_DELAY_UI);


        ConnectUsingQR connectUsingQR = new ConnectUsingQR(this);
        connectUsingQR.sendConnectionMessage();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            startLoop();
        }
    }




    @RequiresApi(Build.VERSION_CODES.P)
    private void startLoop() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                startRtt();
                sendAttendanceMessage();
                handler.postDelayed(this, INTERVAL_MS);
            }
        }, INTERVAL_MS);
    }


    @RequiresApi(Build.VERSION_CODES.P)
    private void startRtt() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED)
//                ||
//                ActivityCompat.checkSelfPermission(this, Manifest.permission.NEARBY_WIFI_DEVICES) != PackageManager.PERMISSION_GRANTED)
        {
            return;
        }



        PackageManager pm = context.getPackageManager();
        boolean hasRTT = pm.hasSystemFeature(PackageManager.FEATURE_WIFI_RTT);

        if (hasRTT){
            Toast.makeText(context, "has RTT", Toast.LENGTH_SHORT).show();
        }
        else {
            Toast.makeText(context, "has not RTT", Toast.LENGTH_SHORT).show();
        }

        List<ScanResult> rttCapable = new ArrayList<>();
        for (ScanResult result : wifiManager.getScanResults()) {
            if (result.is80211mcResponder()) {
                rttCapable.add(result);
            }
            else {
                int rssi = result.level; // in dBm
                int freq = result.frequency; // in MHz
                double exp = (27.55 - (20 * Math.log10(freq)) + Math.abs(rssi)) / 20.0;
                double approxDistance = Math.pow(10.0, exp);

                Log.e("RTT", "is80211mcResponder : false " + distanceMeters + " m");

            }
        }

        if (rttCapable.isEmpty()) return;

        RangingRequest request = new RangingRequest.Builder().addAccessPoints(rttCapable).build();

        rttManager.startRanging(request, getMainExecutor(), new RangingResultCallback() {
            @Override
            public void onRangingResults(@NonNull List<RangingResult> results) {
                for (RangingResult result : results) {
                    if (result.getStatus() == RangingResult.STATUS_SUCCESS) {
                        distanceMeters = result.getDistanceMm() / 1000.0;
                        Log.d("RTT", "Distance: " + distanceMeters + " m");
                    }
                }
            }
            @Override
            public void onRangingFailure(int code) {
                Log.e("RTT", "Ranging failed: " + code);
            }
        });
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) gravity = event.values;
        if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) geomagnetic = event.values;

        if (gravity != null && geomagnetic != null) {
            float R[] = new float[9];
            float I[] = new float[9];
            if (SensorManager.getRotationMatrix(R, I, gravity, geomagnetic)) {
                float[] orientation = new float[3];
                SensorManager.getOrientation(R, orientation);
                azimuth = (float) Math.toDegrees(orientation[0]);
                azimuth = (azimuth + 360) % 360;
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) { }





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



}