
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

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        Window w = getWindow();
        w.setStatusBarColor(bg);
        w.setNavigationBarColor(Color.rgb(5, 9, 20));
        w.getDecorView().setSystemUiVisibility(0);

        showHome();
    }

    private int dp(float v) {
        return (int)(v * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable shape(int color, int stroke, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        if (stroke != 0) d.setStroke(dp(1), stroke);
        return d;
    }

    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private LinearLayout horizontal() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    private void setup(String title) {
        root = vertical();
        root.setBackgroundColor(bg);
        root.setPadding(dp(18), dp(16), dp(18), dp(10));
        root.setClipToPadding(false);
        setContentView(root);

        TextView heading = text(title, 23, Color.WHITE, true);
        heading.setGravity(Gravity.CENTER);
        root.addView(heading);

        TextView sub = text(
            "YOUR SPACE  •  NEON EXPERIENCE",
            11, 0xff9ba8c8, true
        );
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, dp(5), 0, dp(12));
        root.addView(sub);
    }

    private void showHome() {
        setup("NEON  /  FUTURE HOME");

        TextView date = text(
            "✦  YOUR SPACE  •  " +
            android.text.format.DateFormat.format(
                "EEE, dd MMM", System.currentTimeMillis()
            ),
            13, 0xffaeb9d5, true
        );
        date.setGravity(Gravity.CENTER);
        root.addView(date);

        TextClock clock = new TextClock(this);
        clock.setFormat24Hour("HH:mm");
        clock.setTextSize(52);
        clock.setTextColor(Color.WHITE);
        clock.setGravity(Gravity.CENTER);
        clock.setTypeface(Typeface.DEFAULT, Typeface.BOLD);

        LinearLayout.LayoutParams cp =
            new LinearLayout.LayoutParams(-1, dp(95));
        cp.topMargin = dp(5);
        root.addView(clock, cp);

        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setTextSize(15);
        search.setHint("⌕  Search apps");
        search.setHintTextColor(0xffaab6d5);
        search.setTextColor(Color.WHITE);
        search.setPadding(dp(16), 0, dp(16), 0);
        search.setBackground(shape(panel, accent, 28));

        root.addView(search,
            new LinearLayout.LayoutParams(-1, dp(46)));

        search.setFocusable(false);
        search.setOnClickListener(v -> showApps(""));

        TextView swipe = text(
            "TAP SEARCH OR APPS TO OPEN APP DRAWER",
            11, 0xff9ba8c8, true
        );
        swipe.setGravity(Gravity.CENTER);
        swipe.setPadding(0, dp(12), 0, dp(8));
        root.addView(swipe);

        TextView section = text(
            "QUICK ACCESS",
            13, Color.WHITE, true
        );
        section.setPadding(dp(2), dp(12), 0, dp(8));
        root.addView(section);

        LinearLayout quick = horizontal();
        quick.setGravity(Gravity.CENTER);

        addQuick(quick, "☎", "Phone");
        addQuick(quick, "◎", "Camera");
        addQuick(quick, "◉", "Chrome");
        addQuick(quick, "♫", "Music");

        root.addView(quick,
            new LinearLayout.LayoutParams(-1, dp(82)));

        TextView themeTitle = text(
            "EXPLORE YOUR SPACE",
            13, Color.WHITE, true
        );
        themeTitle.setPadding(dp(2), dp(15), 0, dp(9));
        root.addView(themeTitle);

        LinearLayout tiles = horizontal();
        addTile(tiles, "✧", "WALLPAPERS", "Galaxy • Nature");
        addTile(tiles, "☾", "ISLAMIC", "Makkah • Madinah");

        root.addView(tiles,
            new LinearLayout.LayoutParams(-1, dp(100)));

        View spacer = new View(this);
        root.addView(spacer,
            new LinearLayout.LayoutParams(1, 0, 1));

        addBottomNav(0);
    }

    private void addQuick(LinearLayout row, String symbol, String name) {
        LinearLayout item = vertical();
        item.setGravity(Gravity.CENTER);

        TextView icon = text(symbol, 25, Color.WHITE, true);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(shape(panel, 0xff394b80, 18));

        item.addView(icon,
            new LinearLayout.LayoutParams(dp(48), dp(48)));

        TextView label = text(name, 10, 0xffcbd5ef, false);
        label.setGravity(Gravity.CENTER);
        label.setPadding(0, dp(4), 0, 0);
        item.addView(label);

        row.addView(item,
            new LinearLayout.LayoutParams(0, -1, 1));
    }

    private void addTile(
        LinearLayout row, String symbol,
        String title, String desc
    ) {
        LinearLayout card = vertical();
        card.setGravity(Gravity.CENTER);
        card.setBackground(shape(panel, 0xff344777, 16));

        TextView ic = text(symbol, 23, 0xffb8c4ff, true);
        ic.setGravity(Gravity.CENTER);
        card.addView(ic);

        TextView t = text(title, 10, Color.WHITE, true);
        t.setGravity(Gravity.CENTER);
        card.addView(t);

        TextView d = text(desc, 9, 0xffaab6d5, false);
        d.setGravity(Gravity.CENTER);
        card.addView(d);

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(0, -1, 1);
        p.setMargins(dp(4), 0, dp(4), 0);
        row.addView(card, p);
    }

    private void addBottomNav(int selected) {
        LinearLayout nav = horizontal();
        nav.setGravity(Gravity.CENTER);
        nav.setPadding(0, dp(5), 0, dp(3));

        addNav(nav, "⌂\nHOME", () -> showHome(), selected == 0);
        addNav(nav, "▦\nAPPS", () -> showApps(""), selected == 1);
        addNav(nav, "✦\nTHEMES", () -> showThemes(), selected == 2);

        root.addView(nav,
            new LinearLayout.LayoutParams(-1, dp(58)));
    }

    private void addNav(
        LinearLayout row, String label,
        Runnable action, boolean selected
    ) {
        TextView b = text(
            label, 10,
            selected ? Color.WHITE : 0xffaab6d5,
            true
        );

        b.setGravity(Gravity.CENTER);
        b.setBackground(shape(
            selected ? 0xff263966 : panel,
            0xff394b80, 22
        ));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(0, -1, 1);
        p.setMargins(dp(3), 0, dp(3), 0);

        row.addView(b, p);
        b.setOnClickListener(v -> action.run());
    }

    private void showApps(String filter) {
        setup("APP MATRIX");

        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setText(filter);
        search.setHint("Search installed apps");
        search.setTextColor(Color.WHITE);
        search.setHintTextColor(0xffaab6d5);
        search.setBackground(shape(panel, accent, 22));
        search.setPadding(dp(14), 0, dp(14), 0);

        root.addView(search,
            new LinearLayout.LayoutParams(-1, dp(44)));

        ScrollView scroll = new ScrollView(this);
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(4);
        grid.setPadding(0, dp(8), 0, dp(8));

        PackageManager pm = getPackageManager();
        List<ApplicationInfo> apps = new ArrayList<>();

        for (ApplicationInfo ai : pm.getInstalledApplications(0)) {
            if (pm.getLaunchIntentForPackage(ai.packageName) != null) {
                String label = pm.getApplicationLabel(ai).toString();

                if (filter == null || filter.isEmpty()
                    || label.toLowerCase().contains(filter.toLowerCase())) {
                    apps.add(ai);
                }
            }
        }

        Collections.sort(apps,
            Comparator.comparing(a ->
                pm.getApplicationLabel(a).toString().toLowerCase()
            )
        );

        int cellWidth =
            getResources().getDisplayMetrics().widthPixels / 4
            - dp(10);

        for (ApplicationInfo ai : apps) {
            LinearLayout item = vertical();
            item.setGravity(Gravity.CENTER);

            ImageView icon = new ImageView(this);
            try {
                icon.setImageDrawable(pm.getApplicationIcon(ai));
            } catch (Exception ignored) {}

            LinearLayout.LayoutParams ip =
                new LinearLayout.LayoutParams(dp(44), dp(44));
            ip.topMargin = dp(7);
            item.addView(icon, ip);

            TextView label = text(
                pm.getApplicationLabel(ai).toString(),
                10, Color.WHITE, false
            );
            label.setGravity(Gravity.CENTER);
            label.setMaxLines(2);
            label.setPadding(dp(2), dp(4), dp(2), dp(7));
            item.addView(label);

            item.setOnClickListener(v -> {
                Intent launch =
                    pm.getLaunchIntentForPackage(ai.packageName);
                if (launch != null) startActivity(launch);
            });

            GridLayout.LayoutParams gp =
                new GridLayout.LayoutParams();
            gp.width = cellWidth;
            gp.height = dp(84);
            grid.addView(item, gp);
        }

        scroll.addView(grid);
        root.addView(scroll,
            new LinearLayout.LayoutParams(-1, 0, 1));

        addBottomNav(1);

        search.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(
                CharSequence s, int st, int c, int a
            ) {}

            public void onTextChanged(
                CharSequence s, int st, int before, int count
            ) {
                showApps(s.toString());
            }

            public void afterTextChanged(
                android.text.Editable e
            ) {}
        });
    }

    private void showThemes() {
        setup("NEON THEMES");

        String[] names = {
            "GALAXY / SPACE",
            "CYBERPUNK CITY",
            "ISLAMIC NATURE",
            "MAKKAH & MADINAH",
            "FIRE / LAVA"
        };

        for (String n : names) {
            TextView t = text(
                "✦   " + n + "     ›",
                14, Color.WHITE, true
            );

            t.setPadding(dp(16), dp(18), dp(12), dp(18));
            t.setBackground(shape(panel, 0xff344777, 16));

            LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-1, dp(60));
            p.setMargins(0, dp(5), 0, dp(5));
            root.addView(t, p);
        }

        View space = new View(this);
        root.addView(space,
            new LinearLayout.LayoutParams(1, 0, 1));

        addBottomNav(2);
    }
}
