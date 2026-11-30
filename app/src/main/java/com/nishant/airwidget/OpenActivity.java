package com.nishant.airwidget;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

/**
 * Lets another app on the phone open the purifier sheet with a normal activity intent (the sheet itself stays
 * unexported). Finishes immediately; all it does is start {@link ControlActivity}.
 */
public class OpenActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        startActivity(new Intent(this, ControlActivity.class));
        finish();
    }
}
