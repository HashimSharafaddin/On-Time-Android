package com.examples.ontime.activities.student.connectToServer;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.widget.Toast;
import androidx.core.app.ActivityCompat;
import androidx.lifecycle.ViewModelProvider;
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
                Toast.makeText(context, "Turn off WIFI please", Toast.LENGTH_LONG).show();
                wifiManager.setWifiEnabled(true); // Enable Wi-Fi if it's disabled
                startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS));
                return;
            }


            if (ActivityCompat.checkSelfPermission(getApplicationContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST);
                Toast.makeText(context, "Enable LOCATION_PERMISSION please", Toast.LENGTH_LONG).show();
                return;
            }

            openQRScanner();
        });


        binding.send.setOnClickListener(view -> {
            ClientMessage message = new ClientMessage(1,"ConnectionRequest","1");

//            SocketManager socketManager = null;
//            if (socketManager==null){
//                socketManager    =   SocketManager.getInstance();
//            }
//            socketManager.sendConnectionMessage(message.toJSON());
//            SocketManager.getInstance().sendMessage(message.toJSON());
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
            Toast.makeText(getApplicationContext(),"onActivityResult",Toast.LENGTH_SHORT).show();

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









//    public  void extractQrCodeData(String qrCodeString) {
//        try {
//            // Convert the QR code string into a JSONObject
//            JSONObject jsonObject = new JSONObject(qrCodeString);
//
//            // Extract values
//            String ssid = jsonObject.getString("ssid");
//            String password = jsonObject.getString("password");
//            String ip = jsonObject.getString("ip");
//            int port = jsonObject.getInt("port"); // Since port is an integer
//
//            connectToWiFi(ssid, password);
//        } catch (Exception e) {
//            e.printStackTrace();
//            System.out.println("Invalid QR Code Data");
//        }
//    }
//
//
//    public void connectToWiFi(String ssid, String password) {
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
//            connectUsingNetworkSpecifier(ssid, password);
//        }
//        else {
//            connectUsingWifiManager(ssid, password);
//        }
//    }
//
//    private void connectUsingWifiManager(String ssid, String password) {
//        WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
//
//
//        WifiConfiguration wifiConfig = new WifiConfiguration();
//        wifiConfig.SSID = "\"" + ssid + "\""; // Wrap SSID in quotes
//        wifiConfig.preSharedKey = "\"" + password + "\""; // Wrap password in quotes
//
//        int netId = wifiManager.addNetwork(wifiConfig);
//        if (netId != -1) {
//            wifiManager.disconnect();
//            wifiManager.enableNetwork(netId, true);
//            wifiManager.reconnect();
//            Toast.makeText(this, "Connected to " + ssid, Toast.LENGTH_SHORT).show();
//        }
//
//        else {
////            Toast.makeText(this, "Failed to connect to " + ssid, Toast.LENGTH_SHORT).show();
////            Log.e(TAG, "onActivityResult: " +scannedData );
//
//        }
//    }
//
//    @RequiresApi(api = Build.VERSION_CODES.Q)
//    private void connectUsingNetworkSpecifier(String ssid, String password) {
//        WifiNetworkSpecifier wifiNetworkSpecifier = new WifiNetworkSpecifier.Builder()
//                .setSsid(ssid)
//                .setWpa2Passphrase(password)
//                .build();
//
//        NetworkRequest networkRequest = new NetworkRequest.Builder()
//                .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
//                .setNetworkSpecifier(wifiNetworkSpecifier)
//                .build();
//
//        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
//        connectivityManager.requestNetwork(networkRequest, new ConnectivityManager.NetworkCallback() {
//            @Override
//            public void onAvailable(Network network) {
//                connectivityManager.bindProcessToNetwork(network); // Bind the process to the network
//                Toast.makeText(ConnectToServerActivity.this, "Connected to " + ssid, Toast.LENGTH_SHORT).show();
//            }
//
//            @Override
//            public void onUnavailable() {
//                Toast.makeText(ConnectToServerActivity.this, "onUnavailable Failed to connect to " + ssid, Toast.LENGTH_SHORT).show();
//            }
//        });
//    }

//    String hostIp;
//    void sendMessage(){
//
//        if (hostIp==null)
//            hostIp = getHotspotIpAddress(getApplicationContext());
//
//        if (hostIp!=null){
//            new Thread(new MyClientThread("ConnectionRequest",hostIp)).start();
//
////            ClientThread clientThread = new ClientThread(hostIp,2999, "Hello from ClientThread!");
////            clientThread.start();
//        }
//
//    }


}
