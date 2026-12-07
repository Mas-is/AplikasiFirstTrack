package id.ismat.fittrack;
import android.app.*;import android.content.*;import android.hardware.*;import android.os.*;import android.content.pm.PackageManager;
public class TrackingService extends Service implements SensorEventListener {
 public static volatile boolean running=false;public static volatile String source="Tidak aktif";
 private SensorManager sm;private ActivityDb db;private Handler h=new Handler(Looper.getMainLooper());private boolean above=false;private float baseline=9.81f;private long lastStep=0,lastTick;private String day;private int pending=0;private PowerManager.WakeLock lock;
 private final Runnable tick=new Runnable(){public void run(){flush();if(running)h.postDelayed(this,1000);}};
 public IBinder onBind(Intent i){return null;}
 public int onStartCommand(Intent i,int flags,int id){if(i!=null&&"STOP".equals(i.getAction())){stopSelf();return START_NOT_STICKY;}if(running)return START_NOT_STICKY;
  db=new ActivityDb(this);day=ActivityDb.day(0);lastTick=SystemClock.elapsedRealtime();
  NotificationManager nm=getSystemService(NotificationManager.class);if(Build.VERSION.SDK_INT>=26)nm.createNotificationChannel(new NotificationChannel("tracking","Pelacakan aktivitas",NotificationManager.IMPORTANCE_LOW));
  PendingIntent open=PendingIntent.getActivity(this,31,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
  PendingIntent stop=PendingIntent.getService(this,32,new Intent(this,TrackingService.class).setAction("STOP"),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
  Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(this,"tracking"):new Notification.Builder(this);b.setSmallIcon(R.drawable.ic_walk).setContentTitle("FitTrack sedang aktif").setContentText("Sesi berjalan sedang direkam").setContentIntent(open).setOngoing(true).addAction(new Notification.Action.Builder(android.R.drawable.ic_media_pause,"Akhiri",stop).build());
  try{startForeground(31,b.build());}catch(RuntimeException e){stopSelf();return START_NOT_STICKY;}
  sm=getSystemService(SensorManager.class);Sensor sensor=sm.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR);boolean permitted=Build.VERSION.SDK_INT<29||checkSelfPermission(android.Manifest.permission.ACTIVITY_RECOGNITION)==PackageManager.PERMISSION_GRANTED;
  boolean ok=false;if(sensor!=null&&permitted){try{ok=sm.registerListener(this,sensor,SensorManager.SENSOR_DELAY_NORMAL);}catch(SecurityException ignored){}}source="Step Detector";
  if(!ok){sensor=sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);source="Accelerometer · estimasi";if(sensor!=null)ok=sm.registerListener(this,sensor,SensorManager.SENSOR_DELAY_GAME);}
  if(!ok){source="Sensor tidak tersedia";stopSelf();return START_NOT_STICKY;}
  lock=getSystemService(PowerManager.class).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"FitTrack:Walking");lock.acquire();running=true;h.postDelayed(tick,1000);return START_NOT_STICKY;
 }
 private void flush(){if(db==null)return;long now=SystemClock.elapsedRealtime();int sec=(int)((now-lastTick)/1000);String current=ActivityDb.day(0);android.content.SharedPreferences p=getSharedPreferences("profile",MODE_PRIVATE);if(pending>0||sec>0){db.add(day,pending,sec,p.getFloat("stride",0.70f),p.getFloat("weight",65f));pending=0;lastTick+=sec*1000L;}day=current;}
 public void onSensorChanged(SensorEvent e){if(!running)return;if(!ActivityDb.day(0).equals(day))flush();if(e.sensor.getType()==Sensor.TYPE_STEP_DETECTOR){pending++;return;}float x=e.values[0],y=e.values[1],z=e.values[2];float m=(float)Math.sqrt(x*x+y*y+z*z);baseline=.9f*baseline+.1f*m;float delta=m-baseline;long now=e.timestamp/1000000;if(delta>1.8f&&!above&&now-lastStep>350){pending++;lastStep=now;above=true;}if(delta<.5f)above=false;}
 public void onAccuracyChanged(Sensor s,int a){}
 public void onDestroy(){h.removeCallbacks(tick);if(sm!=null)sm.unregisterListener(this);if(running)flush();running=false;source="Tidak aktif";if(lock!=null&&lock.isHeld())lock.release();if(db!=null)db.close();stopForeground(true);super.onDestroy();}
}
