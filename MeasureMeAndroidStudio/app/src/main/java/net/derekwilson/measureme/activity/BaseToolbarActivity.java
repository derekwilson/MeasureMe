package net.derekwilson.measureme.activity;

import android.os.Bundle;
import android.support.v7.app.ActionBarActivity;
import android.support.v7.widget.Toolbar;

import net.derekwilson.measureme.R;

/**
 * Created by derek on 30/12/2014.
 */
public abstract class BaseToolbarActivity extends ActionBarActivity {

	private Toolbar toolbar;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(getLayoutResource());
		toolbar = (Toolbar) findViewById(R.id.toolbar);
		if (toolbar != null) {
			setSupportActionBar(toolbar);
			getSupportActionBar().setDisplayHomeAsUpEnabled(toolbarBackButtonNeeded);
		}
	}

	protected abstract int getLayoutResource();

	protected boolean toolbarBackButtonNeeded = false;

	protected void setActionBarIcon(int iconRes) {
		toolbar.setNavigationIcon(iconRes);
	}

}
