package net.derekwilson.measureme;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;

public class AlarmReceiver extends BroadcastReceiver {
	final Logger logger = LoggerFactory.getLogger(AlarmReceiver.class);
	 
    @Override
    public void onReceive(Context context, Intent intent) {
		logger.debug("AlarmReceiver onReceive");

		//long id = intent.getLongExtra("id", 0);
		String id = intent.getStringExtra("id");
        String msg = intent.getStringExtra("msg");

		logger.debug("AlarmReceiver onReceive {} {}", id, msg);
        
        // TODO: replace all this with an Intent/Activity that displays even if the phone is locked
        
        Notification n = new Notification(R.drawable.ic_launcher, msg, System.currentTimeMillis());
        PendingIntent pi = PendingIntent.getActivity(context, 0, new Intent(), 0);
         
        n.setLatestEventInfo(context, "Measure Me", msg, pi);
        // TODO check user preferences
        n.defaults |= Notification.DEFAULT_VIBRATE;
        //n.sound = Uri.parse(RemindMe.getRingtone());
        n.defaults |= Notification.DEFAULT_SOUND;       
        n.flags |= Notification.FLAG_AUTO_CANCEL;       
         
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        nm.notify(Integer.parseInt(id), n);
    }
 
}