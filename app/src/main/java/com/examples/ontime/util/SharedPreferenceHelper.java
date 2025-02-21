package com.examples.ontime.util;

import android.content.Context;
import android.content.SharedPreferences;

public class SharedPreferenceHelper {


    private final static String PREF_FILE = "PREF";


    public static String  isStudentLoggedIn = "isStudentLoggedIn";
    public static String  isInstructorLoggedIn = "isInstructorLoggedIn";
    public static String  lastDataUpdate = "lastDataUpdate";


    public static String  studentName = "studentName";
    public static String  studentAcademicNo = "studentAcademicNo";
    public static String  studentID = "studentID";


    public static void setSharedPreferenceString(Context context, String key, String value){
        SharedPreferences settings = context.getSharedPreferences(PREF_FILE, 0);
        SharedPreferences.Editor editor = settings.edit();
        editor.putString(key, value);
        editor.apply();
    }


    public static void setSharedPreferenceInt(Context context, String key, int value){
        SharedPreferences settings = context.getSharedPreferences(PREF_FILE, 0);
        SharedPreferences.Editor editor = settings.edit();
        editor.putInt(key, value);
        editor.apply();
    }


    public  static void setSharedPreferenceBoolean(Context context, String key, boolean value){
        SharedPreferences settings = context.getSharedPreferences(PREF_FILE, 0);
        SharedPreferences.Editor editor = settings.edit();
        editor.putBoolean(key, value);
        editor.apply();
    }


    public static String getSharedPreferenceString(Context context, String key, String defValue){
        SharedPreferences settings = context.getSharedPreferences(PREF_FILE, 0);
        return settings.getString(key, defValue);
    }


    public static int getSharedPreferenceInt(Context context, String key, int defValue){
        SharedPreferences settings = context.getSharedPreferences(PREF_FILE, 0);
        return settings.getInt(key, defValue);
    }


    public static boolean getSharedPreferenceBoolean(Context context, String key, boolean defValue){
        SharedPreferences settings = context.getSharedPreferences(PREF_FILE, 0);
        return settings.getBoolean(key, defValue);
    }


    public static void logoutStudent(Context context){
        SharedPreferenceHelper.setSharedPreferenceString(context,SharedPreferenceHelper.studentName,null);
        SharedPreferenceHelper.setSharedPreferenceString(context,SharedPreferenceHelper.studentAcademicNo,null);
        SharedPreferenceHelper.setSharedPreferenceString(context,SharedPreferenceHelper.studentID, null);

        SharedPreferenceHelper.setSharedPreferenceBoolean(context,SharedPreferenceHelper.isStudentLoggedIn,false);
        SharedPreferenceHelper.setSharedPreferenceBoolean(context,SharedPreferenceHelper.isInstructorLoggedIn,false);
    }





}
