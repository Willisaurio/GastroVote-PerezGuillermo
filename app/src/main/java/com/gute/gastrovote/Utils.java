package com.gute.gastrovote;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.widget.Toast;

public class Utils {

    public static final String PROGRESS_KEY = "progress";
    public static final String BAR_NUMBER_KEY = "bar_number";
    public static final String BAR_KEY = "bar";
    public static final String REVIEW_KEY = "review";
    public static final int ACH_ID_FIRST_REVIEW = 0;
    public static final int ACH_ID_REVIEW_3_BARS = 1;
    public static final int ACH_ID_3_FAV_BARS = 2;
    public static final int ACH_ID_ROUTE_COMPLETED = 3;
    public static final int ACH_ID_REGULAR_CLIENT = 4;
    public static final int ACH_ID_RESEARCHER = 5;












    public static void sayLong(Context c, String s){
        Toast.makeText(c, s, Toast.LENGTH_LONG).show();
    }
    public static void sayShort(Context c,String s){
        Toast.makeText(c, s, Toast.LENGTH_SHORT).show();
    }

    public static boolean isOnline(Context context) {
        if (context == null) return false;
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm != null) {
            Network network = cm.getActiveNetwork();
            if (network != null) {
                NetworkCapabilities capabilities = cm.getNetworkCapabilities(network);
                if (capabilities != null && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                    return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                           capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                           capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET);
                }
            }
        }
        return false;
    }


    // inherited from last project
    public static String formatDateSQLtoEU(String date) {
        if (date==null || date.matches("\\d{2}/\\d{2}/\\d{4}")) {return date;}
        return formatDate(date, "-", "/");
    }

    public static String formatDateEUtoSQL(String date) {
        if (date==null || date.matches("\\d{4}-\\d{2}-\\d{2}")) {return date;}
        return formatDate(date, "/", "-");
    }

    private static String formatDate(String date, String from, String to) {
        String[] fields = date.split(from);
        if(fields[1].length()<2) {fields[1]="0"+fields[1];}
        if(fields[0].length()<2) {fields[0]="0"+fields[0];}
        return fields[2]+to+fields[1]+to+fields[0];
    }
}
