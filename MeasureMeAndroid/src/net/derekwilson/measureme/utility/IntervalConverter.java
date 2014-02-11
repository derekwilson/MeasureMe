package net.derekwilson.measureme.utility;

import net.derekwilson.measureme.model.Interval;

public class IntervalConverter implements IIntervalConverter {

	public Interval ConvertFromMiliseconds(long intervalInMilliseconds) {
		int repeat = 0;
		int stride = Interval.STRIDE_MINUTES;
		if (intervalInMilliseconds < (1000 * 60) * 60) {
			// less than an hour
			// the repeat is in minutes
			repeat = Math.round(intervalInMilliseconds / (1000 * 60));
			stride = Interval.STRIDE_MINUTES;
		}
		else if (intervalInMilliseconds < ((1000 * 60) * 60) * 24) {
			// less than a day
			// the repeat is in hours
			repeat = Math.round(intervalInMilliseconds / ((1000 * 60) * 60));
			stride = Interval.STRIDE_HOUR;
		}
		else if (intervalInMilliseconds < (((1000 * 60) * 60) * 24) * 7) {
			// less than a week
			// the repeat is in days
			repeat = Math.round(intervalInMilliseconds / (((1000 * 60) * 60) * 24));
			stride = Interval.STRIDE_DAY;
		}
		else {
			// the repeat is in weeks
			repeat = Math.round(intervalInMilliseconds / ((((1000 * 60) * 60) * 24) * 7));
			stride = Interval.STRIDE_WEEK;
		}
		
		Interval interval  = new Interval();
		interval.setStride(stride);
		interval.setValue(repeat);
		return interval;
	}

	public long ConvertToMilliseconds(Interval interval) {
		int stride = 0;
		switch (interval.getStride()) {
			case Interval.STRIDE_MINUTES:	// minute
				stride = (1000 * 60);
				break;
			case Interval.STRIDE_HOUR:	// hour
				stride = (1000 * 60) * 60;
				break;
			case Interval.STRIDE_DAY:	// day
				stride = ((1000 * 60) * 60) * 24;
				break;
			case Interval.STRIDE_WEEK:	// week
				stride = (((1000 * 60) * 60) * 24) * 7;
				break;
			default:
				return -1;
		}

		return stride * interval.getValue();
	}
}
