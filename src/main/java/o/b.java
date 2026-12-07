package o;

import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class b implements Runnable {
    private static final Pattern J = Pattern.compile("(\\S+) has joined \\((\\d+/\\d+)\\)!");
    private final Map<String, Object[]> w = new LinkedHashMap<>();
    private Minecraft m;

    public void run() {
        try {
            while ((m = Minecraft.getMinecraft()) == null) Thread.sleep(100);
        } catch (InterruptedException e) {
            return;
        }
        m.addScheduledTask(() -> {
            try {
                Field f = Loader.class.getDeclaredField("modController");
                f.setAccessible(true);
                Object c = f.get(Loader.instance());
                Field g = c.getClass().getDeclaredField("activeContainer");
                g.setAccessible(true);
                g.set(c, Loader.instance().getMinecraftModContainer());
                MinecraftForge.EVENT_BUS.register(this);
                g.set(c, null);
            } catch (Exception ignored) {
            }
        });
    }

    @SubscribeEvent(receiveCanceled = true)
    public void c(ClientChatReceivedEvent e) {
        if (e.type == 2 || m.thePlayer == null) return;
        Matcher x = J.matcher(EnumChatFormatting.getTextWithoutFormattingCodes(e.message.getUnformattedText()));
        if (x.matches() && !x.group(1).equalsIgnoreCase(m.thePlayer.getName()))
            w.put(x.group(1).toLowerCase(), new Object[]{x.group(2), System.currentTimeMillis(), m.theWorld});
    }

    @SubscribeEvent
    public void t(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END || w.isEmpty()) return;
        if (m.thePlayer == null || m.getNetHandler() == null) {
            w.clear();
            return;
        }
        long n = System.currentTimeMillis();
        Set<String> s = null;
        for (Iterator<Map.Entry<String, Object[]>> i = w.entrySet().iterator(); i.hasNext(); ) {
            Map.Entry<String, Object[]> x = i.next();
            Object[] v = x.getValue();
            if (n - (Long) v[1] < 1000) continue;
            i.remove();
            if (v[2] != m.theWorld) continue;
            if (s == null) {
                s = new HashSet<>();
                for (NetworkPlayerInfo p : m.getNetHandler().getPlayerInfoMap())
                    s.add(EnumChatFormatting.getTextWithoutFormattingCodes(p.getGameProfile().getName()).toLowerCase());
            }
            if (!s.contains(x.getKey()))
                m.thePlayer.addChatMessage(new ChatComponentText("\u00a7dPossible nick \u00a77joined (" + v[0] + ")"));
        }
    }
}
