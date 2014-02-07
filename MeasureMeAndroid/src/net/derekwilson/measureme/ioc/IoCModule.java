package net.derekwilson.measureme.ioc;

import net.derekwilson.measureme.db.repository.IRepository;
import net.derekwilson.measureme.db.repository.AlarmRepository;
import net.derekwilson.measureme.logging.ILoggerFactory;
import net.derekwilson.measureme.logging.SlfLoggerFactory;
import net.derekwilson.measureme.model.Alarm;

import com.google.inject.Binder;
import com.google.inject.Module;
import com.google.inject.TypeLiteral;

public class IoCModule implements Module {
    @Override
    public void configure(Binder binder) {

    	// singletons
    	binder.bind(ILoggerFactory.class).toInstance(new SlfLoggerFactory());

    	// reops
    	binder.bind(new TypeLiteral<IRepository<Alarm>>() {}).to(AlarmRepository.class);
    }
}
