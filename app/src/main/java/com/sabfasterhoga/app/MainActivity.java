package com.sabfasterhoga.app;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.Inet4Address;
import java.net.NetworkInterface;
import java.net.URL;
import java.util.Enumeration;

public class MainActivity extends AppCompatActivity {

    TextView tvConnType, tvSSID, tvLocalIP, tvPublicIP;
    Button btnTest, btnCopy, btnShare, btnReset;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvConnType = findViewById(R.id.tvConnType);
        tvSSID = findViewById(R.id.tvSSID);
        tvLocalIP = findViewById(R.id.tvLocalIP);
        tvPublicIP = findViewById(R.id.tvPublicIP);

        btnTest = findViewById(R.id.btnTest);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);

        btnTest.setOnClickListener(v -> loadNetworkInfo());
        btnCopy.setOnClickListener(v -> copyInfo());
        btnShare.setOnClickListener(v -> shareInfo());
        btnReset.setOnClickListener(v -> resetInfo());
    }

    // -------------------------- LOAD INFO --------------------------
    @SuppressLint({"MissingPermission", "HardwareIds"})
    private void loadNetworkInfo() {

        // Connection Type
        String conn = getConnectionType();
        tvConnType.setText("Connection: " + conn);

        // WiFi SSID
        if (conn.equals("WiFi")) {
            try {
                WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);
                WifiInfo wifiInfo = wifiManager.getConnectionInfo();
                String ssid = wifiInfo.getSSID().replace("\"", "");
                tvSSID.setText("WiFi Name: " + ssid);
            } catch (Exception e) {
                tvSSID.setText("WiFi Name: --");
            }
        } else {
            tvSSID.setText("WiFi Name: --");
        }

        // Local IP
        tvLocalIP.setText("Local IP: " + getLocalIP());

        // Public IP (background thread)
        new Thread(() -> {
            try {
                URL url = new URL("https://api.ipify.org");
                BufferedReader br = new BufferedReader(new InputStreamReader(url.openStream()));
                String publicIP = br.readLine();
                runOnUiThread(() ->
                        tvPublicIP.setText("Public IP: " + publicIP)
                );
            } catch (Exception e) {
                runOnUiThread(() ->
                        tvPublicIP.setText("Public IP: --")
                );
            }
        }).start();

        Toast.makeText(this, "Network info loaded", Toast.LENGTH_SHORT).show();
    }

    // -------------------------- GET CONNECTION TYPE --------------------------
    private String getConnectionType() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);

        if (cm == null) return "No Connection";

        NetworkInfo networkInfo = cm.getActiveNetworkInfo();
        if (networkInfo == null || !networkInfo.isConnected()) return "No Connection";

        if (networkInfo.getType() == ConnectivityManager.TYPE_WIFI)
            return "WiFi";
        else if (networkInfo.getType() == ConnectivityManager.TYPE_MOBILE)
            return "Mobile Data";

        return "Unknown";
    }

    // -------------------------- GET LOCAL IP --------------------------
    private String getLocalIP() {
        try {
            Enumeration<NetworkInterface> en = NetworkInterface.getNetworkInterfaces();
            while (en.hasMoreElements()) {
                NetworkInterface intf = en.nextElement();
                Enumeration<java.net.InetAddress> enumIpAddr = intf.getInetAddresses();

                while (enumIpAddr.hasMoreElements()) {
                    java.net.InetAddress addr = enumIpAddr.nextElement();
                    if (!addr.isLoopbackAddress() && addr instanceof Inet4Address) {
                        return addr.getHostAddress();
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return "--";
    }

    // -------------------------- COPY INFO --------------------------
    private void copyInfo() {
        String info = getFullInfo();

        ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Network Info", info);
        clipboard.setPrimaryClip(clip);

        Toast.makeText(this, "Copied to clipboard", Toast.LENGTH_SHORT).show();
    }

    // -------------------------- SHARE INFO --------------------------
    private void shareInfo() {
        String info = getFullInfo();

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, info);
        startActivity(Intent.createChooser(intent, "Share via"));

        Toast.makeText(this, "Opening share menu...", Toast.LENGTH_SHORT).show();
    }

    // -------------------------- RESET INFO --------------------------
    private void resetInfo() {

        tvConnType.setText("Connection: --");
        tvSSID.setText("WiFi Name: --");
        tvLocalIP.setText("Local IP: --");
        tvPublicIP.setText("Public IP: --");

        Toast.makeText(this, "Reset complete", Toast.LENGTH_SHORT).show();
    }

    // -------------------------- FORMAT ALL TEXT --------------------------
    private String getFullInfo() {
        return  tvConnType.getText().toString() + "\n" +
                tvSSID.getText().toString() + "\n" +
                tvLocalIP.getText().toString() + "\n" +
                tvPublicIP.getText().toString();
    }
}
