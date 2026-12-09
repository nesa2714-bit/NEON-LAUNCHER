
package com.neon.launcher;
import java.util.Collections;
import android.app.Activity;
import android.provider.Settings;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.LinearGradient;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.Intent;
import android.content.ClipData;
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
    private WallpaperView wallpaper;
    private int currentPage = 0;
    private boolean isTransitioning = false;
    private int themeIndex = 0;
    private float downX;
    private static final int PICK_WALLPAPER = 401;
    private int iconSizeDp = 43;
private int appColumns = 4;
    private String movingPackage = null;
private long animationDuration = 360L;
    private java.util.ArrayList<String> appOrder =
    new java.util.ArrayList<>();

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
        wallpaper = new WallpaperView();
root.addView(wallpaper, new FrameLayout.LayoutParams(-1, -1));
        wallpaper.setTheme(themeIndex);
        

        page = new FrameLayout(this);
        root.addView(page, new FrameLayout.LayoutParams(
            -1, -1
        ));

        
       loadApps();
        showPage(0);

        setContentView(root);
    }
private void openWallpaperPicker() {
    Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT);
    pick.addCategory(Intent.CATEGORY_OPENABLE);
    pick.setType("image/*");
    pick.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION |
                  Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
    startActivityForResult(pick, PICK_WALLPAPER);
}

