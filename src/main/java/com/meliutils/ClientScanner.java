package com.meliutils;

import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.forgespi.language.IModInfo;

import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/** Revision del cliente (mejor esfuerzo): mods cargados, carpeta mods, argumentos de Java, classpath e hilos. */
public class ClientScanner {

    public static void handle(List<String> keywords) {
        Net.CH.sendToServer(new ScanReportPacket(scan(keywords)));
    }

    private static String hit(String text, List<String> kws) {
        if (text == null) return null;
        String t = text.toLowerCase(Locale.ROOT);
        for (String k : kws) if (!k.isBlank() && t.contains(k)) return k;
        return null;
    }

    private static void add(List<String> out, String where, String what, String kw) {
        String s = where + ":" + (what.length() > 60 ? what.substring(0, 60) : what) + " [" + kw + "]";
        if (out.size() < 20) out.add(s);
    }

    public static List<String> scan(List<String> keywords) {
        List<String> kws = new ArrayList<>();
        for (String k : keywords) kws.add(k.toLowerCase(Locale.ROOT));
        List<String> out = new ArrayList<>();

        try { // mods cargados
            for (IModInfo m : ModList.get().getMods()) {
                String all = m.getModId() + " " + m.getDisplayName() + " " + m.getOwningFile().getFile().getFileName();
                String k = hit(all, kws);
                if (k != null) add(out, "mod", m.getModId(), k);
            }
        } catch (Throwable ignored) { }

        try { // archivos en la carpeta mods
            Path mods = FMLPaths.MODSDIR.get();
            try (Stream<Path> s = Files.list(mods)) {
                s.forEach(f -> {
                    String k = hit(f.getFileName().toString(), kws);
                    if (k != null) add(out, "archivo", f.getFileName().toString(), k);
                });
            }
        } catch (Throwable ignored) { }

        try { // argumentos de la JVM (javaagent, etc.) y comando de arranque
            for (String a : ManagementFactory.getRuntimeMXBean().getInputArguments()) {
                String k = hit(a, kws);
                if (k != null) add(out, "jvm", a, k);
            }
            String k = hit(System.getProperty("sun.java.command"), kws);
            if (k != null) add(out, "cmd", "sun.java.command", k);
            String cp = hit(System.getProperty("java.class.path"), kws);
            if (cp != null) add(out, "classpath", "java.class.path", cp);
        } catch (Throwable ignored) { }

        try { // hilos de la JVM
            for (Thread t : Thread.getAllStackTraces().keySet()) {
                String k = hit(t.getName(), kws);
                if (k != null) add(out, "hilo", t.getName(), k);
            }
        } catch (Throwable ignored) { }

        return out;
    }
}
