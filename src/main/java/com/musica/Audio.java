package com.musica;

import javazoom.jl.decoder.Bitstream;
import javazoom.jl.decoder.Decoder;
import javazoom.jl.decoder.Header;
import javazoom.jl.decoder.SampleBuffer;
import paulscode.sound.SoundBuffer;
import paulscode.sound.codecs.CodecJOrbis;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.util.Arrays;
import java.util.Locale;

/** Transforma MP3, OGG ou WAV em blocos de som PCM de 16 bits. */
abstract class Audio {
    AudioFormat format;

    /** Proximo bloco de som, ou null quando a musica acaba. */
    abstract byte[] read() throws Exception;

    abstract void close();

    static boolean supported(File f) {
        String n = f.getName().toLowerCase(Locale.ROOT);
        return f.isFile() && (n.endsWith(".mp3") || n.endsWith(".ogg") || n.endsWith(".wav"));
    }

    static Audio open(File f) throws Exception {
        String n = f.getName().toLowerCase(Locale.ROOT);
        if (n.endsWith(".mp3")) return new Mp3(f);
        if (n.endsWith(".ogg")) return new Ogg(f);
        return new Wav(f);
    }

    private static class Mp3 extends Audio {
        private final Bitstream stream;
        private final Decoder decoder = new Decoder();

        Mp3(File f) throws Exception {
            stream = new Bitstream(new BufferedInputStream(new FileInputStream(f)));
        }

        byte[] read() throws Exception {
            Header header = stream.readFrame();
            if (header == null) return null;
            SampleBuffer out = (SampleBuffer) decoder.decodeFrame(header, stream);
            format = new AudioFormat(out.getSampleFrequency(), 16, out.getChannelCount(), true, false);
            short[] samples = out.getBuffer();
            byte[] bytes = new byte[out.getBufferLength() * 2];
            for (int i = 0; i < out.getBufferLength(); i++) {
                bytes[i * 2] = (byte) samples[i];
                bytes[i * 2 + 1] = (byte) (samples[i] >> 8);
            }
            stream.closeFrame();
            return bytes;
        }

        void close() {
            try { stream.close(); } catch (Exception ignored) { }
        }
    }

    private static class Ogg extends Audio {
        private final CodecJOrbis codec = new CodecJOrbis();

        Ogg(File f) throws Exception {
            if (!codec.initialize(f.toURI().toURL())) throw new Exception("OGG invalido");
        }

        byte[] read() {
            if (codec.endOfStream()) return null;
            SoundBuffer b = codec.read();
            if (b == null || b.audioData == null) return null;
            format = b.audioFormat;
            return Arrays.copyOf(b.audioData, b.audioData.length);
        }

        void close() {
            codec.cleanup();
        }
    }

    private static class Wav extends Audio {
        private final AudioInputStream in;

        Wav(File f) throws Exception {
            AudioInputStream raw = AudioSystem.getAudioInputStream(f);
            AudioFormat r = raw.getFormat();
            format = new AudioFormat(r.getSampleRate(), 16, r.getChannels(), true, false);
            in = AudioSystem.getAudioInputStream(format, raw);
        }

        byte[] read() throws Exception {
            byte[] buffer = new byte[4096];
            int n = in.read(buffer);
            return n < 0 ? null : Arrays.copyOf(buffer, n);
        }

        void close() {
            try { in.close(); } catch (Exception ignored) { }
        }
    }
}
