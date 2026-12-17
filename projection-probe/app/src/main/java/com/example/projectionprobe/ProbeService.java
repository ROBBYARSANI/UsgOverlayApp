package com.example.projectionprobe;

import android.app.*; import android.content.*; import android.content.pm.ServiceInfo; import android.graphics.PixelFormat;
import android.hardware.display.DisplayManager; import android.hardware.display.VirtualDisplay; import android.media.Image; import android.media.ImageReader;
import android.media.projection.MediaProjection; import android.media.projection.MediaProjectionManager; import android.os.*; import android.util.DisplayMetrics; import android.util.Log;

public class ProbeService extends Service {
    private static final String TAG="ProjectionProbe"; private MediaProjection projection; private VirtualDisplay display; private ImageReader reader;
    private Handler handler; private long frames; private long lastFrame; private boolean projectionActive, displayActive;
    @Override public void onCreate(){ super.onCreate(); handler=new Handler(Looper.getMainLooper()); createChannel(); }
    private void createChannel(){ NotificationManager n=(NotificationManager)getSystemService(NOTIFICATION_SERVICE); n.createNotificationChannel(new NotificationChannel("probe","Projection Probe",NotificationManager.IMPORTANCE_LOW)); }
    @Override public int onStartCommand(Intent intent,int flags,int id){
        startForeground(1,new Notification.Builder(this,"probe").setContentTitle("Projection Probe").setContentText("Capturing diagnostic frames").setSmallIcon(android.R.drawable.ic_menu_camera).build(),ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION);
        int result=intent.getIntExtra("resultCode",0); Intent data=intent.getParcelableExtra("data");
        MediaProjectionManager m=(MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE); projection=m.getMediaProjection(result,data); projectionActive=true;
        projection.registerCallback(new MediaProjection.Callback(){@Override public void onStop(){ projectionActive=false; log("MEDIA_PROJECTION_ON_STOP"); }},handler);
        DisplayMetrics dm=getResources().getDisplayMetrics(); int w=dm.widthPixels,h=dm.heightPixels,d=dm.densityDpi;
        reader=ImageReader.newInstance(w,h,PixelFormat.RGBA_8888,2); reader.setOnImageAvailableListener(r->{ Image im=null; try{im=r.acquireLatestImage(); if(im!=null){frames++;lastFrame=System.currentTimeMillis();}}finally{if(im!=null)im.close();}},handler);
        display=projection.createVirtualDisplay("ProjectionProbe",w,h,d,DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,reader.getSurface(),null,handler); displayActive=true; log("PROBE_STARTED");
        handler.post(new Runnable(){public void run(){ log("TELEMETRY"); if(projectionActive) handler.postDelayed(this,1000); }}); return START_STICKY;
    }
    private void log(String event){ Log.i(TAG,event+" wall="+System.currentTimeMillis()+" elapsed="+SystemClock.elapsedRealtime()+" pid="+android.os.Process.myPid()+" serviceState="+(projectionActive?"RUNNING":"STOPPED")+" projectionActive="+projectionActive+" virtualDisplayActive="+displayActive+" framesReceived="+frames+" lastFrameTimestamp="+lastFrame); }
    @Override public void onDestroy(){ if(display!=null){display.release();display=null;} displayActive=false; if(reader!=null){reader.close();reader=null;} if(projection!=null){projection.stop();projection=null;} projectionActive=false; log("SERVICE_DESTROY"); super.onDestroy(); }
    @Override public android.os.IBinder onBind(Intent i){return null;}
}
