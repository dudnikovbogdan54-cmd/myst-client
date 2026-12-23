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
 private Module selected;
 private int scroll,maxScroll;
 private double smooth;
 private Module binding;
 private int x,y,w,h,sidebarWidth,mainLeft,mainWidth,panelLeft,panelWidth;
 private Control dragging;
 private SafeTextField searchField,stringField;
 private String searchQuery="";
 private boolean scrollDragging;
 private double scrollDragY;
 private int scrollDragStart;
 private final List<Control> controls=new ArrayList<>();
 private static final int BG=0xF0081420,CARD=0xFF102536,WHITE=0xFFF1FAFF,MUTED=0xFF91B5C8,ACCENT=0xFF19C8D8,ACCENT_BLUE=0xFF2878D8;
 private record Control(Setting<?> setting,String kind,int x,int y,int w,int h){}
 public ClickGuiScreen(){super(Text.literal("Alox Visuals"));}
 @Override protected void init(){
  w=Math.min(760,Math.max(260,width-16));h=Math.min(440,Math.max(220,height-16));x=(width-w)/2;y=(height-h)/2;
  sidebarWidth=width<420?82:width<600?112:150;
  mainLeft=x+sidebarWidth+12;mainWidth=w-sidebarWidth-24;
  boolean compact=width<600;
  panelWidth=compact?mainWidth:Math.min(250,Math.max(190,w/3));
  panelLeft=compact?mainLeft: x+w-panelWidth-14;
  if(!compact)mainWidth=panelLeft-mainLeft-12;
  searchField=new SafeTextField(textRenderer,mainLeft,y+39,Math.max(60,mainWidth),22,Text.literal("Поиск модулей"));
  searchField.setMaxLength(48);searchField.setPlaceholder(Text.literal("Поиск модулей..."));searchField.setText(searchQuery);
  searchField.setDrawsBackground(false);searchField.setTextShadow(false);
  searchField.setChangedListener(value->{searchQuery=value;scroll=0;smooth=0;});
  addDrawableChild(searchField);
  stringField=new SafeTextField(textRenderer,0,0,100,22,Text.literal("Значение"));
  stringField.setMaxLength(48);stringField.setPlaceholder(Text.literal("Введите значение"));stringField.setVisible(false);
  stringField.setChangedListener(value->{if(selected!=null)for(Setting<?> s:selected.settings())if(s instanceof StringSetting ss){ss.set(value);ConfigManager.save();}});
  addDrawableChild(stringField);
 }
 @Override protected void setInitialFocus(){setFocused(null);}
 @Override public void render(DrawContext c,int mx,int my,float dt){
  c.fill(0,0,width,height,0x77000000);
  Render2D.drawShadow(c,x,y,w,h,16,0xCC000000,8,7);
  Render2D.drawRoundedRect(c,x,y,w,h,16,BG);
  Render2D.drawRoundedOutline(c,x,y,w,h,16,1,0xFF24536B);
  // Brand header
  Render2D.drawRoundedRect(c,x+14,y+13,36,36,11,MathUtil.gradient((System.currentTimeMillis()%6000)/6000f,ACCENT,ACCENT_BLUE));
  c.drawText(textRenderer,"A",x+27,y+26,WHITE,false);
  c.drawText(textRenderer,"ALOX VISUALS",x+59,y+15,WHITE,false);
  c.drawText(textRenderer,"OCEANIC INTERFACE",x+59,y+29,MUTED,false);
  // Left navigation
  Category[] tabs={Category.VISUALS,Category.WORLD,Category.HUD,Category.MARKS,Category.SETTINGS};
  String[] labels={"Визуалы","Мир","HUD","Метки","Настройки"};
  for(int i=0;i<tabs.length;i++){
   int yy=y+65+i*38;boolean active=tab==tabs[i];
   if(active){Render2D.drawRoundedRect(c,x+10,yy,sidebarWidth-18,31,9,0xFF15364A);Render2D.drawRoundedRect(c,x+10,yy+5,3,21,2,MathUtil.gradient((System.currentTimeMillis()%5000)/5000f,ACCENT,ACCENT_BLUE));}
   c.drawText(textRenderer,labels[i],x+20,yy+11,active?WHITE:MUTED,false);
  }
  boolean compact=width<600;
  if(searchField!=null)searchField.setVisible(!(compact&&selected!=null));
  int top=y+65,bottom=y+h-48;
  controls.clear();
  if(stringField!=null)stringField.setVisible(false);
  if(compact&&selected!=null){
   drawSettings(c,top,bottom,true);
  }else{
   drawModuleList(c,top,bottom);
   if(!compact)drawSettings(c,top,bottom,false);
  }
  // Footer
  Render2D.drawRoundedRect(c,x+12,y+h-36,w-24,24,8,0xFF102D40);
  c.drawText(textRenderer,compact&&selected!=null?"‹ НАЗАД":"RIGHT SHIFT  •  ESC",x+22,y+h-28,MUTED,false);
  c.drawText(textRenderer,"HUD EDITOR",x+w-100,y+h-28,ACCENT,false);
  super.render(c,mx,my,dt);
 }
 private void drawModuleList(DrawContext c,int top,int bottom){
  int right=mainLeft+mainWidth;
  Render2D.drawRoundedRect(c,mainLeft,y+38,mainWidth,23,8,0xFF102D40);
  c.drawText(textRenderer,tab.label().toUpperCase(Locale.ROOT),mainLeft,y+25,WHITE,false);
  c.enableScissor(mainLeft,top,right,bottom);
  int yy=top+4-(int)smooth;
  for(Module m:ModuleManager.all())if(m.category()==tab&&matchesSearch(m)){
   Render2D.drawRoundedRect(c,mainLeft,yy,mainWidth,48,10,CARD);
   Render2D.drawRoundedRect(c,mainLeft+8,yy+9,28,28,8,m.enabled()?0xFF174E60:0xFF1A2C3A);
   c.drawText(textRenderer,iconFor(m),mainLeft+17,yy+18,m.enabled()?ACCENT: MUTED,false);
   int maxText=Math.max(30,mainWidth-82);
   String name=trim(m.name(),maxText);
   c.drawText(textRenderer,name,mainLeft+43,yy+9,WHITE,false);
   c.drawText(textRenderer,trim(m.description(),maxText),mainLeft+43,yy+25,MUTED,false);
   int sx=mainLeft+mainWidth-39;
   Render2D.drawRoundedRect(c,sx,yy+14,30,17,9,m.enabled()?ACCENT:0xFF40505B);
   Render2D.drawRoundedRect(c,sx+(m.enabled()?15:2),yy+16,13,13,7,0xFFF4FAFC);
   if(selected==m)Render2D.drawRoundedOutline(c,mainLeft,yy,mainWidth,48,10,1,ACCENT);
   yy+=56;
  }
  contentBottom=yy;maxScroll=Math.max(0,contentBottom-(bottom-4));scroll=Math.max(0,Math.min(scroll,maxScroll));
  c.disableScissor();smooth+=(scroll-smooth)*.28;
 }
 private void drawSettings(DrawContext c,int top,int bottom,boolean compact){
  int px=compact?mainLeft:panelLeft,pw=compact?mainWidth:panelWidth;
  if(compact){
   Render2D.drawRoundedRect(c,px,y+38,pw,23,8,0xFF102D40);
   c.drawText(textRenderer,"‹  МОДУЛЬ",px+8,y+25,ACCENT,false);
  }else{
   Render2D.drawRoundedRect(c,px,y+38,pw,23,8,0xFF102D40);
   c.drawText(textRenderer,"НАСТРОЙКИ",px,y+25,WHITE,false);
  }
  if(selected==null){
   Render2D.drawRoundedRect(c,px,top,pw,bottom-top,11,0x99152B3A);
   c.drawText(textRenderer,"Выбери модуль",px+14,top+18,WHITE,false);
   c.drawText(textRenderer,"Нажми на карточку,",px+14,top+39,MUTED,false);
   c.drawText(textRenderer,"чтобы открыть параметры.",px+14,top+52,MUTED,false);
   return;
  }
  Render2D.drawRoundedRect(c,px,top,pw,bottom-top,11,0xCC102536);
  Render2D.drawRoundedRect(c,px+12,top+12,34,34,10,selected.enabled()?0xFF174E60:0xFF203746);
  c.drawText(textRenderer,iconFor(selected),px+24,top+23,ACCENT,false);
  c.drawText(textRenderer,trim(selected.name(),pw-70),px+55,top+14,WHITE,false);
  c.drawText(textRenderer,selected.enabled()?"Включён":"Выключен",px+55,top+29,selected.enabled()?0xFF8DE5B4:MUTED,false);
  int row=top+57;
  Render2D.drawRoundedRect(c,px+12,row,pw-24,25,8,selected.enabled()?0xFF174E60:0xFF263B49);
  c.drawText(textRenderer,selected.enabled()?"ОТКЛЮЧИТЬ":"ВКЛЮЧИТЬ",px+22,row+8,WHITE,false);
  controls.add(new Control(null,"module-toggle",px+12,row,pw-24,25));row+=36;
  c.enableScissor(px+6,row,px+pw-6,bottom-7);
  for(Setting<?> setting:selected.settings()){
   if(row>bottom-30)break;
   if(setting instanceof BooleanSetting b){
    c.drawText(textRenderer,setting.name(),px+14,row+5,WHITE,false);
    String val=b.get()?"ВКЛ":"ВЫКЛ";int tw=textRenderer.getWidth(val);
    c.drawText(textRenderer,val,px+pw-16-tw,row+5,b.get()?0xFF8DE5B4:MUTED,false);
    controls.add(new Control(setting,"boolean",px+10,row,pw-20,23));row+=30;
   }else if(setting instanceof ModeSetting mode){
    c.drawText(textRenderer,setting.name(),px+14,row+5,WHITE,false);
    String val=mode.get();int tw=textRenderer.getWidth(val);
    Render2D.drawRoundedRect(c,px+pw-20-tw-12,row,pw>170?tw+12:Math.min(tw+12,pw/2),22,7,0xFF17465A);
    c.drawText(textRenderer,trim(val,pw/2),px+pw-16-tw,row+6,ACCENT,false);
    controls.add(new Control(setting,"mode",px+10,row,pw-20,23));row+=30;
   }else if(setting instanceof StringSetting ss){
    c.drawText(textRenderer,setting.name(),px+14,row+2,WHITE,false);
    stringField.setVisible(true);stringField.setX(px+13);stringField.setY(row+17);stringField.setWidth(Math.max(60,pw-38));
    if(!stringField.isFocused()&&!stringField.getText().equals(ss.get()))stringField.setText(ss.get());
    row+=45;
   }else if(setting instanceof SliderSetting sl){
    c.drawText(textRenderer,setting.name(),px+14,row+2,WHITE,false);
    String val=String.format(Locale.ROOT,"%.2f",sl.get());
    c.drawText(textRenderer,val,px+pw-16-textRenderer.getWidth(val),row+2,MUTED,false);
    int sx=px+14,sw=pw-28,sy=row+22;
    Render2D.drawRoundedRect(c,sx,sy,sw,5,3,0xFF21465A);
    float f=(float)((sl.get()-sl.min())/(sl.max()-sl.min()));
    Render2D.drawRoundedRect(c,sx,sy,Math.max(3,(int)(sw*f)),5,3,ACCENT);
    Render2D.drawRoundedRect(c,sx+(int)(sw*f)-5,sy-3,10,11,5,0xFFF6F1FF);
    controls.add(new Control(setting,"slider",sx,sy-9,sw,23));row+=39;
   }else if(setting instanceof ColorSetting color){
    c.drawText(textRenderer,setting.name(),px+14,row+2,WHITE,false);
    int selectedColor=color.get();
    Render2D.drawRoundedRect(c,px+pw-31,row,17,17,8,selectedColor);
    c.drawText(textRenderer,String.format("#%08X",selectedColor),px+14,row+19,MUTED,false);
    int hx=px+14,hw=pw-28,hy=row+38;
    for(int i=0;i<24;i++){int col=Color.HSBtoRGB(i/24f,1,1)|0xFF000000;int sx=hx+i*hw/24;Render2D.drawRoundedRect(c,sx,hy,Math.max(2,hw/24+1),7,3,col);}
    float[] hsb=Color.RGBtoHSB((selectedColor>>16)&255,(selectedColor>>8)&255,selectedColor&255,null);
    int hxPos=hx+(int)(hsb[0]*hw);Render2D.drawRoundedOutline(c,hxPos-3,hy-2,6,11,3,1,0xFFFFFFFF);
    int ay=hy+13;Render2D.drawRoundedRect(c,hx,ay,hw,6,3,0xFF2A6277);
    Render2D.drawRoundedRect(c,hx,ay,(int)(hw*((selectedColor>>>24)&255)/255f),6,3,selectedColor|0xFF000000);
    controls.add(new Control(setting,"hue",hx,hy-7,hw,21));controls.add(new Control(setting,"alpha",hx,ay-7,hw,21));row+=63;
   }
  }
  c.disableScissor();
 }
 private String iconFor(Module m){return m.enabled()?"•":"+";}
 private String trim(String s,int max){if(s==null)return "";if(textRenderer.getWidth(s)<=max)return s;while(!s.isEmpty()&&textRenderer.getWidth(s+"…")>max)s=s.substring(0,s.length()-1);return s+"…";}
 private void updateControl(Control control,double mouseX){
  double f=Math.max(0,Math.min(1,(mouseX-control.x())/Math.max(1.0,control.w())));
  Setting<?> s=control.setting();
  if(s instanceof SliderSetting slider){slider.set(slider.min()+f*(slider.max()-slider.min()));if("Size".equalsIgnoreCase(slider.name()))CustomCrosshair.setSize((int)Math.round(slider.get()));}
  else if(s instanceof ColorSetting color){
   int old=color.get(),a=(old>>>24)&255,r=(old>>>16)&255,g=(old>>>8)&255,b=old&255;
   float[] hsb=Color.RGBtoHSB(r,g,b,null);
   if(control.kind().equals("hue")){int rgb=Color.HSBtoRGB((float)f,Math.max(.55f,hsb[1]),Math.max(.65f,hsb[2]));color.set((a<<24)|(rgb&0xFFFFFF));}
   else color.set(((int)(f*255)<<24)|(old&0xFFFFFF));
   CustomCrosshair.setColor(color.get());
  }
  ConfigManager.save();
 }
 @Override public boolean mouseClicked(Click click,boolean dbl){
  int mx=(int)click.x(),my=(int)click.y();
  if(searchField!=null&&searchField.isFocused()&&!searchField.isMouseOver(click.x(),click.y())){searchField.setFocused(false);setFocused(null);}
  if(click.button()==0){
   if(mx>=x+w-110&&my>=y+h-40){client.setScreen(new HudEditorScreen());return true;}
   if(width<600&&selected!=null&&mx>=mainLeft&&my>=y+35&&my<=y+65){selected=null;return true;}
   for(int i=0;i<5;i++)if(mx>=x+8&&mx<=x+sidebarWidth&&my>=y+62+i*38&&my<=y+100+i*38){
    Category[] tabs={Category.VISUALS,Category.WORLD,Category.HUD,Category.MARKS,Category.SETTINGS};tab=tabs[i];selected=null;scroll=0;smooth=0;return true;
   }
   for(Control control:controls)if(mx>=control.x()&&mx<=control.x()+control.w()&&my>=control.y()&&my<=control.y()+control.h()){
    if(control.kind().equals("module-toggle")){if(selected!=null)selected.toggle();ConfigManager.save();return true;}
    if(control.kind().equals("slider")||control.kind().equals("hue")||control.kind().equals("alpha")){dragging=control;updateControl(control,mx);return true;}
    if(control.setting() instanceof BooleanSetting b)b.toggle();
    else if(control.setting() instanceof ModeSetting mode)mode.next();
    ConfigManager.save();return true;
   }
   boolean compact=width<600;
   if(compact&&selected==null){
    int yy=y+69-(int)smooth;
    for(Module m:ModuleManager.all())if(m.category()==tab&&matchesSearch(m)){
     if(mx>=mainLeft&&mx<=mainLeft+mainWidth&&my>=yy&&my<=yy+48){
      int switchX=mainLeft+mainWidth-42;
      if(mx>=switchX){m.toggle();ConfigManager.save();}
      else selected=m;
      return true;
     }yy+=56;
    }
   }else if(!compact){
    int yy=y+69-(int)smooth;
    for(Module m:ModuleManager.all())if(m.category()==tab&&matchesSearch(m)){
     if(mx>=mainLeft&&mx<=mainLeft+mainWidth&&my>=yy&&my<=yy+48){
      int switchX=mainLeft+mainWidth-42;
      if(mx>=switchX){m.toggle();ConfigManager.save();}
      else selected=m;
      return true;
     }yy+=56;
    }
   }
   if(searchField!=null&&searchField.isMouseOver(click.x(),click.y()))return super.mouseClicked(click,dbl);
  }
  if(stringField!=null&&stringField.isVisible()&&stringField.isMouseOver(click.x(),click.y()))return super.mouseClicked(click,dbl);
  int top=y+65,bottom=y+h-48;
  if(click.button()==0&&mx>=mainLeft&&mx<=mainLeft+mainWidth&&my>=top&&my<=bottom){scrollDragging=true;scrollDragY=my;scrollDragStart=scroll;return true;}
  return super.mouseClicked(click,dbl);
 }
 @Override public boolean mouseDragged(Click click,double dx,double dy){if(dragging!=null&&click.button()==0){updateControl(dragging,click.x());return true;}if(scrollDragging&&click.button()==0){scroll=Math.max(0,Math.min(maxScroll,scrollDragStart+(int)(scrollDragY-click.y())));return true;}return super.mouseDragged(click,dx,dy);}
 @Override public boolean mouseReleased(Click click){if(dragging!=null){dragging=null;ConfigManager.save();return true;}if(scrollDragging){scrollDragging=false;return true;}return super.mouseReleased(click);}
 @Override public boolean keyPressed(KeyInput input){int key=input.key();if(binding!=null){binding.keyCode(key==GLFW.GLFW_KEY_ESCAPE||key==GLFW.GLFW_KEY_DELETE?0:key);binding=null;ConfigManager.save();return true;}if(key==GLFW.GLFW_KEY_ESCAPE){if(stringField!=null&&stringField.isFocused()){stringField.setFocused(false);setFocused(null);return true;}if(width<600&&selected!=null){selected=null;return true;}close();return true;}return super.keyPressed(input);}
 @Override public boolean charTyped(CharInput input){int cp=input.codepoint();if(binding!=null)return true;if(cp<0x20||cp==0x7F||!Character.isValidCodePoint(cp))return searchField!=null&&searchField.isFocused();return super.charTyped(input);}
 @Override public boolean mouseScrolled(double mx,double my,double hx,double vy){scroll=Math.max(0,Math.min(maxScroll,scroll-(int)(vy*34)));return true;}
 private boolean matchesSearch(Module module){if(searchQuery==null||searchQuery.isBlank())return true;String q=searchQuery.toLowerCase(Locale.ROOT);return module.name().toLowerCase(Locale.ROOT).contains(q)||module.description().toLowerCase(Locale.ROOT).contains(q);}
 private static final class SafeTextField extends TextFieldWidget{SafeTextField(net.minecraft.client.font.TextRenderer renderer,int x,int y,int width,int height,Text message){super(renderer,x,y,width,height,message);}@Override public boolean charTyped(CharInput input){int cp=input.codepoint();if(cp<0x20||cp==0x7F||!Character.isValidCodePoint(cp))return false;return super.charTyped(input);}}
 @Override public void resize(int width,int height){super.resize(width,height);}
 @Override public boolean shouldPause(){return false;}
}
