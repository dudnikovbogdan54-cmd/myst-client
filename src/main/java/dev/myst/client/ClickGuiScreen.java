package dev.myst.client;

import dev.myst.client.module.*;
import dev.myst.client.module.Module;
import dev.myst.client.module.Module.*;
import dev.myst.client.render.Render2D;
import dev.myst.client.render.MathUtil;
import net.minecraft.client.gui.*;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import java.awt.Color;
import java.util.*;

public final class ClickGuiScreen extends Screen {
 private Category tab=Category.VISUALS;
 private int scroll,maxScroll;
 private double smooth;
 private Module binding;
 private int x,y,w,h,contentBottom;
 private Control dragging;
 private SafeTextField searchField;
 private SafeTextField nameProtectField;
 private String searchQuery="";
 private int sidebarWidth=146;
 private boolean scrollDragging;
 private double scrollDragY;
 private int scrollDragStart;

 private final List<Control> controls=new ArrayList<>();
 private static final int BG=0xF00D101A,CARD=0xFF171D2B,WHITE=0xFFF4F6FF,MUTED=0xFF929BB2,ACCENT=0xFF9B78FF,ACCENT_BLUE=0xFF579BFF;
 private record Control(Setting<?> setting,String kind,int x,int y,int w,int h){}
 public ClickGuiScreen(){super(Text.literal("Alox Visuals"));}
 @Override protected void init(){w=Math.min(620,Math.max(260,width-16));h=Math.min(390,Math.max(220,height-16));x=(width-w)/2;y=(height-h)/2;sidebarWidth=width<520?108:146;searchField=new SafeTextField(textRenderer,0,0,Math.max(72,w-sidebarWidth-34),22,Text.literal("Search modules"));searchField.setMaxLength(48);searchField.setPlaceholder(Text.literal("Поиск модулей..."));searchField.setText(searchQuery);searchField.setDrawsBackground(false);searchField.setTextShadow(false);searchField.setChangedListener(value->{searchQuery=value;scroll=0;smooth=0;});addDrawableChild(searchField);nameProtectField=new SafeTextField(textRenderer,0,0,120,20,Text.literal("Alox Visuals"));nameProtectField.setMaxLength(48);nameProtectField.setPlaceholder(Text.literal("Alox Visuals"));nameProtectField.setDrawsBackground(true);nameProtectField.setVisible(false);nameProtectField.setChangedListener(value->{Module m=ModuleManager.find("NameProtect");if(m!=null)for(Setting<?> st:m.settings())if(st instanceof StringSetting ss){ss.set(value);ConfigManager.save();}});addDrawableChild(nameProtectField);positionSearchField();}
 @Override protected void setInitialFocus(){setFocused(null);}
 private void positionSearchField(){if(searchField!=null){searchField.setX(x+sidebarWidth);searchField.setY(y+39);searchField.setWidth(Math.max(72,w-sidebarWidth-34));}}
 @Override public void render(DrawContext c,int mx,int my,float dt){
  c.fill(0,0,width,height,0x77000000);
  Render2D.drawShadow(c,x,y,w,h,15,0xAA000000,7,6);
  Render2D.drawRoundedRect(c,x,y,w,h,15,BG);
  Render2D.drawRoundedOutline(c,x,y,w,h,15,1,0xFF383744);
  Render2D.drawRoundedRect(c,x+14,y+14,36,36,10,ACCENT);
  Render2D.drawRoundedRect(c,x+14,y+47,36,2,1,ACCENT_BLUE);
  c.drawText(textRenderer,"A",x+27,y+27,WHITE,false);
  c.drawText(textRenderer,"ALOX VISUALS",x+60,y+16,WHITE,false);
  c.drawText(textRenderer,"MOBILE VISUAL CLIENT",x+60,y+29,MUTED,false);
  Category[] tabs={Category.VISUALS,Category.WORLD,Category.HUD,Category.MARKS,Category.SETTINGS};
  for(int i=0;i<tabs.length;i++){int yy=y+66+i*38;boolean a=tab==tabs[i];if(a)Render2D.drawRoundedRect(c,x+14,yy,sidebarWidth-28,31,8,0xFF242A3B);if(a)Render2D.drawRoundedRect(c,x+14,yy+5,3,21,2,MathUtil.gradient((System.currentTimeMillis()%5000)/5000f,ACCENT,ACCENT_BLUE));c.drawText(textRenderer,tabs[i].label(),x+27,yy+11,a?WHITE:MUTED,false);}
  int left=x+sidebarWidth,top=y+66,bottom=y+h-18;
  int contentRight=x+w-16,contentWidth=contentRight-left;
  Render2D.drawRoundedRect(c,left,y+38,contentWidth,23,8,0xFF202638);
  Render2D.drawRoundedOutline(c,left,y+38,contentWidth,23,8,1,0xFF35415B);
  c.drawText(textRenderer,tab.label().toUpperCase(Locale.ROOT),left,y+25,WHITE,false);
  c.enableScissor(left,top,x+w-16,bottom);
  controls.clear();if(nameProtectField!=null)nameProtectField.setVisible(false);
  int yy=top+4-(int)smooth;
  for(Module m:ModuleManager.all())if(m.category()==tab&&matchesSearch(m)){
   int settingsHeight=0;for(Setting<?> s:m.settings())settingsHeight+=s instanceof ColorSetting?58:s instanceof SliderSetting?38:s instanceof StringSetting?36:28;
   int ch=47+settingsHeight;
   Render2D.drawRoundedRect(c,left,yy,contentWidth,ch,10,CARD);
   c.drawText(textRenderer,m.name(),left+13,yy+9,WHITE,false);
   c.drawText(textRenderer,m.description(),left+13,yy+24,MUTED,false);
   Render2D.drawRoundedRect(c,x+w-70,yy+10,40,20,10,m.enabled()?ACCENT:0xFF44434E);
   Render2D.drawRoundedRect(c,x+w-(m.enabled()?48:68),yy+12,16,16,8,0xFFF7F5FC);
   int row=yy+43;
   for(Setting<?> setting:m.settings()){
    if(setting instanceof BooleanSetting b){
     c.drawText(textRenderer,setting.name(),left+13,row+5,WHITE,false);
     String val=b.get()?"ON":"OFF";int tw=textRenderer.getWidth(val);
     c.drawText(textRenderer,val,contentRight-18-tw,row+5,b.get()?0xFF8DE5B4:MUTED,false);
     controls.add(new Control(setting,"boolean",left+10,row,contentWidth-23,22));row+=28;
    }else if(setting instanceof ModeSetting mode){
     c.drawText(textRenderer,setting.name(),left+13,row+5,WHITE,false);
     String val=mode.get();int tw=textRenderer.getWidth(val);
     Render2D.drawRoundedRect(c,contentRight-18-tw-20,row,tw+18,21,7,0xFF302B3B);
     c.drawText(textRenderer,val,contentRight-9-tw,row+6,ACCENT,false);
     controls.add(new Control(setting,"mode",left+10,row,contentWidth-23,22));row+=28;
    }else if(setting instanceof StringSetting string){
     c.drawText(textRenderer,setting.name(),left+13,row+2,WHITE,false);
     nameProtectField.setVisible(true);nameProtectField.setX(left+13);nameProtectField.setY(row+15);nameProtectField.setWidth(Math.max(80,contentWidth-40));if(!nameProtectField.isFocused()&&!nameProtectField.getText().equals(string.get()))nameProtectField.setText(string.get());row+=36;
    }else if(setting instanceof SliderSetting slider){
     c.drawText(textRenderer,setting.name(),left+13,row+2,WHITE,false);
     String val=String.format(Locale.ROOT,"%.2f",slider.get());c.drawText(textRenderer,val,contentRight-18-textRenderer.getWidth(val),row+2,0xFFD6D0E2,false);
     int sx=left+13,sw=contentWidth-40,sy=row+21;
     Render2D.drawRoundedRect(c,sx,sy,sw,5,3,0xFF383442);
     float f=(float)((slider.get()-slider.min())/(slider.max()-slider.min()));
     Render2D.drawRoundedRect(c,sx,sy,Math.max(3,(int)(sw*f)),5,3,ACCENT);
     Render2D.drawRoundedRect(c,sx+(int)(sw*f)-5,sy-3,10,11,5,0xFFF6F1FF);
     controls.add(new Control(setting,"slider",sx,sy-10,sw,24));row+=38;
    }else if(setting instanceof ColorSetting color){
     c.drawText(textRenderer,setting.name(),left+13,row+2,WHITE,false);
     int selected=color.get();
     Render2D.drawRoundedRect(c,left+contentWidth-23,row,17,17,9,selected);
     c.drawText(textRenderer,String.format("#%08X",selected),left+contentWidth,row+5,0xFFD6D0E2,false);
     int hx=left+13,hw=contentWidth-40,hy=row+25;
     for(int i=0;i<24;i++){int col=Color.HSBtoRGB(i/24f,1,1)|0xFF000000;int sx=hx+i*hw/24;Render2D.drawRoundedRect(c,sx,hy,Math.max(2,hw/24+1),7,3,col);}
     float[] hsb=Color.RGBtoHSB((selected>>16)&255,(selected>>8)&255,selected&255,null);
     int hxPos=hx+(int)(hsb[0]*hw);Render2D.drawRoundedOutline(c,hxPos-3,hy-2,6,11,3,1,0xFFFFFFFF);
     int ay=hy+13;Render2D.drawRoundedRect(c,hx,ay,hw,6,3,0xFF484650);
     Render2D.drawRoundedRect(c,hx,ay,(int)(hw*((selected>>>24)&255)/255f),6,3,selected|0xFF000000);
     controls.add(new Control(setting,"hue",hx,hy-7,hw,21));
     controls.add(new Control(setting,"alpha",hx,ay-7,hw,21));
     row+=58;
    }
   }
   yy+=ch+9;
  }
  contentBottom=yy;
  maxScroll=Math.max(0,contentBottom-(bottom-4));
  scroll=Math.max(0,Math.min(scroll,maxScroll));
  c.disableScissor();
  smooth+=(scroll-smooth)*.28;
  Render2D.drawRoundedRect(c,x+w-144,y+h-43,126,27,8,0xFF222A40);
  c.drawText(textRenderer,"HUD EDITOR",x+w-129,y+h-33,WHITE,false);
  c.drawText(textRenderer,"RIGHT SHIFT • ESC",x+18,y+h-31,MUTED,false);
  super.render(c,mx,my,dt);
 }
 private void updateControl(Control control,double mouseX){
  double f=Math.max(0,Math.min(1,(mouseX-control.x())/Math.max(1.0,control.w())));
  Setting<?> s=control.setting();
  if(s instanceof SliderSetting slider){slider.set(slider.min()+f*(slider.max()-slider.min()));if("Size".equalsIgnoreCase(slider.name()))CustomCrosshair.setSize((int)Math.round(slider.get()));}
  else if(s instanceof ColorSetting color){
   int old=color.get();int a=(old>>>24)&255,r=(old>>>16)&255,g=(old>>>8)&255,b=old&255;
   float[] hsb=Color.RGBtoHSB(r,g,b,null);
   if(control.kind().equals("hue")){int rgb=Color.HSBtoRGB((float)f,Math.max(.55f,hsb[1]),Math.max(.65f,hsb[2]));color.set((a<<24)|(rgb&0xFFFFFF));}
   else color.set(((int)(f*255)<<24)|(old&0xFFFFFF));
   CustomCrosshair.setColor(color.get());
  }
  ConfigManager.save();
 }
 @Override public boolean mouseClicked(Click click,boolean dbl){
  int mx=(int)click.x(),my=(int)click.y();
  int left=x+sidebarWidth,top=y+66,bottom=y+h-18;
  if(searchField!=null&&searchField.isFocused()&&!searchField.isMouseOver(click.x(),click.y())){searchField.setFocused(false);setFocused(null);}
  if(click.button()==0){
   if(mx>=x+w-150&&my>=y+h-48){client.setScreen(new HudEditorScreen());return true;}
   for(Control control:controls)if(mx>=control.x()&&mx<=control.x()+control.w()&&my>=control.y()&&my<=control.y()+control.h()){
    if(control.kind().equals("slider")||control.kind().equals("hue")||control.kind().equals("alpha")){dragging=control;updateControl(control,mx);return true;}
    if(control.setting() instanceof BooleanSetting b)b.toggle();
    else if(control.setting() instanceof ModeSetting mode)mode.next();
    ConfigManager.save();return true;
   }
   Category[] tabs={Category.VISUALS,Category.WORLD,Category.HUD,Category.MARKS,Category.SETTINGS};
   for(int i=0;i<tabs.length;i++)if(mx>=x+10&&mx<=x+sidebarWidth-10&&my>=y+64+i*38&&my<=y+95+i*38){tab=tabs[i];scroll=0;smooth=0;return true;}
   int yy=y+70-(int)smooth;
   for(Module m:ModuleManager.all())if(m.category()==tab&&matchesSearch(m)){int sh=0;for(Setting<?> s:m.settings())sh+=s instanceof ColorSetting?58:s instanceof SliderSetting?38:s instanceof StringSetting?36:28;int ch=47+sh;
    if(mx>=left&&mx<=x+w-16&&my>=yy&&my<=yy+ch){
     if(binding==m){binding=null;return true;}
     if(mx>x+w-78&&my<yy+40){m.toggle();ConfigManager.save();return true;}
     if(my<yy+40&&mx>left+100){m.toggle();ConfigManager.save();return true;}
     if(my<yy+42){binding=m;return true;}
    }yy+=ch+9;
   }
  }
  if(nameProtectField!=null&&nameProtectField.isVisible()&&nameProtectField.isMouseOver(click.x(),click.y()))return super.mouseClicked(click,dbl);
  if(click.button()==0&&mx>=left&&mx<=x+w-16&&my>=top&&my<=bottom){scrollDragging=true;scrollDragY=my;scrollDragStart=scroll;return true;}
  return super.mouseClicked(click,dbl);
 }
 @Override public boolean mouseDragged(Click click,double dx,double dy){if(dragging!=null&&click.button()==0){updateControl(dragging,click.x());return true;}if(scrollDragging&&click.button()==0){scroll=Math.max(0,Math.min(maxScroll,scrollDragStart+(int)(scrollDragY-click.y())));return true;}return super.mouseDragged(click,dx,dy);}
 @Override public boolean mouseReleased(Click click){if(dragging!=null){dragging=null;ConfigManager.save();return true;}if(scrollDragging){scrollDragging=false;return true;}return super.mouseReleased(click);}
 @Override public boolean keyPressed(KeyInput input){int key=input.key();if(binding!=null){binding.keyCode(key==GLFW.GLFW_KEY_ESCAPE||key==GLFW.GLFW_KEY_DELETE?0:key);binding=null;ConfigManager.save();return true;}if(key==GLFW.GLFW_KEY_ESCAPE){if(searchField!=null&&searchField.isFocused()){searchField.setFocused(false);setFocused(null);return true;}close();return true;}return super.keyPressed(input);}
 @Override public boolean charTyped(CharInput input){int cp=input.codepoint();if(binding!=null)return true;if(cp<0x20||cp==0x7F||!Character.isValidCodePoint(cp))return searchField!=null&&searchField.isFocused();return super.charTyped(input);}
 @Override public boolean mouseScrolled(double mx,double my,double hx,double vy){scroll=Math.max(0,Math.min(maxScroll,scroll-(int)(vy*34)));return true;}
 private boolean matchesSearch(Module module){if(searchQuery==null||searchQuery.isBlank())return true;String q=searchQuery.toLowerCase(Locale.ROOT);return module.name().toLowerCase(Locale.ROOT).contains(q)||module.description().toLowerCase(Locale.ROOT).contains(q);}
 private static final class SafeTextField extends TextFieldWidget{SafeTextField(net.minecraft.client.font.TextRenderer renderer,int x,int y,int width,int height,Text message){super(renderer,x,y,width,height,message);}@Override public boolean charTyped(CharInput input){int cp=input.codepoint();if(cp<0x20||cp==0x7F||!Character.isValidCodePoint(cp))return false;return super.charTyped(input);}}
 @Override public void resize(int width,int height){super.resize(width,height);positionSearchField();}
 @Override public boolean shouldPause(){return false;}
}
