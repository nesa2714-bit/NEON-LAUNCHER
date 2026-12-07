package com.neon.launcher;

import android.app.*;
import android.os.*;
import android.app.WallpaperManager;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import android.text.*;
import java.util.*;
import java.io.*;

public class MainActivity extends Activity {

    LinearLayout root, grid;
    EditText search;
    ArrayList<ResolveInfo> apps = new ArrayList<>();
    ArrayList<ResolveInfo> filtered = new ArrayList<>();

    int blue = Color.rgb(95,110,255);
    int white = Color.WHITE;
    int bg = Color.rgb(8,14,30);

    int dp(float v) {
        return (int)(v * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        loadApps();
        showHome();
    }

    void loadApps() {
        Intent i = new Intent(Intent.ACTION_MAIN);
        i.addCategory(Intent.CATEGORY_LAUNCHER);

        apps.clear();
        apps.addAll(getPackageManager().queryIntentActivities(i, 0));

        Collections.sort(apps, (a, b) ->
            a.loadLabel(getPackageManager()).toString()
            .compareToIgnoreCase(
            b.loadLabel(getPackageManager()).toString()));
    }

    TextView text(String s, int size) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(white);
        t.setTextSize(size);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    LinearLayout horizontal() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER);
        return l;
    }

    void setup(String title) {
        root = vertical();
        root.setBackgroundColor(bg);
        root.setPadding(dp(16), dp(18), dp(16), dp(8));

        TextView heading = text("NEON  /  " + title, 25);
        heading.setTypeface(null, 1);
        root.addView(heading,
            new LinearLayout.LayoutParams(-1, dp(55)));

        setContentView(root);
    }

    void showHome() {
        setup("FUTURE HOME");

        TextView date = text("✦  YOUR SPACE  •  NEON LAUNCHER", 13);
        root.addView(date);

        TextView clock = text(
            new java.text.SimpleDateFormat(
            "HH:mm", Locale.getDefault()).format(new Date()), 55);

        clock.setTypeface(null, 1);
        root.addView(clock,
            new LinearLayout.LayoutParams(-1, dp(100)));

        search = new EditText(this);
        search.setSingleLine(true);
        search.setHint("⌕  Search apps");
        search.setHintTextColor(0xFFB7C1E8);
        search.setTextColor(white);
        search.setTextSize(17);
        search.setPadding(dp(18), 0, dp(18), 0);
        search.setBackground(round(0xFF17233E, blue));

        root.addView(search,
            new LinearLayout.LayoutParams(-1, dp(48)));

        TextView label = text("YOUR FAVOURITE APPS", 13);
        label.setPadding(0, dp(18), 0, dp(8));
        root.addView(label);

        ScrollView scroll = new ScrollView(this);
        grid = vertical();
        scroll.addView(grid);

        root.addView(scroll,
            new LinearLayout.LayoutParams( -1, 0, 1));

        showGrid(false);

        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(
                CharSequence s, int st, int c, int a) {}
            public void onTextChanged(
                CharSequence s, int st, int before, int count) {
                showGrid(!s.toString().trim().isEmpty());
                filterApps(s.toString());
            }
            public void afterTextChanged(Editable e) {}
        });

        addBottom();
    }

    GradientDrawable round(int color, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(22));
        d.setStroke(dp(1), stroke);
        return d;
    }

    void filterApps(String q) {
        filtered.clear();

        for (ResolveInfo r : apps) {
            String name = r.loadLabel(getPackageManager()).toString();
            if (name.toLowerCase().contains(q.toLowerCase())) {
                filtered.add(r);
            }
        }
        fillGrid(filtered);
    }

    void showGrid(boolean all) {
        ArrayList<ResolveInfo> list = new ArrayList<>();

        if (all) {
            list.addAll(apps);
        } else {
            for (int i = 0; i < Math.min(8, apps.size()); i++) {
                list.add(apps.get(i));
            }
        }
        fillGrid(list);
    }

    void fillGrid(ArrayList<ResolveInfo> list) {
        grid.removeAllViews();

        LinearLayout row = null;
        int count = 0;

        for (ResolveInfo app : list) {
            if (count % 4 == 0) {
                row = horizontal();
                grid.addView(row,
                    new LinearLayout.LayoutParams(-1, dp(105)));
            }

            LinearLayout item = vertical();
            item.setGravity(Gravity.CENTER);

            ImageView icon = new ImageView(this);
            try {
                icon.setImageDrawable(
                    app.loadIcon(getPackageManager()));
            } catch (Exception e) {}

            item.addView(icon,
                new LinearLayout.LayoutParams(dp(48), dp(48)));

            TextView name = text(
                app.loadLabel(getPackageManager()).toString(), 11);

            name.setMaxLines(1);
            item.addView(name);

            ResolveInfo selected = app;
            item.setOnClickListener(v -> {
                try {
                    Intent launch = getPackageManager()
                        .getLaunchIntentForPackage(
                        selected.activityInfo.packageName);
                    if (launch != null) startActivity(launch);
                } catch (Exception e) {}
            });

            row.addView(item,
                new LinearLayout.LayoutParams(0, -1, 1));

            count++;
        }
    }

    void addBottom() {
        LinearLayout nav = horizontal();
        nav.setPadding(0, dp(8), 0, dp(4));

        Button appsBtn = new Button(this);
        appsBtn.setText("APPS");
        appsBtn.setOnClickListener(v -> showApps());

        Button wallBtn = new Button(this);
        wallBtn.setText("WALLPAPER");
        wallBtn.setOnClickListener(v -> chooseWallpaper());

        Button homeBtn = new Button(this);
        homeBtn.setText("HOME");
        homeBtn.setOnClickListener(v -> showHome());

        nav.addView(appsBtn, new LinearLayout.LayoutParams(0, dp(48), 1));
        nav.addView(wallBtn, new LinearLayout.LayoutParams(0, dp(48), 1));
        nav.addView(homeBtn, new LinearLayout.LayoutParams(0, dp(48), 1));

        root.addView(nav);
    }

    void showApps() {
        setup("APP MATRIX");

        ScrollView scroll = new ScrollView(this);
        grid = vertical();
        scroll.addView(grid);

        root.addView(scroll,
            new LinearLayout.LayoutParams(-1, 0, 1));

        showGrid(true);
        addBottom();
    }

    void chooseWallpaper() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        startActivityForResult(intent, 100);
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);

        if (request == 100 && result == RESULT_OK
            && data != null && data.getData() != null) {

            try {
                Uri uri = data.getData();

                InputStream stream =
                    getContentResolver().openInputStream(uri);

                Bitmap bitmap = BitmapFactory.decodeStream(stream);
                stream.close();

                if (bitmap != null) {
                    WallpaperManager manager =
                        WallpaperManager.getInstance(this);

                    manager.setBitmap(bitmap);

                    Toast.makeText(this,
                        "NEON Wallpaper Updated!",
                        Toast.LENGTH_LONG).show();
                }

            } catch (Exception e) {
                Toast.makeText(this,
                    "Wallpaper could not be set",
                    Toast.LENGTH_LONG).show();
            }
        }
    }
}
