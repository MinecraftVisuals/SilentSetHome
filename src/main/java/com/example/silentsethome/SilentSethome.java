package com.example.silentsethome;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SilentSethome implements ClientModInitializer {

    // Matches "sethome" or "sethome <number>", any capitalization
    private static final Pattern SETHOME_CMD =
            Pattern.compile("^sethome(?:\\s+(\\d{1,2}))?\\s*$", Pattern.CASE_INSENSITIVE);

    // Matches the server reply, e.g. "Home set." / "Home 5 set!"
    // Change this if your server words it differently
    private static final Pattern HOME_SET_MSG =
            Pattern.compile("home.*\\bset\\b", Pattern.CASE_INSENSITIVE);

    private static final long WINDOW_MS = 3000;
    private static volatile long suppressUntil = 0;

    @Override
    public void onInitializeClient() {
        // Fires when YOU send a command (no leading slash)
        ClientSendMessageEvents.COMMAND.register(command -> {
            Matcher m = SETHOME_CMD.matcher(command.trim());
            if (!m.matches()) return;

            String num = m.group(1);
            if (num != null) {
                int n = Integer.parseInt(num);
                if (n < 1 || n > 90) return;
            }
            suppressUntil = System.currentTimeMillis() + WINDOW_MS;
        });

        // Fires for every incoming server message. Return false to hide it.
        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> {
            if (System.currentTimeMillis() > suppressUntil) return true;

            if (HOME_SET_MSG.matcher(message.getString()).find()) {
                suppressUntil = 0;
                return false;
            }
            return true;
        });
    }
}
