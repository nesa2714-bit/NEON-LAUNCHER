
package com.neon.launcher;

import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;
import android.media.MediaPlayer;
import android.content.res.AssetFileDescriptor;

public class NeonLiveWallpaperService extends WallpaperService {

    @Override
    public Engine onCreateEngine() {
        return new NeonEngine();
    }

    private class NeonEngine extends Engine {

        private MediaPlayer player;
        private boolean visible = false;
        private boolean surfaceReady = false;

        @Override
        public void onVisibilityChanged(boolean isVisible) {
            visible = isVisible;

            if (visible) {
                startVideo();
            } else {
                pauseVideo();
            }
        }

        @Override
        public void onSurfaceChanged(
                SurfaceHolder holder,
                int format,
                int width,
                int height) {

            super.onSurfaceChanged(holder, format, width, height);
            surfaceReady = true;

            if (visible) {
                startVideo();
            }
        }

        private void startVideo() {
            if (!visible || !surfaceReady) return;

            if (player != null) {
                if (!player.isPlaying()) {
                    player.start();
                }
                return;
            }

            try {
                AssetFileDescriptor file =
                    getAssets().openFd(
                        "wallpapers/15267697_1080_1920_60fps.mp4"
                    );

                player = new MediaPlayer();

                player.setDataSource(
                    file.getFileDescriptor(),
                    file.getStartOffset(),
                    file.getLength()
                );

                file.close();

                player.setSurface(getSurfaceHolder().getSurface());
                player.setLooping(true);
                player.setVolume(0f, 0f);

                player.setOnPreparedListener(mp -> {
                    if (visible && surfaceReady) {
                        mp.start();
                    }
                });

                player.setOnErrorListener((mp, what, extra) -> {
                    releasePlayer();
                    return true;
                });

                player.prepareAsync();

            } catch (Exception e) {
                releasePlayer();
            }
        }

        private void pauseVideo() {
            if (player != null && player.isPlaying()) {
                player.pause();
            }
        }

        private void releasePlayer() {
            if (player != null) {
                try {
                    player.release();
                } catch (Exception ignored) {}

                player = null;
            }
        }

        @Override
        public void onSurfaceDestroyed(SurfaceHolder holder) {
            surfaceReady = false;
            releasePlayer();
            super.onSurfaceDestroyed(holder);
        }

        @Override
        public void onDestroy() {
            releasePlayer();
            super.onDestroy();
        }
    }
}
