
package com.neon.launcher;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.*;

public class MainActivity extends Activity {
    LinearLayout root, page;
    float downX;
    int pageIndex = 0;
    final int BG = Color.rgb(8, 12, 25);
    final int CYAN = Color.rgb(75, 220, 255);

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        showHome();
    }

    GradientDrawable shape(int color, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(28);
        d.setStroke(2, stroke);
        return d;
    }

    TextView text(String s, int size, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setPadding(12, 12, 12, 12);
        return t;
    }

    void setup(String title) {
        root = new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(22, 28, 22, 20);
        root.setBackgroundColor(BG);
        setContentView(root);

        TextView heading = text(title, 25, Color.WHITE);
        root.addView(heading, new LinearLayout.LayoutParams(-1, 70));

        page = new LinearLayout(this);
        page.setOrientation(1);
        root.addView(page, new LinearLayout.LayoutParams(-1, 0, 1));
    }

    void addTile(String title, String subtitle, int color, Runnable action) {
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(1);
        tile.setGravity(Gravity.CENTER);
        tile.setPadding(18, 18, 18, 18);
        tile.setBackground(shape(Color.rgb(18, 27, 48), color));

        TextView a = text(title, 21, Color.WHITE);
        TextView b = text(subtitle, 13, 0xffb8c7d9);
        tile.addView(a);
        tile.addView(b);

        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(-1, 0, 1);
        lp.setMargins(0, 10, 0, 10);
        page.addView(tile, lp);

        tile.setOnClickListener(v -> action.run());

        tile.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                v.animate().scaleX(.96f).scaleY(.96f)
                        .setDuration(100).start();
            }
            if (e.getAction() == MotionEvent.ACTION_UP ||
                    e.getAction() == MotionEvent.ACTION_CANCEL) {
                v.animate().scaleX(1f).scaleY(1f)
                        .setDuration(140).start();
            }
            return false;
        });
    }

    void showHome() {
        setup("NEON  /  FUTURE HOME");

        page.addView(text(
                "Swipe between panels for a cube-style transition",
                13, 0xff9db4ca));

        addTile("▣  APP DRAWER",
                "Apps and quick access", CYAN, () -> showApps());

        addTile("☾  ISLAMIC NATURE",
                "Quran verse + waterfall theme",
                0xffd6b15b, () -> showIslamic());

        addTile("◉  LIVE WALLPAPER",
                "Choose a visual theme",
                0xff7a9cff, () -> showWallpapers());

        addTile("⚙  SETTINGS",
                "Theme and motion options",
                0xffb78cff, () -> showSettings());

        page.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                downX = e.getX();
                return true;
            }

            if (e.getAction() == MotionEvent.ACTION_UP) {
                float dx = e.getX() - downX;

                if (Math.abs(dx) > 65) {
                    pageIndex++;
                    page.animate()
                            .rotationY(dx < 0 ? 65 : -65)
                            .alpha(.15f)
                            .setDuration(130)
                            .withEndAction(() -> {
                                page.setRotationY(dx < 0 ? -65 : 65);
                                page.animate()
                                        .rotationY(0)
                                        .alpha(1)
                                        .setDuration(220)
                                        .setInterpolator(
                                                new AccelerateDecelerateInterpolator())
                                        .start();
                            }).start();
                }
                return true;
            }
            return true;
        });
    }

    void showApps() {
        setup("APP DRAWER");

        String[] apps = {
                "Phone", "Messages", "Camera", "Photos",
                "Settings", "Chrome", "YouTube", "Maps"
        };

        for (String s : apps) {
            TextView t = text("◈   " + s, 18, Color.WHITE);
            t.setBackground(shape(0xff17243c, CYAN));

            LinearLayout.LayoutParams lp =
                    new LinearLayout.LayoutParams(-1, 55);
            lp.setMargins(0, 5, 0, 5);
            page.addView(t, lp);
        }
        back();
    }

    void showIslamic() {
        setup("ISLAMIC NATURE");

        TextView arabic = text(
                "فَبِأَيِّ آلَاءِ رَبِّكُمَا تُكَذِّبَانِ",
                25, 0xffffd77a);

        page.addView(arabic,
                new LinearLayout.LayoutParams(-1, 130));

        TextView meaning = text(
                "অতএব, তোমরা উভয়ে তোমাদের রবের কোন কোন নিয়ামতকে অস্বীকার করবে?\n\nসূরা আর-রহমান, আয়াত ১৩",
                18, Color.WHITE);

        page.addView(meaning,
                new LinearLayout.LayoutParams(-1, 150));

        TextView scene = text(
                "🌿\n\nঝর্না ও সবুজ প্রকৃতির লাইভ ব্যাকগ্রাউন্ড\n\nএই সংস্করণে এটি নমুনা প্রিভিউ; প্রকৃত চলমান ভিডিও ওয়ালপেপার পরের ধাপে যুক্ত হবে।",
                17, 0xffb9e7d0);

        scene.setBackground(shape(0xff102b2c, 0xff64cda9));
        page.addView(scene,
                new LinearLayout.LayoutParams(-1, 0, 1));

        back();
    }

    void showWallpapers() {
        setup("WALLPAPER COLLECTION");

        addTile("MAKKAH & KAABA",
                "Islamic live wallpaper concept",
                0xffd6b15b, () -> showIslamic());

        addTile("MADINAH",
                "Green Dome theme concept",
                0xff67c89b, () -> showIslamic());

        addTile("GALAXY / SPACE",
                "Parallax wallpaper concept",
                CYAN, () -> showIslamic());

        addTile("FIRE / CYBERPUNK",
                "Neon visual theme concept",
                0xffb78cff, () -> showIslamic());

        back();
    }

    void showSettings() {
        setup("SETTINGS");

        page.addView(text(
                "3D cube-style page transition: preview enabled\n\nHuman portrait with glowing eyes: planned visual theme\n\nLift-to-wake: requires device/system support and cannot be controlled by a normal launcher.",
                16, Color.WHITE));

        back();
    }

    void back() {
        TextView b = text("‹  HOME", 16, CYAN);
        root.addView(b, new LinearLayout.LayoutParams(-1, 55));
        b.setOnClickListener(v -> showHome());
    }
}
