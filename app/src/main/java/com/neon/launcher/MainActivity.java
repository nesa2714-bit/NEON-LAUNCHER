package com.neon.launcher;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ApplicationInfo;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MainActivity extends Activity {
    private final int bg = Color.rgb(7, 13, 29);
    private final int panel = Color.rgb(17, 27, 52);
    private final int accent = Color.rgb(104, 119, 255);
    private LinearLayout root;
    private int page = 0;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        Window w = getWindow();
        w.setStatusBarColor(bg);
        w.setNavigationBarColor(Color.rgb(5, 9, 20));
        w.getDecorView().setSystemUiVisibility(0);
        showHome();
    }

    private GradientDrawable shape(int color, int stroke, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        if (stroke != 0) d.setStroke(dp(1), stroke);
        return d;
    }
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }
    private LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l;
    }
    private LinearLayout horizontal() {
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL); return l;
    }
    private void setup(String title) {
        root = vertical();
        root.setBackgroundColor(bg);
        root.setPadding(dp(20), dp(12), dp(20), dp(10));
        setContentView(root);
        TextView heading = text(title, 25, Color.WHITE, true);
        root.addView(heading);
        TextView sub = text("YOUR SPACE  •  NEON EXPERIENCE", 11, 0xff9ba8c8, true);
        sub.setPadding(0, dp(4), 0, dp(18));
        root.addView(sub);
    }
    private void showHome() {
        page = 0; setup("NEON  /  FUTURE HOME");
        TextView date = text("✦  YOUR SPACE  •  " + android.text.format.DateFormat.format("EEE, dd MMM", System.currentTimeMillis()), 13, 0xffaeb9d5, true);
        date.setGravity(Gravity.CENTER); root.addView(date);
        TextClock clock = new TextClock(this);
        clock.setFormat24Hour("HH:mm");
        clock.setTextSize(54); clock.setTextColor(Color.WHITE);
        clock.setGravity(Gravity.CENTER);
        clock.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, dp(105));
        cp.topMargin = dp(8); root.addView(clock, cp);

        EditText search = new EditText(this);
        search.setSingleLine(true); search.setTextSize(15);
        search.setHint("⌕  Search apps");
        search.setHintTextColor(0xffaab6d5); search.setTextColor(Color.WHITE);
        search.setPadding(dp(18), 0, dp(18), 0);
        search.setBackground(shape(panel, accent, dp(28)));
        root.addView(search, new LinearLayout.LayoutParams(-1, dp(48)));

        TextView swipe = text("SWIPE UP OR TAP APPS TO OPEN APP DRAWER", 11, 0xff9ba8c8, true);
        swipe.setGravity(Gravity.CENTER); swipe.setPadding(0, dp(17), 0, dp(12)); root.addView(swipe);

        LinearLayout quick = horizontal();
        quick.setGravity(Gravity.CENTER);
        addQuick(quick, "☎", "Phone");
        addQuick(quick, "◎", "Camera");
        addQuick(quick, "◉", "Chrome");
        addQuick(quick, "♫", "Music");
        LinearLayout.LayoutParams qp = new LinearLayout.LayoutParams(-1, dp(100));
        qp.topMargin = dp(10); root.addView(quick, qp);

        TextView section = text("YOUR NEON SPACE", 13, Color.WHITE, true);
        section.setPadding(dp(2), dp(15), 0, dp(10)); root.addView(section);

        LinearLayout tiles = horizontal();
        addTile(tiles, "✧", "WALLPAPERS", "Galaxy • Nature");
        addTile(tiles, "☾", "ISLAMIC", "Makkah • Madinah");
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-1, dp(112));
        root.addView(tiles, tp);

        View spacer = new View(this); root.addView(spacer, new LinearLayout.LayoutParams(1, 0, 1));

        LinearLayout nav = horizontal();
        nav.setGravity(Gravity.CENTER);
        nav.setPadding(0, dp(8), 0, dp(4));
        addNav(nav, "⌂\nHOME", () -> showHome(), true);
        addNav(nav, "▦\nAPPS", () -> showApps(""), false);
        addNav(nav, "✦\nTHEMES", () -> showThemes(), false);
        root.addView(nav, new LinearLayout.LayoutParams(-1, dp(62)));

        search.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s,int st,int c,int a) {}
            public void onTextChanged(CharSequence s,int st,int before,int count) {
                if (s.length() > 0) showApps(s.toString());
            }
            public void afterTextChanged(android.text.Editable e) {}
        });
        root.setOnTouchListener(new View.OnTouchListener() {
            float y;
            public boolean onTouch(View v, android.view.MotionEvent e) {
                if (e.getAction()==0) { y=e.getY(); return true; }
                if (e.getAction()==1 && y-e.getY()>dp(45)) { showApps(""); return true; }
                return true;
            }
        });
    }
    private void addQuick(LinearLayout row, String symbol, String name) {
        LinearLayout item = vertical(); item.setGravity(Gravity.CENTER);
        TextView icon = text(symbol, 28, Color.WHITE, true);
        icon.setGravity(Gravity.CENTER); icon.setBackground(shape(panel, 0xff394b80, dp(20)));
        item.addView(icon, new LinearLayout.LayoutParams(dp(54), dp(54)));
        TextView label = text(name, 11, 0xffcbd5ef, false); label.setGravity(Gravity.CENTER);
        label.setPadding(0, dp(5), 0, 0); item.addView(label);
        row.addView(item, new LinearLayout.LayoutParams(0, -1, 1));
    }
    private void addTile(LinearLayout row, String symbol, String title, String desc) {
        LinearLayout card = vertical(); card.setGravity(Gravity.CENTER);
        card.setBackground(shape(panel, 0xff344777, dp(18)));
        TextView ic = text(symbol, 24, 0xffb8c4ff, true); ic.setGravity(Gravity.CENTER); card.addView(ic);
        TextView t = text(title, 11, Color.WHITE, true); t.setGravity(Gravity.CENTER); t.setPadding(0, dp(4), 0, 0); card.addView(t);
        TextView d = text(desc, 9, 0xffaab6d5, false); d.setGravity(Gravity.CENTER); card.addView(d);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -1, 1); p.setMargins(dp(4),0,dp(4),0); row.addView(card,p);
    }
    private void addNav(LinearLayout row, String label, Runnable action, boolean selected) {
        TextView b = text(label, 11, selected ? Color.WHITE : 0xffaab6d5, true);
        b.setGravity(Gravity.CENTER); b.setBackground(shape(selected ? 0xff263966 : panel, 0xff394b80, dp(24)));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -1, 1); p.setMargins(dp(3),0,dp(3),0);
        row.addView(b,p); b.setOnClickListener(v -> action.run());
    }
    private void showApps(String filter) {
        page = 1; setup("APP MATRIX");
        EditText search = new EditText(this);
        search.setSingleLine(true); search.setText(filter); search.setHint("Search installed apps");
        search.setTextColor(Color.WHITE); search.setHintTextColor(0xffaab6d5);
        search.setBackground(shape(panel, accent, dp(24)));
        search.setPadding(dp(14),0,dp(14),0);
        root.addView(search, new LinearLayout.LayoutParams(-1, dp(44)));
        ScrollView scroll = new ScrollView(this);
        GridLayout grid = new GridLayout(this); grid.setColumnCount(4); grid.setPadding(0,dp(12),0,dp(10));
        List<ApplicationInfo> apps = new ArrayList<>();
        PackageManager pm = getPackageManager();
        for (ApplicationInfo ai : pm.getInstalledApplications(0)) {
            if (pm.getLaunchIntentForPackage(ai.packageName) != null) {
                String label = pm.getApplicationLabel(ai).toString();
                if (filter == null || filter.isEmpty() || label.toLowerCase().contains(filter.toLowerCase())) apps.add(ai);
            }
        }
        Collections.sort(apps, Comparator.comparing(a -> pm.getApplicationLabel(a).toString().toLowerCase()));
        for (ApplicationInfo ai : apps) {
            LinearLayout item = vertical(); item.setGravity(Gravity.CENTER);
            ImageView icon = new ImageView(this);
            try { icon.setImageDrawable(pm.getApplicationIcon(ai)); } catch(Exception ignored) {}
            LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(dp(45),dp(45)); ip.topMargin=dp(8);
            item.addView(icon,ip);
            TextView label = text(pm.getApplicationLabel(ai).toString(), 10, Color.WHITE, false);
            label.setGravity(Gravity.CENTER); label.setMaxLines(2); label.setPadding(dp(2),dp(4),dp(2),dp(8));
            item.addView(label);
            item.setOnClickListener(v -> {
                Intent launch = pm.getLaunchIntentForPackage(ai.packageName);
                if (launch != null) startActivity(launch);
            });
            grid.addView(item, new ViewGroup.LayoutParams(0, dp(88)));
            GridLayout.LayoutParams glp = (GridLayout.LayoutParams)item.getLayoutParams();
            glp.width = getResources().getDisplayMetrics().widthPixels / 4 - dp(10);
            item.setLayoutParams(glp);
        }
        scroll.addView(grid); root.addView(scroll, new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout nav = horizontal(); nav.setGravity(Gravity.CENTER);
        addNav(nav, "⌂\nHOME", () -> showHome(), false);
        addNav(nav, "▦\nAPPS", () -> showApps(""), true);
        addNav(nav, "✦\nTHEMES", () -> showThemes(), false);
        root.addView(nav, new LinearLayout.LayoutParams(-1,dp(58)));
        search.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s,int st,int c,int a) {}
            public void onTextChanged(CharSequence s,int st,int before,int count) { showApps(s.toString()); }
            public void afterTextChanged(android.text.Editable e) {}
        });
    }
    private void showThemes() {
        setup("NEON THEMES");
        String[] names = {"GALAXY / SPACE", "CYBERPUNK CITY", "ISLAMIC NATURE", "MAKKAH & MADINAH", "FIRE / LAVA"};
        for (String n : names) {
            TextView t = text("✦   " + n + "     ›", 15, Color.WHITE, true);
            t.setPadding(dp(18),dp(20),dp(12),dp(20)); t.setBackground(shape(panel,0xff344777,dp(16)));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,dp(66)); p.setMargins(0,dp(6),0,dp(6)); root.addView(t,p);
        }
        View space = new View(this); root.addView(space,new LinearLayout.LayoutParams(1,0,1));
        LinearLayout nav = horizontal(); addNav(nav,"⌂\nHOME",()->showHome(),false);
        addNav(nav,"▦\nAPPS",()->showApps(""),false); addNav(nav,"✦\nTHEMES",()->showThemes(),true);
        root.addView(nav,new LinearLayout.LayoutParams(-1,dp(58)));
    }
}
