package com.examples.ontime.util;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 *  on 1/19/2025.
 */
public class CommonMethods {



    public static String getDateWithTime() {
        SimpleDateFormat dateFormat = new SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss", Locale.ENGLISH);
        Date date = new Date();
        return dateFormat.format(date);
    }

    public  static String getDeviceDateSQL() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH);
        Date date = new Date();
        return dateFormat.format(date);
    }
    public  static String getDeviceDateAsNumbers() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd", Locale.ENGLISH);
        Date date = new Date();
        return dateFormat.format(date);
    }


    public  static String getCurrentDayName() {
        Calendar calendar = Calendar.getInstance();
        // Create a SimpleDateFormat object to format the date
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE", Locale.getDefault());

        // Format the date to get the day of the week
        return sdf.format(calendar.getTime());
    }

    public  static String getCurrentDayNameShort() {
        LocalDate today = null;
        String dayOfWeekShortcut = "";
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            today = LocalDate.now();
            dayOfWeekShortcut = today.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
        }
        return dayOfWeekShortcut.toUpperCase();
    }


//    String dateString = "2024-01-01";

    public  static String getDayNameForDate(String dateString) {
        if (dateString==null|| dateString.isEmpty())
            return "";

        LocalDate specificDate = null; // January 1, 2024

        // Define a date formatter to parse the string
        DateTimeFormatter formatter = null;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        }

        // Parse the string to a LocalDate object
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            specificDate = LocalDate.parse(dateString, formatter);
        }


        // Get the day of the week as a string
        String dayOfWeek = null;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            dayOfWeek = specificDate.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.getDefault());
        }


        return dayOfWeek;
    }






}
