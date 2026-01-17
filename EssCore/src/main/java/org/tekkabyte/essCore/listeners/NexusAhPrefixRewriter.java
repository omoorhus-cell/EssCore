package org.tekkabyte.essCore.listeners;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.WrappedChatComponent;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.chat.ComponentSerializer;
import org.bukkit.plugin.Plugin;

import java.util.Locale;
import java.util.regex.Pattern;

public final class NexusAhPrefixRewriter {

    private static final String PREFIX = "§x§5§3§C§F§F§F§lAUCTION-HOUSE§7";
    private static final Pattern PREFIX_PATTERN = Pattern.compile(
            "(?i)(?:§[0-9A-FK-ORa-fk-orx])*(?:\\[)(?:§[0-9A-FK-ORa-fk-orx])*AuctionHouse(?:§[0-9A-FK-ORa-fk-orx])*(?:\\])"
    );

    private final Plugin plugin;

    public NexusAhPrefixRewriter(Plugin plugin) {
        this.plugin = plugin;
    }

    public void register() {
        ProtocolManager pm = ProtocolLibrary.getProtocolManager();
        pm.addPacketListener(new PacketAdapter(plugin, PacketType.Play.Server.SYSTEM_CHAT, PacketType.Play.Server.CHAT) {
            @Override
            public void onPacketSending(PacketEvent event) {
                rewrite(event);
            }
        });
    }

    private void rewrite(PacketEvent event) {
        WrappedChatComponent comp = event.getPacket().getChatComponents().readSafely(0);
        if (comp == null) return;

        String json = comp.getJson();
        if (json == null || !json.contains("AuctionHouse")) return;

        BaseComponent[] components;
        try {
            components = ComponentSerializer.parse(json);
        } catch (Throwable t) {
            return;
        }

        String legacy = TextComponent.toLegacyText(components);

        String lower = legacy.toLowerCase(Locale.ROOT);
        if (lower.startsWith("<") || lower.contains("<") || lower.contains(">")) return;
        if (!lower.contains("not sellable on the ah")
                && !lower.contains("expired auctions")
                && !lower.contains("to retrieve")
                && !lower.contains("listed")
                && !lower.contains("auction")
                && !lower.contains("ah")) {
            return;
        }

        String replaced = PREFIX_PATTERN.matcher(legacy).replaceAll(PREFIX);
        if (replaced.equals(legacy)) return;

        BaseComponent[] out = TextComponent.fromLegacyText(replaced);
        String outJson = ComponentSerializer.toString(out);

        event.getPacket().getChatComponents().write(0, WrappedChatComponent.fromJson(outJson));
    }
}