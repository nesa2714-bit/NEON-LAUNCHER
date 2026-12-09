
package com.neon.launcher;

import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

public class NeonLiveWallpaperService extends WallpaperService {

    @Override
    public Engine onCreateEngine() {
        return new NeonEngine();
    }

    private class NeonEngine extends Engine {

        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        @Override
        public void onVisibilityChanged(boolean visible) {
            if (visible) {
                drawWallpaper();
            }
        }

        @Override
        public void onSurfaceChanged(
                SurfaceHolder holder,
                int format,
                int width,
                int height) {
            super.onSurfaceChanged(holder, format, width, height);
            drawWallpaper();
        }

        private void drawWallpaper() {
            SurfaceHolder holder = getSurfaceHolder();
            Canvas canvas = null;

            try {
                canvas = holder.lockCanvas();

                if (canvas != null) {
                    canvas.drawColor(Color.rgb(5, 12, 28));

                    paint.setColor(Color.WHITE);
                    paint.setTextSize(48);
                    canvas.drawText(
                        "NEON LIVE WALLPAPER",
                        40,
                        120,
                        paint
                    );
                }
            } finally {
                if (canvas != null) {
                    holder.unlockCanvasAndPost(canvas);
                }
            }
        }
    }
}
