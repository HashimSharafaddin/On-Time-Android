package com.examples.ontime.nerwork.server;


import android.app.Activity;
import android.os.Build;
import android.widget.Toast;

import com.examples.ontime.R;

public class DefaultFailureListener implements APManager.OnFailureListener {
    public static final int REQUEST_CODE_WRITE_SETTINGS=12;
    private final Activity activity;

    public DefaultFailureListener(Activity activity) {
        this.activity = activity;
    }

    @Override
    public void onFailure(int failureCode,Exception e) {
        APManager.Utils utils = APManager.getApManager(activity).getUtils();
        String msg = "";
        switch (failureCode) {
            case APManager.ERROR_DISABLE_HOTSPOT:
                msg = "DISABLE HOTSPOT";
                Toast.makeText(activity, activity.getString(R.string.disable_hotspot), Toast.LENGTH_LONG).show();
                activity.startActivity(utils.getTetheringSettingIntent());
                break;
            case APManager.ERROR_DISABLE_WIFI:
                msg =  "DISCONNECT WIFI";
                Toast.makeText(activity, activity.getString(R.string.turn_off_wifi), Toast.LENGTH_LONG).show();
                utils.askForDisableWifi(activity);
                break;
            case APManager.ERROR_GPS_PROVIDER_DISABLED:
                Toast.makeText(activity, activity.getString(R.string.turn_on_location), Toast.LENGTH_LONG).show();
                utils.askForGpsProvider(activity);
                break;
            case APManager.ERROR_LOCATION_PERMISSION_DENIED:
                Toast.makeText(activity, activity.getString(R.string.all_permission), Toast.LENGTH_LONG).show();
                utils.askLocationPermission(activity, REQUEST_CODE_WRITE_SETTINGS);
                break;
            case APManager.ERROR_WRITE_SETTINGS_PERMISSION_REQUIRED:

                Toast.makeText(activity, activity.getString(R.string.all_permission), Toast.LENGTH_LONG).show();
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    utils.askWriteSettingPermission(activity);
                }
                break;

            case APManager.ERROR_UNKNOWN:

//                Toast.makeText(activity, "unknown" + e.getMessage(), Toast.LENGTH_LONG).show();

                break;
        }
    }



}