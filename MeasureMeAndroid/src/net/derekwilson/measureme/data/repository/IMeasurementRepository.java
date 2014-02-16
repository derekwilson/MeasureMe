package net.derekwilson.measureme.data.repository;

import net.derekwilson.measureme.model.Measurement;

public interface IMeasurementRepository extends IRepository<Measurement> {
	Measurement getById(long id, boolean getScale);
}

