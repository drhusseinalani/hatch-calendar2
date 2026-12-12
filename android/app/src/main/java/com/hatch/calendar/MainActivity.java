package com.hatch.calendar;

import android.content.res.AssetFileDescriptor;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.util.Log;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.widget.FrameLayout;

import com.getcapacitor.BridgeActivity;

import java.io.IOException;

public class MainActivity extends BridgeActivity implements SurfaceHolder.Callback {
    private static final String TAG = "MainActivity";
    private static final String INTRO_ASSET = "hatch-intro.mp4";

    private FrameLayout introOverlay;
    private MediaPlayer introPlayer;
    private SurfaceHolder introSurfaceHolder;
    private boolean activityResumed;
    private boolean introPrepared;
    private boolean introSurfaceAvailable;
    private boolean introStarted;
    private boolean introPaused;
    private boolean introFinished;

    @Override
    protected void onResume() {
        super.onResume();
        activityResumed = true;
        if (introPlayer == null) {
            startIntro();
        } else {
            resumeIntroIfReady();
        }
    }

    @Override
    protected void onPause() {
        activityResumed = false;
        if (introPlayer != null && introPrepared && introPlayer.isPlaying()) {
            introPlayer.pause();
            introPaused = true;
        }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        introFinished = true;
        releaseIntroPlayer();
        removeIntroOverlay();
        super.onDestroy();
    }

    private void startIntro() {
        if (!activityResumed || introFinished || introPlayer != null) {
            return;
        }

        FrameLayout content = findViewById(android.R.id.content);
        if (content == null) {
            Log.e(TAG, "Unable to find activity content for intro video");
            introFinished = true;
            return;
        }

        introOverlay = new FrameLayout(this);
        introOverlay.setBackgroundColor(Color.BLACK);
        introOverlay.setClickable(true);

        SurfaceView surfaceView = new SurfaceView(this);
        surfaceView.setZOrderOnTop(true);
        surfaceView.getHolder().addCallback(this);
        introOverlay.addView(surfaceView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        content.addView(introOverlay, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));

        MediaPlayer player = new MediaPlayer();
        introPlayer = player;
        player.setOnPreparedListener(preparedPlayer -> {
            if (introPlayer != preparedPlayer) {
                return;
            }
            introPrepared = true;
            attachIntroSurfaceIfReady();
        });
        player.setOnCompletionListener(completedPlayer -> {
            if (introPlayer == completedPlayer) {
                finishIntro();
            }
        });
        player.setOnErrorListener((failedPlayer, what, extra) -> {
            if (introPlayer == failedPlayer) {
                Log.e(TAG, "Intro video playback failed (what=" + what + ", extra=" + extra + ")");
                finishIntro();
            }
            return true;
        });

        try (AssetFileDescriptor video = getAssets().openFd(INTRO_ASSET)) {
            player.setDataSource(video.getFileDescriptor(), video.getStartOffset(), video.getLength());
            player.prepareAsync();
        } catch (IOException | IllegalArgumentException | SecurityException | IllegalStateException e) {
            Log.e(TAG, "Unable to prepare intro video", e);
            finishIntro();
        }
    }

    private void resumeIntroIfReady() {
        MediaPlayer player = introPlayer;
        if (player == null || !introPrepared || !activityResumed || !introSurfaceAvailable) {
            return;
        }
        if (introStarted && !introPaused) {
            return;
        }
        try {
            player.start();
            introStarted = true;
            introPaused = false;
        } catch (IllegalStateException e) {
            Log.e(TAG, "Unable to resume intro video", e);
            finishIntro();
        }
    }

    private void attachIntroSurfaceIfReady() {
        MediaPlayer player = introPlayer;
        SurfaceHolder holder = introSurfaceHolder;
        if (player == null || !introPrepared || holder == null) {
            return;
        }
        try {
            player.setDisplay(holder);
            resumeIntroIfReady();
        } catch (IllegalStateException e) {
            Log.e(TAG, "Unable to attach intro video surface", e);
            finishIntro();
        }
    }

    private void finishIntro() {
        introFinished = true;
        releaseIntroPlayer();
        removeIntroOverlay();
    }

    private void releaseIntroPlayer() {
        MediaPlayer player = introPlayer;
        introPlayer = null;
        introPrepared = false;
        if (player != null) {
            player.setOnPreparedListener(null);
            player.setOnCompletionListener(null);
            player.setOnErrorListener(null);
            player.release();
        }
    }

    private void removeIntroOverlay() {
        if (introOverlay == null) {
            return;
        }
        FrameLayout content = findViewById(android.R.id.content);
        if (content != null) {
            content.removeView(introOverlay);
        }
        introOverlay = null;
        introSurfaceAvailable = false;
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        introSurfaceAvailable = true;
        introSurfaceHolder = holder;
        attachIntroSurfaceIfReady();
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        introSurfaceAvailable = false;
        introSurfaceHolder = null;
        MediaPlayer player = introPlayer;
        if (player != null && introPrepared) {
            try {
                if (player.isPlaying()) {
                    player.pause();
                    introPaused = true;
                }
                player.setDisplay(null);
            } catch (IllegalStateException e) {
                Log.e(TAG, "Unable to detach intro video surface", e);
                finishIntro();
            }
        }
    }
}
