package com.esptimer.app;

import android.app.Activity;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {

    private WebView web;
    private ConnectivityManager cm;
    private ConnectivityManager.NetworkCallback wifiCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        web = new WebView(this);
        setContentView(web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowFileAccessFromFileURLs(true);
        s.setAllowUniversalAccessFromFileURLs(true);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        web.setWebViewClient(new WebViewClient());
        web.setWebChromeClient(new WebChromeClient());   // confirm()/alert() dialog dikhane ke liye
        web.addJavascriptInterface(new Bridge(), "Android");

        // ESP ke WiFi me internet nahi hota, isliye Android requests ko mobile data
        // par bhej sakta hai. Yeh app ko WiFi network se jod deta hai.
        bindToWifi();

        web.loadUrl("file:///android_asset/index.html");
    }

    // Page ke JavaScript ko WiFi signal (dBm) batane ke liye
    public class Bridge {
        @JavascriptInterface
        public int rssi() {
            try {
                WifiManager wm = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
                if (wm == null) return 0;
                WifiInfo info = wm.getConnectionInfo();
                if (info == null) return 0;
                int r = info.getRssi();
                return (r <= -127 || r >= 0) ? 0 : r;
            } catch (Exception e) {
                return 0;
            }
        }
    }

    // ESP ke WiFi ("ESP-Timer") me internet nahi hota. Tab Android requests ko mobile data
    // par bhej deta hai. Isliye: bina internet wale WiFi par ho to app ko usi WiFi se jodo,
    // internet wale WiFi / mobile data par Android ko khud chunne do (Firebase ke liye).
    private Network boundNet = null;

    private void bindToWifi() {
        cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return;

        NetworkRequest request = new NetworkRequest.Builder()
                .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                .removeCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build();

        wifiCallback = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onCapabilitiesChanged(Network network, NetworkCapabilities caps) {
                boolean hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
                if (!hasInternet) {
                    cm.bindProcessToNetwork(network);
                    boundNet = network;
                } else if (network.equals(boundNet)) {
                    cm.bindProcessToNetwork(null);
                    boundNet = null;
                }
            }

            @Override
            public void onLost(Network network) {
                if (network.equals(boundNet)) {
                    cm.bindProcessToNetwork(null);
                    boundNet = null;
                }
            }
        };

        try {
            cm.registerNetworkCallback(request, wifiCallback);
        } catch (Exception ignored) {
        }
    }

    @Override
    public void onBackPressed() {
        if (web != null && web.canGoBack()) {
            web.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (cm != null && wifiCallback != null) {
            try {
                cm.unregisterNetworkCallback(wifiCallback);
            } catch (Exception ignored) {
            }
            cm.bindProcessToNetwork(null);
        }
        if (web != null) web.destroy();
        super.onDestroy();
    }
}
