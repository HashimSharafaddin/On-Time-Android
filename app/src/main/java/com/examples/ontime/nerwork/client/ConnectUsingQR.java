package com.examples.ontime.nerwork.client;


import static com.examples.ontime.nerwork.utils.WifiUtils.getHotspotIpAddress;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.net.wifi.WifiNetworkSpecifier;
import android.os.Build;
import android.os.Handler;
import android.provider.Settings;
import android.widget.Toast;
import androidx.annotation.RequiresApi;
import androidx.core.app.ActivityCompat;


import com.examples.ontime.nerwork.utils.ConnectionDetails;
import com.examples.ontime.util.Constants;
import com.examples.ontime.util.Utils;

import org.json.JSONObject;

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

//            System.out.println("SSID: " + ssid);
//            System.out.println("Password: " + password);
//            System.out.println("IP Address: " + ip);
//            System.out.println("Port: " + port);

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(activity, "Invalid QR Code Data",Toast.LENGTH_SHORT).show();
//            networkStatus.Failure(1,e);
            System.out.println("Invalid QR Code Data");
        }
    }





    private static final int LOCATION_PERMISSION_REQUEST = 1;

    public void connectToWiFi(String ssid, String password) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            connectUsingNetworkSpecifier(ssid, password);
        }
        else {
            connectUsingWifiManager(ssid, password);
        }
    }

    private void connectUsingWifiManager(String ssid, String password) {
        WifiManager wifiManager = (WifiManager) activity.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        if (!wifiManager.isWifiEnabled()) {
            wifiManager.setWifiEnabled(true); // Enable Wi-Fi if it's disabled
            activity.startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS));

        }
        if (ActivityCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(activity, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST);
            return;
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
//            Toast.makeText(activity, "Failed to connect to " + ssid, Toast.LENGTH_SHORT).show();
//            Log.e(TAG, "onActivityResult: " +scannedData );

        }
    }

    @RequiresApi(api = Build.VERSION_CODES.Q)
    private void connectUsingNetworkSpecifier(String ssid, String password) {
        WifiNetworkSpecifier wifiNetworkSpecifier = new WifiNetworkSpecifier.Builder()
                .setSsid(ssid)
                .setWpa2Passphrase(password)
                .build();

        NetworkRequest networkRequest = new NetworkRequest.Builder()
                .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                .setNetworkSpecifier(wifiNetworkSpecifier)
                .build();

        ConnectivityManager connectivityManager = (ConnectivityManager) activity.getSystemService(Context.CONNECTIVITY_SERVICE);
        connectivityManager.requestNetwork(networkRequest, new ConnectivityManager.NetworkCallback() {
            @Override
            public void onAvailable(Network network) {
                connectivityManager.bindProcessToNetwork(network); // Bind the process to the network
    //                Toast.makeText(activity, "Connected to " + ssid, Toast.LENGTH_SHORT).show();
                sendConnectionMessage();
            }

            @Override
            public void onUnavailable() {
                Toast.makeText(activity, "onUnavailable Failed to connect to " + ssid, Toast.LENGTH_SHORT).show();
            }
        });
    }




    private void connectToHotspot(String ssid, String password) {

        Toast.makeText(activity.getApplicationContext(),"connectToHotspot",Toast.LENGTH_SHORT).show();
        // Use WifiManager to connect to the scanned network
        WifiConfiguration conf = new WifiConfiguration();
        conf.SSID = "\"" + ssid + "\"";
        conf.preSharedKey = "\"" + password + "\"";
        WifiManager wifiManager = null;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            wifiManager = (WifiManager) activity.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        }
        assert wifiManager != null;
        wifiManager.addNetwork(conf);
        // Enable and connect to the network...
    }



    String hostIp;
    void sendConnectionMessage(){

//        disconnect(activity);
        if (hostIp==null)
            hostIp = getHotspotIpAddress(activity.getApplicationContext());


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

    /** ✅ Method to Forget Wi-Fi (Only Android 9 and Below) */
    public void forgetWiFi(String ssid) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Toast.makeText(activity, "Forgetting Wi-Fi is not allowed on Android 10+", Toast.LENGTH_SHORT).show();
            return;
        }

        WifiManager wifiManager = (WifiManager) activity.getApplicationContext().getSystemService(Context.WIFI_SERVICE);

        if (ActivityCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(activity, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST);
            return;
        }

        List<WifiConfiguration> configuredNetworks = wifiManager.getConfiguredNetworks();
        for (WifiConfiguration config : configuredNetworks) {
            if (config.SSID.equals("\"" + ssid + "\"")) {
                wifiManager.removeNetwork(config.networkId);
                wifiManager.saveConfiguration();
                break;
            }
        }

        wifiManager.disconnect();
        Toast.makeText(activity, "Disconnected and forgot " + ssid, Toast.LENGTH_SHORT).show();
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


}
