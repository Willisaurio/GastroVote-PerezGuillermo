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
    public static final String MADE_REVIEW_KEY = "rev_made";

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
}
