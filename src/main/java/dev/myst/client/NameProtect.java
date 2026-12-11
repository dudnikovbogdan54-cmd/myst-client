package dev.myst.client;
import dev.myst.client.module.Module;
import dev.myst.client.module.ModuleManager;
public final class NameProtect {
 private NameProtect(){}
 public static String replacement(){Module m=ModuleManager.find("NameProtect");if(m==null)return "Alox Visuals";for(Module.Setting<?> s:m.settings())if(s instanceof Module.StringSetting value)return value.get().isBlank()?"Alox Visuals":value.get();return "Alox Visuals";}
 public static boolean enabled(){Module m=ModuleManager.find("NameProtect");return m!=null&&m.enabled();}
 public static String apply(String original){return enabled()?replacement():original;}
}
