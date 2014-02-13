package net.derekwilson.measureme.data.repository;


public interface IBaseRepository {
	void open();
	void close();

	void executeInOpenContext(IRepositoryAction iRepositoryAction);
}

