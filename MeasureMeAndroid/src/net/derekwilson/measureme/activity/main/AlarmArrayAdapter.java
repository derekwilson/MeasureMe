package net.derekwilson.measureme.activity.main;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.List;

import com.google.inject.Inject;

import net.derekwilson.measureme.R;
import net.derekwilson.measureme.model.Alarm;
import net.derekwilson.measureme.model.Interval;
import net.derekwilson.measureme.utility.IIntervalConverter;
import net.derekwilson.measureme.utility.IntervalConverter;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

public class AlarmArrayAdapter extends ArrayAdapter<Alarm> {
	private final Context context;
	private final List<Alarm> values;

	private IIntervalConverter intervalConverter;
	  
	@Inject
	public AlarmArrayAdapter(Context context, List<Alarm> alarms) {
		super(context, R.layout.list_item_alarm, alarms);
		this.context = context;
		this.values = alarms;
	}

	@Override
	public View getView(int position, View convertView, ViewGroup parent) {
		// TODO need to get injected constructor to work properly so I can inject this
		intervalConverter = new IntervalConverter();
		
		LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
		View rowView = inflater.inflate(R.layout.list_item_alarm, parent, false);

		Alarm thisAlarm = values.get(position);
		Interval interval = intervalConverter.ConvertFromMiliseconds(thisAlarm.getInterval());
		
		TextView label = (TextView) rowView.findViewById(R.id.alarm_row_label);
		label.setText("Every " + interval.getValue() + " " + interval.getStrideText(this.context.getResources()) +
					" measure " + thisAlarm.getMeasurements().get(0).getName()
				);
		//label.setText(thisAlarm.toString());

		DateFormat date_format = SimpleDateFormat.getDateInstance();
		String txtStartDate = date_format.format(thisAlarm.getStartTime().getTime());

		DateFormat time_format = SimpleDateFormat.getTimeInstance();
		String txtStartTime = time_format.format(thisAlarm.getStartTime().getTime());

		TextView status = (TextView) rowView.findViewById(R.id.alarm_row_status);
		status.setText("Starting " + txtStartDate + " " + txtStartTime);
		//status.setText(thisAlarm.getActive() ? "active" : "off");
		
		return rowView;
	}
}
