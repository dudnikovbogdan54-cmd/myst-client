package dev.myst.client;
import dev.myst.client.module.Module;
import dev.myst.client.module.ModuleManager;
import dev.myst.client.render.MathUtil;
import dev.myst.client.render.Render2D;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.LivingEntity;
import java.util.*;
import java.util.Locale;
public final class HudManager {
 private static boolean ready; private static float alpha,hp=1,damage=1;
 private static final Map<String,Float> LIST_ANIM=new HashMap<>();
 private HudManager(){}
 public static void initialize(){if(ready)return;ready=true;HudRenderCallback.EVENT.register((ctx,tick)->render(ctx));}
 private static int[] pos(String id,int x,int y){return ConfigManager.HUD.computeIfAbsent(id,k->new int[]{x,y});}
 private static float scale(String id){return MathUtil.clamp(ConfigManager.HUD_SCALE.getOrDefault(id,1f),.5f,2.5f);}
 private static void begin(DrawContext c,int[] p,float s){c.getMatrices().push();c.getMatrices().translate(p[0],p[1],0);c.getMatrices().scale(s,s,1);}
 private static void end(DrawContext c){c.getMatrices().pop();}
 public static void render(DrawContext c){
  MinecraftClient mc=MinecraftClient.getInstance();if(mc.player==null||mc.world==null||mc.options.hudHidden)return;
  if(ModuleManager.enabled("Watermark")){int[] p=pos("watermark",8,8);float z=scale("watermark");String s="ALOX VISUALS  •  "+NameProtect.apply(mc.player.getName().getString())+"  •  "+mc.getCurrentFps()+" FPS  •  "+ping(mc)+" ms";int w=mc.textRenderer.getWidth(s)+18;begin(c,p,z);Render2D.drawShadow(c,0,0,w,22,11,0x99000000,4,4);Render2D.drawRoundedRect(c,0,0,w,22,11,0xEB111217);Render2D.drawRoundedRect(c,8,18,w-16,2,1,MathUtil.gradient((System.currentTimeMillis()%4000)/4000f,0xFF9B68FF,0xFF4EDCF2));c.drawText(mc.textRenderer,s,9,7,0xFFF4F1FF,false);end(c);}
  if(ModuleManager.enabled("Info HUD")){int[] p=pos("info",8,36);begin(c,p,scale("info"));String[] a={"X "+fmt(mc.player.getX()),"Y "+fmt(mc.player.getY()),"Z "+fmt(mc.player.getZ()),String.format(Locale.ROOT,"%.2f b/s",Math.hypot(mc.player.getVelocity().x,mc.player.getVelocity().z)*20),direction(mc.player.getYaw())};int x=0;for(String v:a){int w=mc.textRenderer.getWidth(v)+16;Render2D.drawRoundedRect(c,x,0,w,20,10,0xD9111219);c.drawText(mc.textRenderer,v,x+8,6,0xFFEDEAF5,false);x+=w+5;}end(c);}
  renderArrayList(c,mc);renderTarget(c,mc);NotificationManager.render(c);
 }
 private static void renderArrayList(DrawContext c,MinecraftClient mc){if(!ModuleManager.enabled("ArrayList"))return;List<Module> active=new ArrayList<>();for(Module m:ModuleManager.all())if(m.enabled()&&!m.name().equals("ArrayList")&&!m.name().equals("Notifications"))active.add(m);active.sort((a,b)->Integer.compare(mc.textRenderer.getWidth(b.name()),mc.textRenderer.getWidth(a.name())));int y=8;Set<String> seen=new HashSet<>();long now=System.currentTimeMillis();for(Module m:active){seen.add(m.name());float v=LIST_ANIM.getOrDefault(m.name(),0f);v=MathUtil.fastLerp(v,1,13,1/60f);LIST_ANIM.put(m.name(),v);int w=mc.textRenderer.getWidth(m.name())+17;int x=mc.getWindow().getScaledWidth()-8-w;int px=x+(int)((1-v)*(w+8));Render2D.drawRoundedRect(c,px,y,w,19,6,0xD9161722);Render2D.drawRoundedRect(c,px+w-3,y+3,2,13,1,MathUtil.gradient((now%3200)/3200f,0xFF9B68FF,0xFF4EDCF2));c.drawText(mc.textRenderer,m.name(),px+7,y+6,0xFFF2EEFF,false);y+=21;}for(String key:new ArrayList<>(LIST_ANIM.keySet()))if(!seen.contains(key)){float v=MathUtil.fastLerp(LIST_ANIM.get(key),0,13,1/60f);if(v<.025f)LIST_ANIM.remove(key);else LIST_ANIM.put(key,v);}}
 private static void renderTarget(DrawContext c,MinecraftClient mc){LivingEntity t=mc.targetedEntity instanceof LivingEntity e&&e.isAlive()?e:null;alpha=MathUtil.fastLerp(alpha,t==null?0:1,10,1/60f);if(!ModuleManager.enabled("Target HUD")||alpha<.02f)return;int[] p=pos("target",mc.getWindow().getScaledWidth()/2+18,mc.getWindow().getScaledHeight()/2+20);float z=scale("target");begin(c,p,z);String name=t==null?"":t.getName().getString();float h=t==null?0:t.getHealth()/Math.max(1,t.getMaxHealth());if(t!=null){if(h<hp)damage=hp;hp=MathUtil.fastLerp(hp,h,12,1/60f);damage=MathUtil.fastLerp(damage,h,3,1/60f);}int w=178;Render2D.drawShadow(c,0,0,w,64,10,0x99000000,4,4);Render2D.drawRoundedRect(c,0,0,w,64,10,0xEB111217);Render2D.drawRoundedRect(c,6,6,36,40,8,0xFF292333);if(t!=null){c.enableScissor(7,7,41,46);try{InventoryScreen.drawEntity(c,7,7,41,46,20,0.0625f,0,0,t);}finally{c.disableScissor();}}else c.drawText(mc.textRenderer,"?",20,21,0xFFFFFFFF,false);c.drawText(mc.textRenderer,name.isEmpty()?"No target":name,48,8,0xFFF5F2FF,false);String stats=t==null?"":String.format(Locale.ROOT,"%.1f HP  •  %d armor  •  %.1f m",t.getHealth(),t.getArmor(),mc.player.distanceTo(t));c.drawText(mc.textRenderer,stats,48,22,0xFFBEB7CA,false);Render2D.drawRoundedRect(c,48,39,120,6,3,0xFF393342);Render2D.drawRoundedRect(c,48,39,(int)(120*Math.max(0,Math.min(1,damage))),6,3,0xFFB65D79);Render2D.drawRoundedRect(c,48,39,(int)(120*Math.max(0,Math.min(1,hp))),6,3,0xFF7DE0B2);end(c);}
 private static int ping(MinecraftClient c){var n=c.getNetworkHandler();var e=n==null?null:n.getPlayerListEntry(c.player.getUuid());return e==null?0:e.getLatency();}
 private static String fmt(double n){return String.format(Locale.ROOT,"%.1f",n);}
 private static String direction(float y){return new String[]{"S","W","N","E"}[Math.floorMod((int)Math.floor(y/90+0.5),4)];}
}