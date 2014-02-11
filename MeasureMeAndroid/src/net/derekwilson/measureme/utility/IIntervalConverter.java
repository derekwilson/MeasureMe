package net.derekwilson.measureme.utility;

import net.derekwilson.measureme.model.Interval;

public interface IIntervalConverter {
	long ConvertToMilliseconds(Interval interval);
	Interval ConvertFromMiliseconds(long intervalInMilliseconds);
}
