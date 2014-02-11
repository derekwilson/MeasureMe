package net.derekwilson.measureme.model;

import net.derekwilson.measureme.R;
import android.content.res.Resources;

public class Interval {
	// make these match up with the string array resource
	public final static int STRIDE_MINUTES = 0;
	public final static int STRIDE_HOUR = 1;
	public final static int STRIDE_DAY = 2;
	public final static int STRIDE_WEEK = 3;
	
	private int value;
	private int stride;

	public Interval() {
	}
	
	public int getValue() {
		return value;
	}

	public void setValue(int value) {
		this.value = value;
	}

	public int getStride() {
		return stride;
	}

	public String getStrideText(Resources resources) {
		String text = resources.getStringArray(R.array.repeat_stride_array)[stride];
		if (value > 1) {
			// if it turns out we cannot pluralise like this we will need two arrays
			return text + "s";
		}
		return text;
	}

	public void setStride(int stride) {
		this.stride = stride;
	}

}
