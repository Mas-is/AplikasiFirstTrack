package id.ismat.fittrack;
import android.content.*;
public class BootReceiver extends BroadcastReceiver{public void onReceive(Context c,Intent i){try(ActivityDb db=new ActivityDb(c)){int r=db.setting("reminder");if(r>=0)ReminderReceiver.schedule(c,r);}}}
