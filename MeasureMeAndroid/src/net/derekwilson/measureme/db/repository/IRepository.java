package net.derekwilson.measureme.db.repository;

import java.util.List;

public interface IRepository<T> extends IBaseRepository {
	T create(T newItem);
	void delete(T newItem);
	List<T> getAll();
}

