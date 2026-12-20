package com.example.bambooboy;

import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.text.format.DateFormat;
import java.util.ArrayList;
import java.util.Random;
import java.util.Date;

public class BambooWallpaperService extends WallpaperService {

    @Override
    public Engine onCreateEngine() {
        return new BambooEngine();
    }

    class BambooEngine extends Engine {

        private final Handler handler = new Handler(Looper.getMainLooper());
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Random random = new Random();
        private final ArrayList<Leaf> leaves = new ArrayList<>();
        private Bitmap background;
        private boolean visible = false;
        private long lastTime = 0;

        private final Runnable drawTask = new Runnable() {
            @Override
            public void run() {
                drawFrame();
            }
        };

        class Leaf {
            float x, y, speed, size, angle;

            Leaf(float x, float y) {
                this.x = x;
                this.y = y;
                speed = 1 + random.nextFloat() * 2;
                size = 5 + random.nextFloat() * 9;
                angle = random.nextFloat() * 360;
            }
        }

        BambooEngine() {
            setTouchEventsEnabled(true);
            background = BitmapFactory.decodeResource(
                getResources(), R.drawable.boy_wallpaper
            );

            for (int i = 0; i < 18; i++) {
                leaves.add(new Leaf(
                    random.nextFloat(), random.nextFloat()
                ));
            }
        }

        @Override
        public void onVisibilityChanged(boolean isVisible) {
            visible = isVisible;
            if (visible) drawFrame();
            else handler.removeCallbacks(drawTask);
        }

        @Override
        public void onSurfaceChanged(
            SurfaceHolder holder, int format, int width, int height
        ) {
            super.onSurfaceChanged(holder, format, width, height);
            drawFrame();
        }

        @Override
        public void onSurfaceDestroyed(SurfaceHolder holder) {
            visible = false;
            handler.removeCallbacks(drawTask);
            super.onSurfaceDestroyed(holder);
        }

        @Override
        public void onTouchEvent(MotionEvent event) {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                for (int i = 0; i < 12; i++) {
                    leaves.add(new Leaf(
                        event.getX() / getSurfaceHolder().getSurfaceFrame().width(),
                        event.getY() / getSurfaceHolder().getSurfaceFrame().height()
                    ));
                }
            }
            super.onTouchEvent(event);
        }

        private void drawFrame() {
            SurfaceHolder holder = getSurfaceHolder();
            Canvas canvas = null;

            try {
                canvas = holder.lockCanvas();
                if (canvas != null) {
                    int width = canvas.getWidth();
                    int height = canvas.getHeight();

                    if (background != null) {
                        float scale = Math.max(
                            (float) width / background.getWidth(),
                            (float) height / background.getHeight()
                        );

                        float imageWidth = background.getWidth() * scale;
                        float imageHeight = background.getHeight() * scale;

                        RectF destination = new RectF(
                            (width - imageWidth) / 2,
                            (height - imageHeight) / 2,
                            (width + imageWidth) / 2,
                            (height + imageHeight) / 2
                        );

                        paint.setColor(0xFFFFFFFF);
                        canvas.drawBitmap(background, null, destination, paint);
                    } else {
                        canvas.drawColor(0xFF172B32);
                    }

                    for (Leaf leaf : leaves) {
                        paint.setColor(0xCCB8C99A);
                        canvas.save();
                        canvas.rotate(leaf.angle, leaf.x * width, leaf.y * height);
                        canvas.drawOval(
                            leaf.x * width,
                            leaf.y * height,
                            leaf.x * width + leaf.size,
                            leaf.y * height + leaf.size / 2,
                            paint
                        );
                        canvas.restore();

                        leaf.y += leaf.speed / height;
                        leaf.x += (float) Math.sin(leaf.angle) * 0.0005f;
                        leaf.angle += 2;

                        if (leaf.y > 1.05f) {
                            leaf.y = -0.05f;
                            leaf.x = random.nextFloat();
                        }
                    }

                    paint.setColor(0xFFE6DDF2);
                    paint.setTypeface(Typeface.create("serif", Typeface.NORMAL));
                    paint.setTextAlign(Paint.Align.CENTER);
                    paint.setTextSize(width * 0.12f);

                    String time = DateFormat.format("HH:mm", new Date()).toString();
                    canvas.drawText(time, width / 2f, height * 0.78f, paint);

                    paint.setTextSize(width * 0.035f);
                    String date = DateFormat.format("dd-MM EEE", new Date()).toString().toUpperCase();
                    canvas.drawText(date, width / 2f, height * 0.82f, paint);
                }
            } catch (Exception ignored) {
            } finally {
                if (canvas != null) holder.unlockCanvasAndPost(canvas);
            }

            handler.removeCallbacks(drawTask);
            if (visible) handler.postDelayed(drawTask, 33);
        }
    }
}
