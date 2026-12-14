package com.soniyasajghor.hisab;

import android.app.Activity;
import android.os.Bundle;
import android.widget.*;
import android.graphics.Color;
import android.view.Gravity;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        TextView title = new TextView(this);
        title.setText("🌸 সোনিয়া সাজঘর অ্যান্ড বিউটি পার্লার 🌸");
        title.setTextSize(23);
        title.setTextColor(Color.MAGENTA);
        title.setGravity(Gravity.CENTER);

        setContentView(title);
    }
}
