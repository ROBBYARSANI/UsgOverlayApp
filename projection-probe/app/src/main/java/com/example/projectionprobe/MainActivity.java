package com.example.projectionprobe;

import android.app.Activity;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final int REQUEST_CAPTURE = 7001;
    private TextView status;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(32,32,32,32);
        status = new TextView(this); status.setText("Projection probe siap");
        Button start = new Button(this); start.setText("START PROBE");
        Button stop = new Button(this); stop.setText("STOP PROBE");
        root.addView(status); root.addView(start); root.addView(stop); setContentView(root);
        start.setOnClickListener(v -> { MediaProjectionManager m=(MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE); startActivityForResult(m.createScreenCaptureIntent(), REQUEST_CAPTURE); });
        stop.setOnClickListener(v -> { stopService(new Intent(this, ProbeService.class)); status.setText("Probe stopped"); });
    }
    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request,result,data);
        if (request != REQUEST_CAPTURE || data == null) return;
        Class<?> service = "PROD_LIKE".equals(getIntent().getStringExtra("mode")) ? ProdLikeService.class : ProbeService.class;
        Intent i = new Intent(this, service).putExtra("resultCode", result).putExtra("data", data);
        if (android.os.Build.VERSION.SDK_INT >= 26) startForegroundService(i); else startService(i);
        status.setText("Probe running; inspect logcat telemetry");
    }
}
