package net.derekwilson.measureme.model.alarm;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;

import java.util.Calendar;

import net.derekwilson.measureme.AndroidTestRunner;
import net.derekwilson.measureme.model.Alarm;
import net.derekwilson.measureme.model.Interval;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidTestRunner.class)
public class NextTriggerTests extends BaseAlarmTester {
	@Test
	public void Next_Trigger_After_1_Day() {
		Alarm alarm = GetSUT();
		assertThat(alarm.getNextTriggerTimeFormatted(GetNow()), is("Fri 18 Apr at 20:00"));		
	}

	@Test
	public void Next_Trigger_After_1_Hour() {
		Alarm alarm = GetSUT();
		alarm.setInterval(new Interval(1,Interval.STRIDE_HOUR));
		assertThat(alarm.getNextTriggerTimeFormatted(GetNow()), is("Thu 17 Apr at 21:00"));		
	}
}

