package com.babur.keyboard;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.Context;
import android.view.View;
import android.view.Gravity;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private int dp(float value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER);
        page.setPadding(dp(24), dp(24), dp(24), dp(24));
        page.setBackgroundColor(0xFFE7EFEB);

        TextView title = new TextView(this);
        title.setText("Babur Pashto Keyboard");
        title.setTextSize(25);
        title.setTextColor(0xFF0C774F);
        title.setGravity(Gravity.CENTER);
        page.addView(title, new LinearLayout.LayoutParams(-1, dp(64)));

        TextView info = new TextView(this);
        info.setText("د کیبورډ د فعالولو او انتخاب لپاره لاندې تڼۍ وکاروئ.");
        info.setTextSize(17);
        info.setTextColor(0xFF26332D);
        info.setGravity(Gravity.CENTER);
        page.addView(info, new LinearLayout.LayoutParams(-1, dp(76)));

        Button enable = new Button(this);
        enable.setText("۱ ـ کیبورډ فعالول (Enable)");
        enable.setAllCaps(false);
        enable.setOnClickListener(v -> startActivity(new Intent("android.settings.INPUT_METHOD_SETTINGS")));
        page.addView(enable, new LinearLayout.LayoutParams(-1, dp(56)));

        Button choose = new Button(this);
        choose.setText("۲ ـ Babur Keyboard انتخابول");
        choose.setAllCaps(false);
        choose.setOnClickListener(v -> {
            InputMethodManager imm = (InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.showInputMethodPicker();
        });
        LinearLayout.LayoutParams chooseParams = new LinearLayout.LayoutParams(-1, dp(56));
        chooseParams.topMargin = dp(12);
        page.addView(choose, chooseParams);

        TextView note = new TextView(this);
        note.setText("لومړی کیبورډ په Settings کې فعال کړئ، بیا یې د کیبورډ له لېست څخه انتخاب کړئ.\n\nDeveloper: Ayoub Khan Babur");
        note.setTextSize(14);
        note.setTextColor(0xFF45534C);
        note.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(-1, dp(100));
        noteParams.topMargin = dp(18);
        page.addView(note, noteParams);

        setContentView(page);
    }
}
