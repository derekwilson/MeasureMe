package net.derekwilson.measureme.data.interfaces;

import net.derekwilson.measureme.model.RecordedMeasurement;

public interface IRecordedMeasurementWriter {
	boolean Write(RecordedMeasurement data);
}
