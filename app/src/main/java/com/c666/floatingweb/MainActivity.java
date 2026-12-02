package com.c666.floatingweb;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private static final int REQ_OVERLAY = 1001;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (24 * getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);
        
        TextView info = new TextView(this);
        info.setText("FloatingWeb\nButuh izin 'Display over other apps'.");
        info.setTextSize(16f);
        
        Button start = new Button(this);
        start.setText("MULAI FLOATING");
        start.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()));
                startActivityForResult(i, REQ_OVERLAY);
            } else {
                launchService();
            }
        });
        
        Button stop = new Button(this);
        stop.setText("HENTIKAN");
        stop.setOnClickListener(v -> stopService(new Intent(this, FloatingService.class)));
        
        root.addView(info);
        root.addView(start);
        root.addView(stop);
        setContentView(root);
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == REQ_OVERLAY && Settings.canDrawOverlays(this)) launchService();
    }

    private void launchService() {
        Intent i = new Intent(this, FloatingService.class);
        startForegroundService(i);
    }
}
