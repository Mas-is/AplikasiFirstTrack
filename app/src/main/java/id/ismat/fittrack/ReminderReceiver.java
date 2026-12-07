package id.ismat.fittrack;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.Build;
public class ReminderReceiver extends BroadcastReceiver {
    public static PendingIntent alarm(Context c){return PendingIntent.getBroadcast(c,13,new Intent(c,ReminderReceiver.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);}
    public static void schedule(Context c,int minute){java.util.Calendar t=java.util.Calendar.getInstance();t.set(java.util.Calendar.HOUR_OF_DAY,minute/60);t.set(java.util.Calendar.MINUTE,minute%60);t.set(java.util.Calendar.SECOND,0);t.set(java.util.Calendar.MILLISECOND,0);if(t.getTimeInMillis()<=System.currentTimeMillis())t.add(java.util.Calendar.DATE,1);c.getSystemService(AlarmManager.class).setInexactRepeating(AlarmManager.RTC_WAKEUP,t.getTimeInMillis(),AlarmManager.INTERVAL_DAY,alarm(c));}
    static final String CHANNEL="exercise_reminder";
    public static void channel(Context c){if(Build.VERSION.SDK_INT>=26){NotificationChannel ch=new NotificationChannel(CHANNEL,"Pengingat olahraga",NotificationManager.IMPORTANCE_HIGH);c.getSystemService(NotificationManager.class).createNotificationChannel(ch);}}
    @Override public void onReceive(Context c,Intent i){channel(c);if(Build.VERSION.SDK_INT>=33&&c.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)return;
        Intent open=new Intent(c,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent click=PendingIntent.getActivity(c,1,open,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
        Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(c,CHANNEL):new Notification.Builder(c);
        b.setSmallIcon(R.drawable.ic_walk).setContentTitle("Waktunya berolahraga!").setContentText("Ayo bergerak dan capai target langkah harianmu.").setContentIntent(click).setAutoCancel(true).setPriority(Notification.PRIORITY_HIGH);
        c.getSystemService(NotificationManager.class).notify(13,b.build());
    }
}
