package net.derekwilson.measureme;

import static org.junit.Assert.*;
import static org.hamcrest.CoreMatchers.*;
import net.derekwilson.measureme.activity.main.MainActivity;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidTestRunner.class)
public class ResourceValueTest {
	@Test
	public void appNameTest() {
		MainActivity activity = new MainActivity();
		String resourceValue = activity.getResources().getString(R.string.app_name);
		assertThat(resourceValue, is("MeasureMe"));
	}
}
