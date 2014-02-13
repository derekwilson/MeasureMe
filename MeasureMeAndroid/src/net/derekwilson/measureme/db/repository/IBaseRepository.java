package net.derekwilson.measureme.db.repository;

public interface IBaseRepository {
	void open();
	void close();

	void executeInOpenContext(IRepositoryAction iRepositoryAction);
}

