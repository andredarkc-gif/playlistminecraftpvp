package com.musica;

import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Playlist: cada musica toca em uma thread separada para nao travar o jogo. */
public class Player {
    private final File folder;
    private final Toast toast;
    private final List<File> songs = new ArrayList<File>();
    private int index, failures;
    private volatile int session; // muda sempre que a musica atual deve parar
    private volatile boolean paused, playing;
    private volatile float volume = 0.5f;

    public Player(File folder, Toast toast) {
        this.folder = folder;
        this.toast = toast;
    }

    public synchronized void reload() {
        stop();
        songs.clear();
        failures = 0;
        File[] files = folder.listFiles();
        if (files != null) {
            for (File f : files) if (Audio.supported(f)) songs.add(f);
        }
        Collections.sort(songs);
    }

    public synchronized void play(int i) {
        stop();
        if (songs.isEmpty()) {
            toast.show("Pasta vazia", "Aperte O e coloque musicas");
            return;
        }
        index = ((i % songs.size()) + songs.size()) % songs.size();
        final File song = songs.get(index);
        final int mine = session;
        paused = false;
        playing = true;
        toast.show("Tocando " + (index + 1) + "/" + songs.size(), name(song));
        Thread t = new Thread(new Runnable() {
            public void run() {
                stream(song, mine);
            }
        }, "MusicPlayer");
        t.setDaemon(true);
        t.start();
    }

    public synchronized void skip(int step) {
        failures = 0;
        play(index + step);
    }

    public synchronized void togglePause() {
        if (!playing) {
            play(index);
            return;
        }
        paused = !paused;
        toast.show(paused ? "Pausado" : "Tocando", name(songs.get(index)));
    }

    public void changeVolume(float amount) {
        volume = Math.max(0f, Math.min(1f, volume + amount));
        toast.show("Volume", Math.round(volume * 100) + "%");
    }

    public boolean isPlaying() {
        return playing && !paused;
    }

    private synchronized void stop() {
        session++;
        playing = false;
        paused = false;
    }

    private static String name(File f) {
        String n = f.getName();
        return n.substring(0, n.lastIndexOf('.'));
    }

    private synchronized void finished(int mine, boolean ok) {
        if (mine != session) return; // o jogador ja trocou de musica
        failures = ok ? 0 : failures + 1;
        if (failures >= songs.size()) {
            stop();
            toast.show("Erro", "Nenhum arquivo abriu");
        } else {
            play(index + 1);
        }
    }

    private void stream(File song, int mine) {
        Audio audio = null;
        SourceDataLine line = null;
        boolean ok = false;
        try {
            audio = Audio.open(song);
            byte[] data;
            while (mine == session && (data = audio.read()) != null) {
                if (line == null) {
                    line = AudioSystem.getSourceDataLine(audio.format);
                    line.open(audio.format);
                    line.start();
                }
                int frame = audio.format.getFrameSize();
                for (int off = 0; off < data.length && mine == session; ) {
                    if (paused) {
                        line.stop();
                        while (paused && mine == session) Thread.sleep(50);
                        line.start();
                        continue;
                    }
                    int len = Math.min(2048 / frame * frame, data.length - off);
                    applyVolume(data, off, len);
                    line.write(data, off, len);
                    off += len;
                    ok = true;
                }
            }
            if (line != null && mine == session) line.drain();
        } catch (Exception ex) {
            System.out.println("[MusicPlayer] Erro em " + song.getName() + ": " + ex);
            ok = false;
        } finally {
            if (line != null) line.close();
            if (audio != null) audio.close();
        }
        finished(mine, ok);
    }

    private void applyVolume(byte[] data, int off, int len) {
        float gain = volume * volume; // curva mais natural para o ouvido
        for (int i = off; i + 1 < off + len; i += 2) {
            int s = (short) ((data[i] & 0xFF) | (data[i + 1] << 8));
            s = (int) (s * gain);
            data[i] = (byte) s;
            data[i + 1] = (byte) (s >> 8);
        }
    }
}
