package net.derekwilson.measureme.ioc;


import javax.inject.Singleton;

import net.derekwilson.measureme.MainActivity;
import net.derekwilson.measureme.MeasureMe;
import net.derekwilson.measureme.logging.ILoggerFactory;
import net.derekwilson.measureme.logging.SlfLoggerFactory;

import org.slf4j.LoggerFactory;

import dagger.Module;
import dagger.Provides;

@Module(injects = MainActivity.class)
public class IoCModule {
  @Provides @Singleton ILoggerFactory provideLogger() {
	  return new SlfLoggerFactory();
  }
}

