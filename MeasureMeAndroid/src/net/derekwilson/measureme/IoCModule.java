package net.derekwilson.measureme;

import net.derekwilson.measureme.logging.ILoggerFactory;
import net.derekwilson.measureme.logging.SlfLoggerFactory;

import com.google.inject.Binder;
import com.google.inject.Module;

public class IoCModule implements Module {
    @Override
    public void configure(Binder binder) {
        binder.bind(ILoggerFactory.class).to(SlfLoggerFactory.class);
    }
}
