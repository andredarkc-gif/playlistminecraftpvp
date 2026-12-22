package com.musica;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.Sys;
import org.lwjgl.input.Keyboard;

import java.awt.Desktop;
import java.io.File;

@Mod(modid = "musicplayer", name = "Music Player", version = "1.0.0",
        clientSideOnly = true, acceptableRemoteVersions = "*", acceptedMinecraftVersions = "[1.8.9]")
public class MusicMod {
    private File folder;
    private Toast toast;
    private Player player;
    private boolean started;

    private final KeyBinding pause = key("Tocar / pausar", Keyboard.KEY_P);
    private final KeyBinding next = key("Proxima musica", Keyboard.KEY_RIGHT);
    private final KeyBinding prev = key("Musica anterior", Keyboard.KEY_LEFT);
    private final KeyBinding up = key("Aumentar volume", Keyboard.KEY_UP);
    private final KeyBinding down = key("Diminuir volume", Keyboard.KEY_DOWN);
    private final KeyBinding open = key("Abrir pasta", Keyboard.KEY_O);
    private final KeyBinding reload = key("Recarregar pasta", Keyboard.KEY_R);
    private final KeyBinding pin = key("Fixar aviso na tela", Keyboard.KEY_H);

    private static KeyBinding key(String name, int code) {
        return new KeyBinding(name, code, "Music Player");
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        folder = new File(Minecraft.getMinecraft().mcDataDir, "musicas");
        folder.mkdirs();
        toast = new Toast();
        player = new Player(folder, toast);
        for (KeyBinding k : new KeyBinding[]{pause, next, prev, up, down, open, reload, pin}) {
            ClientRegistry.registerKeyBinding(k);
        }
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent e) {
        if (!started && e.phase == TickEvent.Phase.END) {
            started = true;
            player.reload();
            player.play(0);
        }
    }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent e) {
        if (pause.isPressed()) player.togglePause();
        if (next.isPressed()) player.skip(1);
        if (prev.isPressed()) player.skip(-1);
        if (up.isPressed()) player.changeVolume(0.1f);
        if (down.isPressed()) player.changeVolume(-0.1f);
        if (pin.isPressed()) toast.togglePin();
        if (open.isPressed()) openFolder();
        if (reload.isPressed()) {
            player.reload();
            player.play(0);
        }
    }

    @SubscribeEvent
    public void onRender(TickEvent.RenderTickEvent e) {
        if (e.phase == TickEvent.Phase.END) toast.draw();
    }

    /** Impede a musica do Minecraft de tocar por cima da sua. */
    @SubscribeEvent
    public void onSound(PlaySoundEvent e) {
        if (player.isPlaying() && e.name.startsWith("music.")) e.result = null;
    }

    private void openFolder() {
        try {
            Desktop.getDesktop().open(folder);
        } catch (Throwable t) {
            Sys.openURL("file://" + folder.getAbsolutePath());
        }
    }
}
