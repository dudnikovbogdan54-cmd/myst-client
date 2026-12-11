package dev.myst.client;
import dev.myst.client.render.MathUtil;
import dev.myst.client.render.Render2D;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import java.util.*;
public final class NotificationManager {
 private static final Deque<Entry> ENTRIES=new ArrayDeque<>();
 private static final class Entry{final String title,detail;final long created;float slide;Entry(String t,String d){title=t;detail=d;created=System.currentTimeMillis();}}
 private NotificationManager(){}
 public static void push(String module,boolean enabled){if(!dev.myst.client.module.ModuleManager.enabled("Notifications"))return;while(ENTRIES.size()>=5)ENTRIES.removeFirst();ENTRIES.addLast(new Entry(module,enabled?"Включён":"Выключен"));}
 public static void event(String title,String detail){if(dev.myst.client.module.ModuleManager.enabled("Notifications")){while(ENTRIES.size()>=5)ENTRIES.removeFirst();ENTRIES.addLast(new Entry(title,detail));}}
 public static void render(DrawContext c){if(!dev.myst.client.module.ModuleManager.enabled("Notifications"))return;MinecraftClient mc=MinecraftClient.getInstance();long now=System.currentTimeMillis();int y=42;Iterator<Entry> it=ENTRIES.iterator();while(it.hasNext()){Entry e=it.next();float age=(now-e.created)/2600f;if(age>=1){it.remove();continue;}float target=age<.12f?1f:age>.82f?0f:1f;e.slide=MathUtil.fastLerp(e.slide,target,14,1/60f);int w=142,h=34,x=mc.getWindow().getScaledWidth()-w-10+(int)((1-e.slide)*w);int a=(int)(225*Math.max(0,Math.min(1,e.slide)));Render2D.drawShadow(c,x,y,w,h,9,0x99000000,3,3);Render2D.drawRoundedRect(c,x,y,w,h,9,(a<<24)|0x111522);Render2D.drawRoundedRect(c,x+7,y+7,3,20,2,MathUtil.gradient((now%2400)/2400f,0xFF9B68FF,0xFF4EDCF2));c.drawText(mc.textRenderer,e.title,x+16,y+6,0xFFF5F2FF,false);c.drawText(mc.textRenderer,e.detail,x+16,y+19,0xFFB7B2C5,false);y+=39;}}
}