@Override
protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    super.onActivityResult(requestCode, resultCode, data);
    if (requestCode == PICK_WALLPAPER && resultCode == RESULT_OK &&
            data != null && data.getData() != null) {
        Uri uri = data.getData();
        try {
            getContentResolver().takePersistableUriPermission(
                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
            );
        } catch (Exception ignored) {}
        getSharedPreferences("neon_wallpapers", MODE_PRIVATE)
            .edit().putString("theme_" + themeIndex, uri.toString()).apply();
        if (wallpaper != null) wallpaper.setImageUri(uri);
        Toast.makeText(this, "Wallpaper applied", Toast.LENGTH_SHORT).show();
    }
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
    appOrder.clear();

    Intent intent = new Intent(Intent.ACTION_MAIN);
    intent.addCategory(Intent.CATEGORY_LAUNCHER);

    PackageManager pm = getPackageManager();

    List<ResolveInfo> list =
        pm.queryIntentActivities(intent, 0);

    for (ResolveInfo info : list) {
        String pkg = info.activityInfo.packageName;

        if (!pkg.equals(getPackageName())) {
            apps.add(info);
        }
    }

    String saved = getSharedPreferences(
        "neon_app_order", MODE_PRIVATE
    ).getString("order", "");

    if (!saved.isEmpty()) {
        for (String pkg : saved.split("\\|")) {
            if (!pkg.isEmpty()) appOrder.add(pkg);
        }
    }

    Collections.sort(apps, (a, b) -> {
        String pa = a.activityInfo.packageName;
        String pb = b.activityInfo.packageName;

        int ia = appOrder.indexOf(pa);
        int ib = appOrder.indexOf(pb);

        if (ia == -1 && ib == -1) {
            return a.loadLabel(pm).toString()
                .compareToIgnoreCase(b.loadLabel(pm).toString());
        }
        if (ia == -1) return 1;
        if (ib == -1) return -1;
        return Integer.compare(ia, ib);
    });

    for (ResolveInfo info : apps) {
        String pkg = info.activityInfo.packageName;
        if (!appOrder.contains(pkg)) appOrder.add(pkg);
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
        if (wallpaper != null) wallpaper.setTheme(themeIndex);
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
    if (isTransitioning) return;
    if (next < 0 || next > 2 || next == currentPage) return;

    isTransitioning = true;

    final boolean forward = next > currentPage;
    final int target = next;
    final FrameLayout outgoing = page;
    final FrameLayout incoming = createPage(target);

    float density = getResources().getDisplayMetrics().density;
    float width = Math.max(1, root.getWidth());
    float height = Math.max(1, root.getHeight());
    float camera = 7000 * density;
    final long duration = 360L;

    incoming.setCameraDistance(camera);
    incoming.setPivotX(forward ? 0f : width);
    incoming.setPivotY(height / 2f);
    incoming.setRotationY(forward ? 90f : -90f);
    incoming.setTranslationZ(dp(2));
    incoming.setAlpha(1f);
    incoming.setLayerType(View.LAYER_TYPE_HARDWARE, null);

    outgoing.setCameraDistance(camera);
    outgoing.setPivotX(forward ? width : 0f);
    outgoing.setPivotY(height / 2f);
    outgoing.setTranslationZ(dp(1));
    outgoing.setLayerType(View.LAYER_TYPE_HARDWARE, null);

    root.addView(incoming, new FrameLayout.LayoutParams(-1, -1));

    android.view.animation.Interpolator curve =
        new android.view.animation.DecelerateInterpolator(1.5f);

    outgoing.animate()
        .rotationY(forward ? -90f : 90f)
        .alpha(0f)
        .setDuration(duration)
        .setInterpolator(curve)
        .start();

    incoming.animate()
        .rotationY(0f)
        .alpha(1f)
        .setDuration(duration)
        .setInterpolator(curve)
        .withEndAction(() -> {
            outgoing.animate().cancel();
            incoming.animate().cancel();

            root.removeView(outgoing);

            outgoing.clearAnimation();
            outgoing.setLayerType(View.LAYER_TYPE_NONE, null);

            page = incoming;
            currentPage = target;

            page.setRotationY(0f);
            page.setAlpha(1f);
            page.setTranslationZ(0f);
            page.setLayerType(View.LAYER_TYPE_NONE, null);

            isTransitioning = false;
            root.invalidate();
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
    main.setPadding(dp(16), dp(20), dp(16), dp(10));

    TextView heading = text("NEON", 29, Color.WHITE);
    heading.setTypeface(null, Typeface.BOLD);
    main.addView(heading, new LinearLayout.LayoutParams(-1, dp(38)));

    TextView subtitle = text(
        "3D FUTURE EXPERIENCE", 11, 0xFF91B5FF
    );
    main.addView(subtitle, new LinearLayout.LayoutParams(-1, dp(25)));

    String date = new SimpleDateFormat(
        "EEEE, dd MMMM", Locale.getDefault()
    ).format(new Date());

    String time = new SimpleDateFormat(
        "HH:mm", Locale.getDefault()
    ).format(new Date());

    LinearLayout clockCard = new LinearLayout(this);
    clockCard.setOrientation(LinearLayout.VERTICAL);
    clockCard.setGravity(Gravity.CENTER);
    clockCard.setBackground(shape(0xFF17264B, 28));

    TextView clock = text(time, 62, Color.WHITE);
    clock.setTypeface(null, Typeface.BOLD);
    clockCard.addView(clock, new LinearLayout.LayoutParams(-1, dp(76)));

    TextView dateText = text(
        "✦  " + date, 14, 0xFFB9CCF5
    );
    clockCard.addView(dateText, new LinearLayout.LayoutParams(-1, dp(30)));

    LinearLayout.LayoutParams clockParams =
        new LinearLayout.LayoutParams(-1, dp(112));
    clockParams.setMargins(0, dp(10), 0, dp(12));
    main.addView(clockCard, clockParams);

    TextView search = text(
        "⌕   Search your apps", 17, 0xFFDCE5FF
    );
    search.setGravity(Gravity.CENTER_VERTICAL);
    search.setPadding(dp(18), 0, dp(12), 0);
    search.setBackground(shape(0xFF202F55, 30));

    main.addView(search, new LinearLayout.LayoutParams(-1, dp(46)));
    search.setOnClickListener(v -> changePage(1));

    LinearLayout widgets = new LinearLayout(this);
    widgets.setOrientation(LinearLayout.HORIZONTAL);

    TextView weather = text(
        "☁  WEATHER\nComing soon", 13, Color.WHITE
    );
    weather.setBackground(shape(0xFF24345E, 22));

    TextView space = text(
        "✦  3D SPACE\nExplore themes", 13, Color.WHITE
    );
    space.setBackground(shape(0xFF302452, 22));
    space.setOnClickListener(v -> changePage(2));

    LinearLayout.LayoutParams widgetParams =
        new LinearLayout.LayoutParams(0, dp(66), 1);
    widgetParams.setMargins(dp(3), 0, dp(3), 0);

    widgets.addView(weather, widgetParams);
    widgets.addView(space, widgetParams);

    LinearLayout.LayoutParams widgetsParams =
        new LinearLayout.LayoutParams(-1, dp(70));
    widgetsParams.setMargins(0, dp(10), 0, dp(8));
    main.addView(widgets, widgetsParams);

    TextView title = text(
        "✧  QUICK ACCESS", 14, 0xFF91B5FF
    );
    title.setGravity(Gravity.CENTER_VERTICAL);
    main.addView(title, new LinearLayout.LayoutParams(-1, dp(35)));

    GridLayout quick = new GridLayout(this);
    quick.setColumnCount(4);

    int count = Math.min(12, apps.size());

    for (int i = 0; i < count; i++) {
        GridLayout.LayoutParams p = new GridLayout.LayoutParams();
        p.width = 0;
        p.height = dp(82);
        p.columnSpec = GridLayout.spec(
            GridLayout.UNDEFINED, 1f
        );

        quick.addView(appTile(apps.get(i)), p);
    }

    main.addView(quick, new LinearLayout.LayoutParams(-1, dp(246)));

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

    String packageName = info.activityInfo.packageName;

    ImageView icon = new ImageView(this);
    icon.setImageDrawable(info.loadIcon(getPackageManager()));
    icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
    icon.setPadding(dp(2), dp(2), dp(2), dp(2));

    item.addView(icon, new LinearLayout.LayoutParams(
        dp(iconSizeDp), dp(iconSizeDp)
    ));

    TextView label = text(
        info.loadLabel(getPackageManager()).toString(),
        11, Color.WHITE
    );
    label.setMaxLines(1);

    item.addView(label, new LinearLayout.LayoutParams(
        -1, dp(27)
    ));

    icon.setOnClickListener(v -> {
        Intent launch = getPackageManager()
            .getLaunchIntentForPackage(packageName);
        if (launch != null) startActivity(launch);
    });

    icon.setOnLongClickListener(v -> {
        if (currentPage != 1) return false;

        movingPackage = packageName;

        android.content.ClipData dragData =
            android.content.ClipData.newPlainText(
                "package", movingPackage
            );

        View.DragShadowBuilder shadow =
            new View.DragShadowBuilder(icon);

        v.startDrag(dragData, shadow, null, 0);
        return true;
    });

    item.setOnLongClickListener(v -> {
        String[] options = {"App Info", "Uninstall"};

        new AlertDialog.Builder(MainActivity.this)
            .setTitle(info.loadLabel(getPackageManager()))
            .setItems(options, (dialog, which) -> {
                try {
                    if (which == 0) {
                        Intent appInfo = new Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.parse("package:" + packageName)
                        );
                        startActivity(appInfo);
                    } else {
                        Intent uninstall = new Intent(
                            Intent.ACTION_DELETE,
                            Uri.parse("package:" + packageName)
                        );
                        startActivity(uninstall);
                    }
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this,
                        "Action failed", Toast.LENGTH_SHORT).show();
                }
            }).show();

        return true;
    });

    return item;
}
private void saveAppOrder() {
    StringBuilder sb = new StringBuilder();

    for (String pkg : appOrder) {
        if (sb.length() > 0) sb.append("|");
        sb.append(pkg);
    }

    getSharedPreferences("neon_app_order", MODE_PRIVATE)
        .edit()
        .putString("order", sb.toString())
        .apply();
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

    GridLayout grid = new GridLayout(this);
    grid.setColumnCount(appColumns);

    ScrollView scroll = new ScrollView(this);
    scroll.setFillViewport(true);
    scroll.setClipToPadding(false);
    scroll.setVerticalScrollBarEnabled(false);

    int screenWidth = getResources().getDisplayMetrics().widthPixels;
    int availableWidth = screenWidth - dp(30);

    final Runnable[] fill = new Runnable[1];
fill[0] = () -> {
        grid.removeAllViews();

        String query = search.getText().toString().toLowerCase(Locale.ROOT);
        PackageManager pm = getPackageManager();

        for (ResolveInfo info : apps) {
            String label = info.loadLabel(pm).toString();

            if (!label.toLowerCase(Locale.ROOT).contains(query)) {
                continue;
            }

            GridLayout.LayoutParams cell = new GridLayout.LayoutParams();
            cell.width = Math.max(1, (availableWidth / appColumns) - dp(6));
            cell.height = dp(94);
            cell.setMargins(dp(2), dp(3), dp(2), dp(3));

            View tile = appTile(info);

tile.setOnDragListener((target, event) -> {
    if (event.getAction() == android.view.DragEvent.ACTION_DRAG_STARTED) {
        return true;
    }

    if (event.getAction() == android.view.DragEvent.ACTION_DROP) {
        String targetPackage = info.activityInfo.packageName;

        int from = appOrder.indexOf(movingPackage);
        int to = appOrder.indexOf(targetPackage);

        if (from >= 0 && to >= 0 && from != to) {
            Collections.swap(appOrder, from, to);

            StringBuilder order = new StringBuilder();
            for (String pkg : appOrder) {
                if (order.length() > 0) order.append("|");
                order.append(pkg);
            }

            getSharedPreferences("neon_app_order", MODE_PRIVATE)
                .edit().putString("order", order.toString()).apply();

            grid.post(() -> {
                loadApps();
                fill[0].run();
            });
        }
        return true;
    }

    return true;
});

grid.addView(tile, cell);
        }
    };

    fill[0].run();

    scroll.addView(grid, new ScrollView.LayoutParams(-1, -2));

    LinearLayout.LayoutParams scrollParams =
        new LinearLayout.LayoutParams(-1, 0, 1);
    scrollParams.setMargins(0, dp(12), 0, dp(6));
    main.addView(scroll, scrollParams);

    search.addTextChangedListener(new android.text.TextWatcher() {
        public void beforeTextChanged(
            CharSequence s, int start, int count, int after
        ) {}

        public void onTextChanged(
            CharSequence s, int start, int before, int count
        ) {
            fill[0].run();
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
                wallpaper.setTheme(themeIndex);
                Toast.makeText(
                    this,
                    themes[themeIndex] + " selected",
                    Toast.LENGTH_SHORT
                ).show();
            });
        }
        
        TextView wallpaperButton = text("🖼  CHOOSE WALLPAPER", 16, Color.WHITE);
        wallpaperButton.setTypeface(null, Typeface.BOLD);
        wallpaperButton.setBackground(shape(0xFF26365E, 22));
        LinearLayout.LayoutParams wallpaperParams =
            new LinearLayout.LayoutParams(-1, dp(54));
        wallpaperParams.setMargins(0, dp(8), 0, dp(6));
        main.addView(wallpaperButton, wallpaperParams);
        wallpaperButton.setOnClickListener(v -> openWallpaperPicker());

TextView videoWallpaperButton = text("▶ VIDEO LIVE WALLPAPER", 16, Color.WHITE);
videoWallpaperButton.setTypeface(null, Typeface.BOLD);
videoWallpaperButton.setBackground(shape(0xFF173F62, 22));

LinearLayout.LayoutParams videoParams =
        new LinearLayout.LayoutParams(-1, dp(54));
videoParams.setMargins(0, dp(4), 0, dp(6));

main.addView(videoWallpaperButton, videoParams);


videoWallpaperButton.setOnClickListener(v -> {
    android.content.Intent intent = new android.content.Intent(
        android.app.WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER
    );

    intent.putExtra(
        android.app.WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
        new android.content.ComponentName(
            MainActivity.this,
            NeonLiveWallpaperService.class
        )
    );

    try {
        startActivity(intent);
    } catch (Exception firstError) {
        try {
            android.content.Intent chooser = new android.content.Intent(
                android.app.WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER
            );
            startActivity(chooser);
        } catch (Exception secondError) {
            Toast.makeText(
                MainActivity.this,
                "Wallpaper error: " + secondError.getMessage(),
                Toast.LENGTH_LONG
            ).show();
        }
    }
});


        TextView settingsButton = text("⚙  SETTINGS", 16, Color.WHITE);
        settingsButton.setTypeface(null, Typeface.BOLD);
        settingsButton.setBackground(shape(0xFF302452, 22));
        LinearLayout.LayoutParams settingsParams =
            new LinearLayout.LayoutParams(-1, dp(54));
        settingsParams.setMargins(0, dp(4), 0, dp(8));
        main.addView(settingsButton, settingsParams);
        settingsButton.setOnClickListener(v -> showSettingsMenu());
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
        
private void showSettingsMenu() {
    String[] options = {
        "Icon size",
        "App grid columns",
        "3D animation speed",
        "Background theme"
    };

    new android.app.AlertDialog.Builder(this)
        .setTitle("NEON SETTINGS")
        .setItems(options, (dialog, which) -> {

            if (which == 0) {
                String[] sizes = {"Small", "Medium", "Large"};
                new android.app.AlertDialog.Builder(this)
                    .setTitle("Choose Icon Size")
                    .setItems(sizes, (d, choice) -> {
                        iconSizeDp = choice == 0 ? 35 :
                                     choice == 1 ? 43 : 52;
                        getSharedPreferences("neon_settings", MODE_PRIVATE)
                            .edit().putInt("icon_size", iconSizeDp).apply();
                        showPage(currentPage);
                        Toast.makeText(this, "Icon size saved", Toast.LENGTH_SHORT).show();
                    }).show();

            } else if (which == 1) {
                String[] columns = {"3 Columns", "4 Columns", "5 Columns"};
                new android.app.AlertDialog.Builder(this)
                    .setTitle("Choose App Grid")
                    .setItems(columns, (d, choice) -> {
                        appColumns = choice + 3;
                        if (currentPage == 1) {
    showPage(1);
}
                        getSharedPreferences("neon_settings", MODE_PRIVATE)
                            .edit().putInt("app_columns", appColumns).apply();
                        Toast.makeText(this, "Grid setting saved", Toast.LENGTH_SHORT).show();
                    }).show();

            } else if (which == 2) {
                String[] speeds = {"Slow", "Normal", "Fast"};
                new android.app.AlertDialog.Builder(this)
                    .setTitle("3D Animation Speed")
                    .setItems(speeds, (d, choice) -> {
                        animationDuration = choice == 0 ? 600L :
                                            choice == 1 ? 360L : 200L;
                        getSharedPreferences("neon_settings", MODE_PRIVATE)
                            .edit().putLong("animation_speed", animationDuration).apply();
                        Toast.makeText(this, "Animation speed saved", Toast.LENGTH_SHORT).show();
                    }).show();

            } else if (which == 3) {
                new android.app.AlertDialog.Builder(this)
                    .setTitle("Background Theme")
                    .setItems(themes, (d, choice) -> {
                        themeIndex = choice;
                        root.setBackgroundColor(backgrounds[choice]);
                        wallpaper.setTheme(choice);
                        getSharedPreferences("neon_settings", MODE_PRIVATE)
                            .edit().putInt("theme_index", choice).apply();
                        Toast.makeText(this, "Theme changed", Toast.LENGTH_SHORT).show();
                    }).show();
            }
        })
        .setNegativeButton("CLOSE", null)
        .show();
}

private class WallpaperView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Bitmap customBitmap = null;

void setImageUri(Uri uri) {
    try {
        java.io.InputStream input =
            MainActivity.this.getContentResolver().openInputStream(uri);
        customBitmap = BitmapFactory.decodeStream(input);
        if (input != null) input.close();
        invalidate();
    } catch (Exception e) {
        Toast.makeText(MainActivity.this,
            "Wallpaper load failed",
            Toast.LENGTH_SHORT).show();
    }
}
    private int selectedTheme = 0;

    WallpaperView() {
        super(MainActivity.this);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }

    void setTheme(int theme) {
        selectedTheme = theme;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float w = getWidth();
        float h = getHeight();

        int[] base = {
            0xFF050B24, 0xFF10051F, 0xFF240805,
            0xFF06251D, 0xFF08172F
        };

        int[] glow = {
            0xFF243F86, 0xFF7626A8, 0xFFFF4B12,
            0xFF167B58, 0xFFB18B42
        };

        canvas.drawColor(base[selectedTheme]);
        if (customBitmap != null) {
    android.graphics.Rect dst = new android.graphics.Rect(
        0, 0, getWidth(), getHeight()
    );
            paint.setAlpha(255);
paint.setColor(Color.WHITE);
paint.setShader(null);
    canvas.drawBitmap(customBitmap, null, dst, paint);
    return;
}

        paint.setShader(new RadialGradient(
            w * 0.5f, h * 0.34f, Math.max(w, h) * 0.72f,
            glow[selectedTheme], base[selectedTheme],
            Shader.TileMode.CLAMP
        ));
        canvas.drawRect(0, 0, w, h, paint);
        paint.setShader(null);

        if (selectedTheme == 0 || selectedTheme == 3 || selectedTheme == 4) {
            for (int i = 0; i < 75; i++) {
                float x = (i * 97L + 31) % Math.max(1, (int) w);
                float y = (i * 173L + 53) % Math.max(1, (int) h);
                paint.setColor(i % 5 == 0 ? 0xFFFFE6A6 : 0x99FFFFFF);
                paint.setAlpha(i % 4 == 0 ? 220 : 115);
                canvas.drawCircle(x, y, i % 9 == 0 ? 2.2f : 1.1f, paint);
            }
        } else if (selectedTheme == 1) {
            paint.setColor(0x557A35FF);
            paint.setStrokeWidth(2f);
            for (int i = 1; i < 9; i++) {
                float y = h * (0.45f + i * 0.055f);
                canvas.drawLine(0, y, w, y, paint);
            }
            paint.setColor(0x8871EFFF);
            canvas.drawRect(w * 0.12f, h * 0.23f, w * 0.16f, h * 0.43f, paint);
            canvas.drawRect(w * 0.72f, h * 0.18f, w * 0.78f, h * 0.42f, paint);
        } else if (selectedTheme == 2) {
            paint.setShader(new LinearGradient(
                0, h * 0.55f, 0, h,
                new int[]{0x00FFB000, 0x99FF4A00, 0xCC8D1200},
                null, Shader.TileMode.CLAMP
            ));
            canvas.drawRect(0, h * 0.5f, w, h, paint);
            paint.setShader(null);
        }

        paint.setColor(0x22FFFFFF);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1f);
        canvas.drawCircle(w * 0.5f, h * 0.34f, w * 0.34f, paint);
        paint.setStyle(Paint.Style.FILL);
    }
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
