package com.callbridge.app;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.widget.Toast;

public final class AudioPlaybackHelper {
    private static MediaPlayer player;

    private AudioPlaybackHelper() {}

    public static synchronized void play(Context context, String recordingUrl) {
        if (recordingUrl == null || recordingUrl.trim().isEmpty()) {
            return;
        }

        stop(context);

        try {
            AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            if (audioManager != null) {
                audioManager.setMode(AudioManager.MODE_IN_COMMUNICATION);
                audioManager.setSpeakerphoneOn(true);
            }

            MediaPlayer mediaPlayer = new MediaPlayer();
            mediaPlayer.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build());
            mediaPlayer.setDataSource(recordingUrl.trim());
            mediaPlayer.setOnPreparedListener(MediaPlayer::start);
            mediaPlayer.setOnCompletionListener(mp -> stop(context));
            mediaPlayer.setOnErrorListener((mp, what, extra) -> {
                Toast.makeText(context.getApplicationContext(), "Audio playback failed", Toast.LENGTH_SHORT).show();
                stop(context);
                return true;
            });
            player = mediaPlayer;
            mediaPlayer.prepareAsync();
        } catch (Exception ex) {
            Toast.makeText(context.getApplicationContext(), "Could not play recording", Toast.LENGTH_SHORT).show();
            stop(context);
        }
    }

    public static synchronized void stop(Context context) {
        if (player != null) {
            try {
                if (player.isPlaying()) {
                    player.stop();
                }
            } catch (IllegalStateException ignored) {
            }
            player.release();
            player = null;
        }

        AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        if (audioManager != null) {
            audioManager.setSpeakerphoneOn(false);
            audioManager.setMode(AudioManager.MODE_NORMAL);
        }
    }
}
