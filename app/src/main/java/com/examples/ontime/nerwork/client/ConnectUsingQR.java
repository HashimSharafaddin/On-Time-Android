package com.examples.ontime.nerwork.client;


import static android.content.Context.SENSOR_SERVICE;
import static com.examples.ontime.nerwork.utils.WifiUtils.getHotspotIpAddress;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.net.wifi.WifiNetworkSpecifier;
import android.net.wifi.rtt.RangingRequest;
import android.net.wifi.rtt.RangingResult;
import android.net.wifi.rtt.RangingResultCallback;
import android.net.wifi.rtt.WifiRttManager;
import android.os.Build;
import android.os.Handler;
import android.provider.Settings;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.app.ActivityCompat;


import com.examples.ontime.nerwork.utils.ConnectionDetails;
import com.examples.ontime.util.Constants;
import com.examples.ontime.util.Utils;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ConnectUsingQR {


    Activity activity;

    public ConnectUsingQR(Activity activity) {
        this.activity = activity;
    }

    public void  startConnection(String qrCodeString){
        extractQrCodeData(qrCodeString);
    }



    public void extractQrCodeData(String qrCodeString) {
        try {
            // Convert the QR code string into a JSONObject
            JSONObject jsonObject = new JSONObject(qrCodeString);

            // Extract values
            String ssid = jsonObject.getString(Constants.KEY_SSID);
            String password = jsonObject.getString(Constants.KEY_PASSWORD);
            String ip = jsonObject.getString(Constants.KEY_IP);
            int port = jsonObject.getInt(Constants.KEY_SERVER_PORT); // Since port is an integer
            connectToWiFi(ssid, password);


        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(activity, "Invalid QR Code Data",Toast.LENGTH_SHORT).show();
            System.out.println("Invalid QR Code Data : "+ e.getMessage());
        }
    }



    private static final int LOCATION_PERMISSION_REQUEST = 1;

    public void connectToWiFi(String ssid, String password) {

        if (ActivityCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(activity, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST);
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            connectUsingNetworkSpecifier(ssid, password);
        }
        else {
            connectUsingWifiManager(ssid, password);
        }
    }




//        if (ActivityCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
//        return;
//    }
//    List<ScanResult> wifiList = wifiManager.getScanResults();
//        for (ScanResult scanResult : wifiList) {
//        Log.d("WiFi", "Available network: " + scanResult.SSID);
//    }
    private void connectUsingWifiManager(String ssid, String password) {
        WifiManager wifiManager = (WifiManager) activity.getApplicationContext().getSystemService(Context.WIFI_SERVICE);

        if (!wifiManager.isWifiEnabled()) {
            wifiManager.setWifiEnabled(true); // Enable Wi-Fi if it's disabled
            activity.startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS));
        }


        WifiConfiguration wifiConfig = new WifiConfiguration();
        wifiConfig.SSID = "\"" + ssid + "\""; // Wrap SSID in quotes
        wifiConfig.preSharedKey = "\"" + password + "\""; // Wrap password in quotes

        int netId = wifiManager.addNetwork(wifiConfig);
        if (netId != -1) {
            wifiManager.disconnect();
            wifiManager.enableNetwork(netId, true);
            wifiManager.reconnect();
//            Toast.makeText(activity, "Connected to " + ssid, Toast.LENGTH_SHORT).show();
             ConnectionDetails connectionDetails = ConnectionDetails.getInstance();
             connectionDetails.setIp(Utils.getIPAddress(true));
             connectionDetails.setSsid(ssid);
             connectionDetails.setPassword(password);
             connectionDetails.setPort(2999);
            sendConnectionMessage();
        }
        else {
            Toast.makeText(activity, "Failed to connect to " + ssid, Toast.LENGTH_SHORT).show();
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.Q)
    private void connectUsingNetworkSpecifier(String ssid, String password) {


        disconnectFromCurrentNetwork();


        WifiNetworkSpecifier wifiNetworkSpecifier = new WifiNetworkSpecifier.Builder()
                .setSsid(ssid)
                .setWpa2Passphrase(password)
//                .setWpa3Passphrase(password)
                .build();

        NetworkRequest networkRequest = new NetworkRequest.Builder()
                .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                .setNetworkSpecifier(wifiNetworkSpecifier)
                .build();

        ConnectivityManager connectivityManager = (ConnectivityManager) activity.getSystemService(Context.CONNECTIVITY_SERVICE);
        connectivityManager.requestNetwork(networkRequest, new ConnectivityManager.NetworkCallback() {
            @Override
            public void onAvailable(@NonNull Network network) {
                connectivityManager.bindProcessToNetwork(network); // Bind the process to the network
                sendConnectionMessage();
            }

            @Override
            public void onUnavailable() {
                Toast.makeText(activity, "onUnavailable Failed to connect to " + ssid, Toast.LENGTH_SHORT).show();
            }
        });
    }



    private void disconnectFromCurrentNetwork() {
        ConnectivityManager connectivityManager = (ConnectivityManager) activity.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            connectivityManager.bindProcessToNetwork(null); // Unbind any previous network
        } else {
            WifiManager wifiManager = (WifiManager) activity.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            if (wifiManager != null) {
                wifiManager.disconnect();
            }
        }
    }



    String hostIp;
   public void sendConnectionMessage(){
        if (hostIp==null)
            hostIp = getHotspotIpAddress(activity.getApplicationContext());

        if (hostIp!=null){
            ClientMessage message = new ClientMessage(ClientMessage.MessageCodes.ConnectionRequest.getValue(),"ConnectionRequest","1");
            ClientSocketManager.getInstance().connect("192.168.137.1");
//            ClientSocketManager.getInstance().connect(hostIp);
            Handler handler = new Handler();

            handler.postDelayed(() -> {ClientSocketManager.getInstance().sendMessage(message.toJSON());}, 500);


            handler.postDelayed(() -> {ClientSocketManager.getInstance().sendMessage(message.toJSON());}, 500);

        }
    }



    void sendConnectionRequestMsg(){

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) startLoop();


        if (hostIp==null) hostIp = getHotspotIpAddress(activity.getApplicationContext());

        if (hostIp!=null){
            ClientMessage message = new ClientMessage(ClientMessage.MessageCodes.ConnectionRequest.getValue(),"ConnectionRequest","1");
            ClientSocketManager.getInstance().connect(hostIp);
            Handler handler = new Handler();
            handler.postDelayed(() -> {ClientSocketManager.getInstance().sendMessage(message.toJSON());}, 500);
        }
    }




    void  disconnect(Context context){
        disconnectWiFi();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            disconnectWiFiAndroid10();
        }
    }

    private ConnectivityManager.NetworkCallback networkCallback;



     public void disconnectWiFi() {
        WifiManager wifiManager = (WifiManager) activity.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        wifiManager.disconnect();
        Toast.makeText(activity, "Disconnected from Wi-Fi", Toast.LENGTH_SHORT).show();
    }

    /** ✅ Method to Disconnect from Network in Android 10+ */
    @RequiresApi(api = Build.VERSION_CODES.Q)
    public void disconnectWiFiAndroid10() {
        ConnectivityManager connectivityManager = (ConnectivityManager) activity.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (networkCallback != null) {
            connectivityManager.unregisterNetworkCallback(networkCallback);
            connectivityManager.bindProcessToNetwork(null);
            Toast.makeText(activity, "Disconnected from Wi-Fi", Toast.LENGTH_SHORT).show();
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
    private final Handler handler = new Handler();
    private final int INTERVAL_MS = 3000; // how often to send updates



    @RequiresApi(Build.VERSION_CODES.P)
    void  initCalculations(){

        wifiManager = (WifiManager) activity.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        rttManager = (WifiRttManager) activity.getSystemService(Context.WIFI_RTT_RANGING_SERVICE);
        sensorManager = (SensorManager) activity.getSystemService(SENSOR_SERVICE);

        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);

        sensorManager.registerListener(new SensorEventListener() {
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
            public void onAccuracyChanged(Sensor sensor, int i) {}
        }, accelerometer, SensorManager.SENSOR_DELAY_UI);

        sensorManager.registerListener(new SensorEventListener() {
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
            public void onAccuracyChanged(Sensor sensor, int i) {}
        }, magnetometer, SensorManager.SENSOR_DELAY_UI);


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
                sendConnectionRequestMsg();
                handler.postDelayed(this, INTERVAL_MS);
            }
        }, INTERVAL_MS);
    }


    @RequiresApi(Build.VERSION_CODES.P)
    private void startRtt() {

        if (ActivityCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED ||
                ActivityCompat.checkSelfPermission(activity, Manifest.permission.NEARBY_WIFI_DEVICES) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        List<ScanResult> rttCapable = new ArrayList<>();
        for (ScanResult result : wifiManager.getScanResults()) {
            if (result.is80211mcResponder()) {
                rttCapable.add(result);
            }
        }

        if (rttCapable.isEmpty()) return;

        RangingRequest request = new RangingRequest.Builder().addAccessPoints(rttCapable).build();

        rttManager.startRanging(request, activity.getMainExecutor(), new RangingResultCallback() {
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



}
