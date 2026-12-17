package com.example.usgandroidapp;

import android.app.*; import android.content.*; import android.content.pm.ServiceInfo; import android.graphics.PixelFormat;
import android.hardware.display.DisplayManager; import android.hardware.display.VirtualDisplay; import android.media.Image; import android.media.ImageReader;
import android.media.projection.MediaProjection; import android.media.projection.MediaProjectionManager; import android.os.*; import android.util.DisplayMetrics; import android.util.Log;

/** Validation-only copy of the independent probe logic. It intentionally does not use production capture helpers. */
public final class ProbeLikeProjectionService extends Service {
    private static final String TAG="ProbeLikeProjection"; private MediaProjection projection; private VirtualDisplay display; private ImageReader reader; private Handler handler;
    private long frames,lastFrame; private boolean projectionActive,displayActive;
    @Override public void onCreate(){super.onCreate(); handler=new Handler(Looper.getMainLooper()); NotificationManager n=(NotificationManager)getSystemService(NOTIFICATION_SERVICE); n.createNotificationChannel(new NotificationChannel("probe_like","Probe Like",NotificationManager.IMPORTANCE_LOW));}
    @Override public int onStartCommand(Intent i,int flags,int id){
        startForeground(17,new Notification.Builder(this,"probe_like").setContentTitle("Probe-like diagnostic").setContentText("Capturing").setSmallIcon(android.R.drawable.ic_menu_camera).build(),ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION);
        int rc=i.getIntExtra("resultCode",0); Intent data=i.getParcelableExtra("data"); MediaProjectionManager m=(MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE); projection=m.getMediaProjection(rc,data); projectionActive=true;
        projection.registerCallback(new MediaProjection.Callback(){@Override public void onStop(){projectionActive=false; log("MEDIA_PROJECTION_ON_STOP");}},handler);
        DisplayMetrics dm=getResources().getDisplayMetrics(); int w=dm.widthPixels,h=dm.heightPixels,d=dm.densityDpi;
        reader=ImageReader.newInstance(w,h,PixelFormat.RGBA_8888,2); reader.setOnImageAvailableListener(r->{Image im=null;try{im=r.acquireLatestImage();if(im!=null){frames++;lastFrame=System.currentTimeMillis();}}finally{if(im!=null)im.close();}},handler);
        display=projection.createVirtualDisplay("ProbeLike",w,h,d,DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,reader.getSurface(),null,handler); displayActive=true; log("PROBE_LIKE_STARTED");
        handler.post(new Runnable(){public void run(){log("TELEMETRY");if(projectionActive)handler.postDelayed(this,1000);}}); return START_NOT_STICKY;
    }
    private void log(String e){Log.i(TAG,e+" wall="+System.currentTimeMillis()+" elapsed="+SystemClock.elapsedRealtime()+" pid="+android.os.Process.myPid()+" projectionActive="+projectionActive+" virtualDisplayActive="+displayActive+" framesReceived="+frames+" lastFrameTimestamp="+lastFrame);}
    @Override public void onDestroy(){if(display!=null)display.release();if(reader!=null)reader.close();if(projection!=null)projection.stop();projectionActive=false;displayActive=false;log("SERVICE_DESTROY");super.onDestroy();}
    @Override public IBinder onBind(Intent i){return null;}
}
