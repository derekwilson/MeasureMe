package net.derekwilson.measureme.data.repository;

import net.derekwilson.measureme.model.Alarm;

public interface IAlarmRepository extends IRepository<Alarm> {
	Alarm updateWithMeasurement(Alarm item);
}
