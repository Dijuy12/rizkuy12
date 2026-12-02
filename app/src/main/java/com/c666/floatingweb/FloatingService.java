package com.c666.floatingweb;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;

public class FloatingService extends Service {
    private static final String CH_ID = "floating_channel";
    private static final int NOTIF_ID = 42;
    private WindowManager wm;
    private WindowManager.LayoutParams lp;
    private LinearLayout container;
    private WebView webView;

    @Override
    public void onCreate() {
        super.onCreate();
        startForeground(NOTIF_ID, buildNotification());
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        showFloating();
    }

    private Notification buildNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(CH_ID, "FloatingWeb", NotificationManager.IMPORTANCE_LOW);
            NotificationManager nm = getSystemService(NotificationManager.class);
            nm.createNotificationChannel(ch);
        }
        return new Notification.Builder(this, CH_ID)
                .setContentTitle("FloatingWeb aktif")
                .setSmallIcon(android.R.drawable.ic_menu_view)
                .build();
    }

    private void showFloating() {
        int type = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        lp = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.START;
        lp.x = 100;
        lp.y = 200;

        container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setBackgroundColor(0xCC000000);

        View handle = new View(this);
        handle.setBackgroundColor(0xFF444444);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                (int) (24 * getResources().getDisplayMetrics().density));
        handle.setLayoutParams(hlp);
        handle.setOnTouchListener(new View.OnTouchListener() {
            float dx, dy;
            int x0, y0;
            @Override
            public boolean onTouch(View v, MotionEvent e) {
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        dx = e.getRawX(); dy = e.getRawY();
                        x0 = lp.x; y0 = lp.y;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        lp.x = x0 + (int) (e.getRawX() - dx);
                        lp.y = y0 + (int) (e.getRawY() - dy);
                        wm.updateViewLayout(container, lp);
                        return true;
                }
                return false;
            }
        });
        
        handle.setOnLongClickListener(v -> {
            stopSelf();
            return true;
        });

        int w = (int) (320 * getResources().getDisplayMetrics().density);
        int h = (int) (480 * getResources().getDisplayMetrics().density);
        webView = new WebView(this);
        webView.setLayoutParams(new LinearLayout.LayoutParams(w, h));
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        webView.setWebViewClient(new WebViewClient());
        webView.loadUrl("file:///android_asset/floating.html");

        container.addView(handle);
        container.addView(webView);

        wm.addView(container, lp);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (container != null && wm != null) wm.removeView(container);
        if (webView != null) webView.destroy();
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
}
