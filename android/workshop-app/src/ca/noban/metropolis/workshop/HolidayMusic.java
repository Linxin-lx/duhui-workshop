package ca.noban.metropolis.workshop;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;

/** 节日专属合成音乐：纯本地 PCM 合成，不依赖网络与音频文件，支持循环播放与关闭。 */
public class HolidayMusic {
    private static final int SR = 22050;
    private static AudioTrack track = null;
    private static String playingId = null;

    public static synchronized boolean isPlaying() {
        return track != null && track.getPlayState() == AudioTrack.PLAYSTATE_PLAYING;
    }

    public static synchronized String playingId() { return playingId; }

    public static synchronized void stop() {
        if (track != null) {
            try { track.pause(); } catch (Throwable ignored) { }
            try { track.flush(); } catch (Throwable ignored) { }
            try { track.stop(); } catch (Throwable ignored) { }
            try { track.release(); } catch (Throwable ignored) { }
            track = null;
        }
        playingId = null;
    }

    public static synchronized boolean play(String id) {
        stop();
        if (id == null) return false;
        short[] pcm = build(id);
        if (pcm == null || pcm.length == 0) return false;
        try {
            AudioTrack t = new AudioTrack.Builder()
                    .setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
                    .setAudioFormat(new AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SR)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                    .setBufferSizeInBytes(pcm.length * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build();
            t.write(pcm, 0, pcm.length);
            t.setLoopPoints(0, pcm.length, -1);
            t.setVolume(0.55f);
            t.play();
            track = t;
            playingId = id;
            return true;
        } catch (Throwable e) {
            try { if (track != null) track.release(); } catch (Throwable ignored) { }
            track = null; playingId = null;
            return false;
        }
    }

    // ---------------- 曲谱与合成 ----------------
    private static short[] build(String id) {
        if ("xmas".equals(id) || "xmasEve".equals(id)) {
            return render(JINGLE, 0.32, 0.55, 1);
        } else if ("spring".equals(id) || "chuxi".equals(id) || "lantern".equals(id) || "laba".equals(id) || "xiaonian".equals(id)) {
            return render(NEW_YEAR, 0.30, 0.58, 2);
        } else if ("newyear".equals(id) || "youth".equals(id) || "labor".equals(id)) {
            return render(FANFARE, 0.27, 0.52, 1);
        } else if ("midautumn".equals(id)) {
            return render(MOON, 0.34, 0.46, 0);
        } else if ("halloween".equals(id) || "halloeve".equals(id)) {
            return render(HALLOWEEN, 0.30, 0.48, 3);
        } else if ("valentine".equals(id) || "qixi".equals(id) || "mothers".equals(id) || "womens".equals(id)) {
            return render(ROMANCE, 0.28, 0.44, 0);
        } else if ("national".equals(id) || "party".equals(id) || "army".equals(id)) {
            return render(ANTHEM, 0.30, 0.54, 2);
        } else if ("children".equals(id)) {
            return render(TWINKLE, 0.28, 0.52, 1);
        } else if ("dragon".equals(id)) {
            return render(DRAGON, 0.26, 0.48, 2);
        } else if ("winter".equals(id)) {
            return render(MOON, 0.34, 0.42, 1);
        } else {
            return render(CHEER, 0.28, 0.50, 1);
        }
    }

    // MIDI 音高（0 为休止）
    private static final int[] JINGLE = {64,64,64, 64,64,64, 64,67,60,62,64, 65,65,65,65, 65,64,64,64, 64,62,62,64,62,67,
            64,64,64, 64,64,64, 64,67,60,62,64, 65,65,65,65, 65,64,64,64, 67,67,65,64,62};
    private static final int[] NEW_YEAR = {60,60,60,67, 64,64,64,60, 60,64,67,67, 65,64,62,0, 60,60,60,67, 64,64,64,60, 60,64,62,62, 60,0,0,0};
    private static final int[] FANFARE = {60,64,67,72, 67,64,60,0, 62,65,69,74, 69,65,62,0, 64,67,71,76, 71,67,64,0, 60,64,67,72, 76,72,67,60};
    private static final int[] MOON = {62,64,67,69, 67,64,62,0, 60,62,64,67, 72,69,67,64, 62,64,67,69, 71,69,67,64, 62,60,62,64, 62,0,0,0};
    private static final int[] HALLOWEEN = {57,60,63,60, 57,55,52,55, 57,60,63,67, 63,60,57,0, 55,58,62,58, 55,53,50,53, 57,60,63,60, 52,0,55,0};
    private static final int[] ROMANCE = {60,64,67,72, 76,72,67,64, 62,65,69,74, 72,69,65,62, 64,67,71,76, 72,67,64,60, 60,64,67,72, 76,72,67,60};
    private static final int[] ANTHEM = {60,64,67,72, 76,72,67,64, 62,65,69,74, 72,69,65,62, 64,67,71,76, 79,76,71,67, 72,72,71,67, 64,67,72,0};
    private static final int[] TWINKLE = {60,60,67,67, 69,69,67,0, 65,65,64,64, 62,62,60,0, 67,67,65,65, 64,64,62,0, 67,67,65,65, 64,64,62,0, 60,60,67,67, 69,69,67,0, 65,65,64,64, 62,62,60,0};
    private static final int[] DRAGON = {62,64,66,69, 71,69,66,64, 62,64,66,69, 74,71,69,66, 64,66,69,71, 69,66,64,62, 60,62,64,66, 62,0,62,0};
    private static final int[] CHEER = {60,64,67,64, 65,67,72,67, 69,67,64,62, 60,64,67,72, 64,67,71,67, 69,67,64,62, 60,62,64,67, 60,0,0,0};

    private static short[] render(int[] notes, double beatSec, double amp, int timbre) {
        int total = (int) (notes.length * beatSec * SR) + SR / 8;
        if (total > 20 * SR) total = 20 * SR;
        double[] mix = new double[total];
        double t = 0;
        for (int i = 0; i < notes.length; i++) {
            int n = notes[i];
            double d = (i == notes.length - 1) ? beatSec * 1.9 : beatSec * 0.95;
            if (n > 0) {
                double freq = 440.0 * Math.pow(2.0, (n - 69) / 12.0);
                int start = (int) (t * SR), len = (int) (d * SR);
                for (int k = 0; k < len && start + k < total; k++) {
                    double tt = (double) k / SR;
                    // 八音盒式柔和包络：慢起音 + 自然衰减，去掉了生硬低音
                    double env = Math.min(1.0, tt / 0.022) * Math.max(0.0, 1.0 - tt / (d * 1.15));
                    env *= Math.exp(-tt * 2.6);
                    double ph = 2 * Math.PI * freq * tt;
                    double v;
                    if (timbre == 0) v = Math.sin(ph) + 0.10 * Math.sin(2 * ph);
                    else if (timbre == 1) v = Math.sin(ph) + 0.14 * Math.sin(2 * ph);
                    else if (timbre == 2) v = Math.sin(ph) + 0.12 * Math.sin(2 * ph) + 0.05 * Math.sin(3 * ph);
                    else v = Math.sin(ph) + 0.16 * Math.sin(3 * ph);
                    mix[start + k] += v * amp * 0.34 * env;
                }
            }
            t += beatSec * 1.12;
        }
        short[] out = new short[total];
        for (int i = 0; i < total; i++) {
            double v = mix[i];
            if (v > 0.95) v = 0.95; else if (v < -0.95) v = -0.95;
            out[i] = (short) (v * 32767);
        }
        return out;
    }
}
