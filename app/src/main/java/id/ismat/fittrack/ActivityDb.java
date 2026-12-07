package id.ismat.fittrack;
import android.content.*;import android.database.Cursor;import android.database.sqlite.*;import java.text.SimpleDateFormat;import java.util.*;
public class ActivityDb extends SQLiteOpenHelper {
 public ActivityDb(Context c){super(c,"fittrack.db",null,2);}
 public void onCreate(SQLiteDatabase d){d.execSQL("CREATE TABLE activity(day TEXT PRIMARY KEY, steps INTEGER NOT NULL, goal INTEGER NOT NULL, seconds INTEGER NOT NULL DEFAULT 0, meters REAL NOT NULL DEFAULT 0, kcal REAL NOT NULL DEFAULT 0)");d.execSQL("CREATE TABLE settings(id INTEGER PRIMARY KEY, goal INTEGER NOT NULL, reminder INTEGER NOT NULL)");d.execSQL("INSERT INTO settings VALUES(1,8000,-1)");}
 public void onUpgrade(SQLiteDatabase d,int a,int b){if(a<2){d.execSQL("ALTER TABLE activity ADD COLUMN seconds INTEGER NOT NULL DEFAULT 0");d.execSQL("ALTER TABLE activity ADD COLUMN meters REAL NOT NULL DEFAULT 0");d.execSQL("ALTER TABLE activity ADD COLUMN kcal REAL NOT NULL DEFAULT 0");}}
 public static String day(int offset){Calendar c=Calendar.getInstance();c.add(Calendar.DATE,offset);return new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(c.getTime());}
 public int setting(String k){if(!k.equals("goal")&&!k.equals("reminder"))throw new IllegalArgumentException();try(Cursor c=getReadableDatabase().rawQuery("SELECT "+k+" FROM settings WHERE id=1",null)){return c.moveToFirst()?c.getInt(0):0;}}
 public void setting(String k,int n){ContentValues v=new ContentValues();v.put(k,n);getWritableDatabase().update("settings",v,"id=1",null);}
 public double[] data(String day){try(Cursor c=getReadableDatabase().rawQuery("SELECT steps,goal,seconds,meters,kcal FROM activity WHERE day=?",new String[]{day})){if(c.moveToFirst())return new double[]{c.getInt(0),c.getInt(1),c.getLong(2),c.getDouble(3),c.getDouble(4)};}return new double[]{0,setting("goal"),0,0,0};}
 public void add(String day,int steps,int seconds,float stride,float weight){SQLiteDatabase d=getWritableDatabase();d.beginTransaction();try{d.execSQL("INSERT OR IGNORE INTO activity(day,steps,goal) VALUES(?,0,?)",new Object[]{day,setting("goal")});double meters=steps*stride;d.execSQL("UPDATE activity SET steps=steps+?, seconds=seconds+?, meters=meters+?, kcal=kcal+?, goal=? WHERE day=?",new Object[]{steps,seconds,meters,meters/1000.0*weight*0.5,setting("goal"),day});d.setTransactionSuccessful();}finally{d.endTransaction();}}
 public void reset(){getWritableDatabase().delete("activity","day=?",new String[]{day(0)});}
 public Cursor history(){return getReadableDatabase().rawQuery("SELECT day,steps,goal,seconds,meters,kcal FROM activity ORDER BY day DESC",null);}
}
