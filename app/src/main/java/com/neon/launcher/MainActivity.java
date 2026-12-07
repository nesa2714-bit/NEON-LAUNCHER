
package com.neon.launcher;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateInterpolator;
import android.widget.*;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {

    private FrameLayout root;
    private FrameLayout page;
    private int currentPage = 0;
    private int themeIndex = 0;
    private float downX;

    private final int[] backgrounds = {
        Color.rgb(7, 13, 35),
        Color.rgb(25, 10, 45),
        Color.rgb(35, 12, 8),
        Color.rgb(9, 35, 28),
        Color.rgb(15, 25, 55)
    };

    private final String[] themes = {
        "Galaxy Space",
        "Cyberpunk City",
        "Fire & Lava",
        "Islamic Nature",
        "Makkah & Madinah"
    };

    private final ArrayList<ResolveInfo> apps = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(Color.rgb(7, 13, 35));
        getWindow().setNavigationBarColor(Color.rgb(7, 13, 35));

        root = new FrameLayout(this);
        root.setBackgroundColor(backgrounds[themeIndex]);

        page = new FrameLayout(this);
        root.addView(page, new FrameLayout.LayoutParams(
            -1, -1
        ));

        loadApps();
        showPage(0);

        setContentView(root);
    }

    private int dp(float value) {
        return (int)(value * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private void loadApps() {
        apps.clear();

        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);

        PackageManager pm = getPackageManager();
        List<ResolveInfo> list = pm.queryIntentActivities(intent, 0);

        for (ResolveInfo info : list) {
            if (!info.activityInfo.packageName.equals(getPackageName())) {
                apps.add(info);
            }
        }
    }

    private void showPage(int index) {
        currentPage = Math.max(0, Math.min(2, index));
        page.removeAllViews();

        if (currentPage == 0) {
            buildHome();
        } else if (currentPage == 1) {
            buildApps();
        } else {
            buildThemes();
        }

        page.setRotationY(0);
        root.setBackgroundColor(backgrounds[themeIndex]);
    }


private FrameLayout createPage(int index) {
    FrameLayout previous = page;
    FrameLayout nextPage = new FrameLayout(this);
    page = nextPage;

    int savedPage = currentPage;
    currentPage = index;

    if (index == 0) {
        buildHome();
    } else if (index == 1) {
        buildApps();
    } else {
        buildThemes();
    }

    currentPage = savedPage;
    page = previous;

    return nextPage;
}

private void changePage(int next) {
    if (next < 0 || next > 2 || next == currentPage) {
        return;
    }

    final boolean forward = next > currentPage;
    final int target = next;

    final FrameLayout outgoing = page;
    final FrameLayout incoming = createPage(target);

    float density = getResources().getDisplayMetrics().density;
    float width = Math.max(1, root.getWidth());
    float camera = 12000 * density;

    incoming.setBackgroundColor(backgrounds[themeIndex]);
    incoming.setCameraDistance(camera);
    incoming.setPivotY(root.getHeight() / 2f);
    incoming.setPivotX(forward ? 0f : width);
    incoming.setRotationY(forward ? 90f : -90f);

    outgoing.setCameraDistance(camera);
    outgoing.setPivotY(root.getHeight() / 2f);
    outgoing.setPivotX(forward ? width : 0f);

    root.addView(incoming,
        new FrameLayout.LayoutParams(-1, -1));

    outgoing.animate()
        .rotationY(forward ? -90f : 90f)
        .setDuration(420)
        .setInterpolator(
            new android.view.animation.AccelerateDecelerateInterpolator()
        )
        .start();

    incoming.animate()
        .rotationY(0f)
        .setDuration(420)
        .setInterpolator(
            new android.view.animation.AccelerateDecelerateInterpolator()
        )
        .withEndAction(() -> {
            root.removeView(outgoing);
            page = incoming;
            currentPage = target;
            page.setRotationY(0f);
            root.setBackgroundColor(backgrounds[themeIndex]);
        })
        .start();
}


    private LinearLayout vertical() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);
        return layout;
    }

    private void buildHome() {
        LinearLayout main = vertical();
        main.setPadding(dp(18), dp(25), dp(18), dp(12));

        TextView heading = text("NEON  /  FUTURE HOME", 25, Color.WHITE);
        heading.setTypeface(null, Typeface.BOLD);
        main.addView(heading);

        String date = new SimpleDateFormat(
            "EEE, dd MMMM", Locale.getDefault()
        ).format(new Date());

        TextView dateText = text(
            "✦  YOUR SPACE  •  " + date, 14, 0xFFB7C6E8
        );
        LinearLayout.LayoutParams dateParams =
            new LinearLayout.LayoutParams(-1, dp(42));
        main.addView(dateText, dateParams);

        String time = new SimpleDateFormat(
            "HH:mm", Locale.getDefault()
        ).format(new Date());

        TextView clock = text(time, 64, Color.WHITE);
        clock.setTypeface(null, Typeface.BOLD);
        main.addView(clock, new LinearLayout.LayoutParams(-1, dp(100)));

        TextView search = text("⌕   Search apps", 19, 0xFFDCE5FF);
        search.setBackground(shape(0xFF192443, 35));
        search.setPadding(dp(10), 0, dp(10), 0);

        LinearLayout.LayoutParams searchParams =
            new LinearLayout.LayoutParams(-1, dp(48));
        searchParams.setMargins(0, dp(8), 0, dp(18));
        main.addView(search, searchParams);

        search.setOnClickListener(v -> changePage(1));

        TextView hint = text(
            "SWIPE LEFT OR RIGHT TO CHANGE PAGE", 12, 0xFF9EAFD2
        );
        main.addView(hint, new LinearLayout.LayoutParams(-1, dp(35)));

        TextView title = text("QUICK ACCESS", 15, 0xFF8DA8FF);
        title.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
        main.addView(title, new LinearLayout.LayoutParams(-1, dp(45)));

        GridLayout quick = new GridLayout(this);
        quick.setColumnCount(4);

        int count = Math.min(8, apps.size());
        for (int i = 0; i < count; i++) {
            quick.addView(appTile(apps.get(i)),
                new GridLayout.LayoutParams());
        }

        main.addView(quick, new LinearLayout.LayoutParams(-1, dp(190)));

        TextView themeButton = text(
            "✧  WALLPAPER & THEMES", 16, Color.WHITE
        );
        themeButton.setBackground(shape(0xFF26365E, 30));

        LinearLayout.LayoutParams themeParams =
            new LinearLayout.LayoutParams(-1, dp(50));
        themeParams.setMargins(0, dp(15), 0, dp(10));
        main.addView(themeButton, themeParams);
        themeButton.setOnClickListener(v -> changePage(2));

        TextView appsButton = text(
            "OPEN APP DRAWER  ⌃", 15, 0xFFB9C9F5
        );
        main.addView(appsButton, new LinearLayout.LayoutParams(-1, dp(45)));
        appsButton.setOnClickListener(v -> changePage(1));

        main.addView(new View(this),
            new LinearLayout.LayoutParams(1, 0, 1));

        addBottomBar(main);

        page.addView(main, new FrameLayout.LayoutParams(-1, -1));
    }

    private View appTile(ResolveInfo info) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER);
        item.setPadding(dp(3), dp(5), dp(3), dp(5));

        ImageView icon = new ImageView(this);
        icon.setImageDrawable(info.loadIcon(getPackageManager()));

        item.addView(icon, new LinearLayout.LayoutParams(
            dp(43), dp(43)
        ));

        TextView label = text(
            info.loadLabel(getPackageManager()).toString(),
            11, Color.WHITE
        );
        label.setMaxLines(1);
        item.addView(label, new LinearLayout.LayoutParams(
            -1, dp(27)
        ));

        item.setOnClickListener(v -> {
            try {
                Intent launch = getPackageManager()
                    .getLaunchIntentForPackage(
                        info.activityInfo.packageName
                    );
                if (launch != null) startActivity(launch);
            } catch (Exception ignored) {}
        });

        return item;
    }

    private void buildApps() {
        LinearLayout main = vertical();
        main.setPadding(dp(15), dp(22), dp(15), dp(10));

        TextView heading = text("APP MATRIX", 26, Color.WHITE);
        heading.setTypeface(null, Typeface.BOLD);
        main.addView(heading, new LinearLayout.LayoutParams(-1, dp(55)));

        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setTextColor(Color.WHITE);
        search.setHintTextColor(0xFF9BAACB);
        search.setHint("Search installed apps");
        search.setBackground(shape(0xFF192443, 30));
        search.setPadding(dp(18), 0, dp(18), 0);
        main.addView(search, new LinearLayout.LayoutParams(-1, dp(48)));

        ScrollView scroll = new ScrollView(this);
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(4);

        Runnable fill = () -> {
            grid.removeAllViews();
            String query = search.getText().toString().toLowerCase();

            for (ResolveInfo info : apps) {
                String name = info.loadLabel(getPackageManager())
                    .toString();

                if (name.toLowerCase().contains(query)) {
                    grid.addView(appTile(info),
                        new GridLayout.LayoutParams());
                }
            }
        };

        fill.run();
        scroll.addView(grid);

        LinearLayout.LayoutParams scrollParams =
            new LinearLayout.LayoutParams(-1, 0, 1);
        scrollParams.setMargins(0, dp(12), 0, dp(8));
        main.addView(scroll, scrollParams);

        search.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(
                CharSequence s, int start, int count, int after
            ) {}

            public void onTextChanged(
                CharSequence s, int start, int before, int count
            ) {
                fill.run();
            }

            public void afterTextChanged(android.text.Editable e) {}
        });

        addBottomBar(main);
        page.addView(main, new FrameLayout.LayoutParams(-1, -1));
    }

    private void buildThemes() {
        LinearLayout main = vertical();
        main.setPadding(dp(18), dp(25), dp(18), dp(10));

        TextView heading = text("NEON THEMES", 26, Color.WHITE);
        heading.setTypeface(null, Typeface.BOLD);
        main.addView(heading, new LinearLayout.LayoutParams(-1, dp(65)));

        TextView subtitle = text(
            "CHOOSE YOUR WORLD", 13, 0xFFB7C6E8
        );
        main.addView(subtitle, new LinearLayout.LayoutParams(-1, dp(40)));

        String[] descriptions = {
            "✦  Galaxy Space",
            "⌁  Cyberpunk City",
            "♨  Fire & Lava",
            "☘  Islamic Nature",
            "☾  Makkah & Madinah"
        };

        for (int i = 0; i < themes.length; i++) {
            final int selected = i;

            TextView tile = text(
                descriptions[i], 18, Color.WHITE
            );
            tile.setBackground(shape(backgrounds[i], 22));

            LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-1, dp(65));
            p.setMargins(0, dp(7), 0, dp(7));
            main.addView(tile, p);

            tile.setOnClickListener(v -> {
                themeIndex = selected;
                root.setBackgroundColor(backgrounds[themeIndex]);
                Toast.makeText(
                    this,
                    themes[themeIndex] + " selected",
                    Toast.LENGTH_SHORT
                ).show();
            });
        }

        TextView note = text(
            "Select a theme to preview its colors",
            13, 0xFFB7C6E8
        );
        main.addView(note, new LinearLayout.LayoutParams(-1, dp(45)));

        main.addView(new View(this),
            new LinearLayout.LayoutParams(1, 0, 1));

        addBottomBar(main);
        page.addView(main, new FrameLayout.LayoutParams(-1, -1));
    }

    private void addBottomBar(LinearLayout main) {
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER);
        bar.setOrientation(LinearLayout.HORIZONTAL);

        String[] labels = {"HOME", "APPS", "THEMES"};
        for (int i = 0; i < labels.length; i++) {
            final int target = i;

            TextView button = text(
                labels[i], 12, Color.WHITE
            );
            button.setTypeface(null, Typeface.BOLD);
            button.setBackground(shape(0xFF26365E, 28));

            LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(0, dp(48), 1);
            p.setMargins(dp(3), 0, dp(3), 0);
            bar.addView(button, p);

            button.setOnClickListener(v -> changePage(target));
        }

        main.addView(bar, new LinearLayout.LayoutParams(-1, dp(55)));
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            downX = event.getX();
        } else if (event.getAction() == MotionEvent.ACTION_UP) {
            float diff = event.getX() - downX;

            if (Math.abs(diff) > dp(100)) {
                if (diff < 0) {
                    changePage(currentPage + 1);
                } else {
                    changePage(currentPage - 1);
                }
            }
        }
        return super.dispatchTouchEvent(event);
    }
}
