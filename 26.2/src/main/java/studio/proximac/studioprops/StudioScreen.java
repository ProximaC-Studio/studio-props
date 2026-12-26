package studio.proximac.studioprops;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

final class StudioScreen extends Screen {
    private enum Mode { BROWSER, EDIT, LAYOUTS, IMAGES }
    private Mode mode;
    private Prop prop;
    private int page;
    private String status = "";
    private static final String[] FIELDS = {"X","Y","Z","Yaw","Pitch","Roll","Scale","Height","Pan","Tilt","Extension","Arm angle"};

    StudioScreen() { super(Component.literal("Studio Props")); mode=Mode.BROWSER; }
    StudioScreen(Prop prop) { this(); this.prop=prop; mode=Mode.EDIT; }
    private StudioScreen(Mode mode) { this(); this.mode=mode; }
    @Override public boolean isPauseScreen() { return false; }
    private void button(String text, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(text), b -> action.run()).bounds(x,y,w,20).build());
    }
    private void refresh() { rebuildWidgets(); }
    @Override protected void init() {
        int cx=width/2, top=Math.max(29, height/2-106);
        switch (mode) {
            case BROWSER -> {
                Prop.Kind[] kinds=Prop.Kind.values();
                int pages=(kinds.length+7)/8;
                page=Math.min(page,pages-1);
                for (int i=0;i<8 && page*8+i<kinds.length;i++) {
                    Prop.Kind k=kinds[page*8+i];
                    button(k.label,cx-143+(i%2)*145,top+(i/2)*23,140,()->{
                        StudioPropsClient.arm(k); onClose();
                    });
                }
                button("<",cx-143,top+94,30,()->{page=(page+pages-1)%pages; refresh();});
                button(">",cx+113,top+94,30,()->{page=(page+1)%pages; refresh();});
                button("Layouts: "+StudioPropsClient.layouts.name(),cx-143,top+119,140,()->minecraft.setScreenAndShow(new StudioScreen(Mode.LAYOUTS)));
                button(StudioPropsClient.visible?"Hide props":"Show props",cx+2,top+119,140,()->{StudioPropsClient.visible=!StudioPropsClient.visible; refresh();});
                if (StudioPropsClient.selected!=null)
                    button("Edit selected",cx-143,top+142,285,()->minecraft.setScreenAndShow(new StudioScreen(StudioPropsClient.selected)));
                button("Close",cx-70,top+165,140,this::onClose);
            }
            case EDIT -> {
                if (prop==null) return;
                for (int i=0;i<3;i++) {
                    int field=page*3+i, y=top+i*25;
                    button("−",cx-143,y,25,()->adjust(field,-1));
                    button("+",cx+118,y,25,()->adjust(field,1));
                }
                button("<",cx-143,top+80,30,()->{page=(page+3)%4; refresh();});
                button(">",cx+113,top+80,30,()->{page=(page+1)%4; refresh();});
                button("Toggle indicator: "+(prop.lit?"ON":"OFF"),cx-143,top+105,285,()->{
                    StudioPropsClient.layouts.checkpoint(); prop.lit=!prop.lit; StudioPropsClient.save(); refresh();
                });
                button("Duplicate",cx-143,top+130,92,()->{
                    Prop copy=prop.copy(); copy.x+=.5;
                    try { StudioPropsClient.layouts.add(copy); StudioPropsClient.selected=copy; prop=copy; StudioPropsClient.save(); refresh(); }
                    catch (IllegalStateException e) { status=e.getMessage(); }
                });
                button("Delete",cx-47,top+130,92,()->{
                    StudioPropsClient.layouts.remove(prop); StudioPropsClient.selected=null; StudioPropsClient.save(); onClose();
                });
                button("Done",cx+50,top+130,92,this::onClose);
                if (prop.kind==Prop.Kind.CHROMA_STAND || prop.kind==Prop.Kind.CHROMA_ROLL) {
                    button("Chroma: "+(prop.accent==1?"Blue":"Green"),cx-143,top+155,140,()->{
                        StudioPropsClient.layouts.checkpoint(); prop.accent=prop.accent==1?0:1; StudioPropsClient.save(); refresh();
                    });
                } else button("Accent: "+prop.accentName(),cx-143,top+155,140,()->{
                    StudioPropsClient.layouts.checkpoint(); prop.accent=(prop.accent+1)%6; StudioPropsClient.save(); refresh();
                });
                if (prop.kind.isLamp()) {
                    button("Beams: "+(prop.beams?"ON":"OFF"),cx-143,top+180,140,()->{
                        StudioPropsClient.layouts.checkpoint(); prop.beams=!prop.beams; StudioPropsClient.save(); refresh();
                    });
                    button("Speed: "+prop.speed, cx+2,top+180,140,()->{
                        StudioPropsClient.layouts.checkpoint();
                        prop.speed=prop.speed==0?.5f:prop.speed==.5f?1:prop.speed==1?2:prop.speed==2?4:0;
                        StudioPropsClient.save(); refresh();
                    });
                }
                if (prop.supportsImage()) button("Choose image",cx+2,top+155,140,()->{
                    StudioScreen next=new StudioScreen(Mode.IMAGES); next.prop=prop; minecraft.setScreenAndShow(next);
                });
            }
            case IMAGES -> {
                List<String> names;
                try { names=StudioPropsClient.images.names(); }
                catch (IOException e) { names=List.of(); status=e.getMessage(); }
                int pages=Math.max(1,(names.size()+4)/5);
                page=Math.min(page,pages-1);
                for (int i=0;i<5 && page*5+i<names.size();i++) {
                    String name=names.get(page*5+i);
                    button(name,cx-143,top+i*23,285,()->{
                        StudioPropsClient.images.ensure(name);
                        if (StudioPropsClient.images.get(name)==null) { status="Cannot load PNG. Check the client log."; return; }
                        StudioPropsClient.layouts.checkpoint(); prop.image=name; StudioPropsClient.save();
                        minecraft.setScreenAndShow(new StudioScreen(prop));
                    });
                }
                button("<",cx-143,top+117,30,()->{page=(page+pages-1)%pages; refresh();});
                button(">",cx+113,top+117,30,()->{page=(page+1)%pages; refresh();});
                button("Clear image",cx-143,top+142,92,()->{
                    StudioPropsClient.layouts.checkpoint(); prop.image=""; StudioPropsClient.save(); minecraft.setScreenAndShow(new StudioScreen(prop));
                });
                button("Reload",cx-46,top+142,92,()->{StudioPropsClient.images.reload(); refresh();});
                button("Back",cx+50,top+142,92,()->minecraft.setScreenAndShow(new StudioScreen(prop)));
            }
            case LAYOUTS -> {
                List<String> names;
                try { names=StudioPropsClient.layouts.names(); }
                catch (IOException e) { status=e.getMessage(); names=List.of(); }
                int count=Math.max(1,(names.size()+4)/5);
                page=Math.min(page,count-1);
                for (int i=0;i<5 && page*5+i<names.size();i++) {
                    String n=names.get(page*5+i);
                    button((n.equals(StudioPropsClient.layouts.name())?"● ":"")+n,cx-143,top+i*23,285,()->{
                        try {
                            StudioPropsClient.layouts.load(n); StudioPropsClient.selected=null;
                            StudioPropsClient.preview=null; StudioPropsClient.visible=true;
                            minecraft.setScreenAndShow(new StudioScreen());
                        } catch (IOException | IllegalArgumentException e) { status=e.getMessage(); refresh(); }
                    });
                }
                button("<",cx-143,top+117,30,()->{page=(page+count-1)%count; refresh();});
                button(">",cx+113,top+117,30,()->{page=(page+1)%count; refresh();});
                EditBox name=new EditBox(font,cx-143,top+143,140,20,Component.literal("New layout name"));
                name.setMaxLength(48); name.setHint(Component.literal("Layout name")); addRenderableWidget(name);
                button("Copy",cx,top+143,67,()->{
                    try {
                        StudioPropsClient.layouts.saveAs(name.getValue());
                        minecraft.setScreenAndShow(new StudioScreen());
                    } catch (IOException | IllegalArgumentException e) { status=e.getMessage(); }
                });
                button("New",cx+72,top+143,70,()->{
                    try {
                        StudioPropsClient.layouts.createBlank(name.getValue());
                        StudioPropsClient.selected=null; StudioPropsClient.preview=null;
                        minecraft.setScreenAndShow(new StudioScreen());
                    } catch (IOException | IllegalArgumentException e) { status=e.getMessage(); }
                });
                button("Back",cx-70,top+170,140,()->minecraft.setScreenAndShow(new StudioScreen()));
            }
        }
    }
    private void adjust(int field, int sign) {
        float step=minecraft.hasShiftDown()?1:.1f;
        float angle=minecraft.hasShiftDown()?15:5;
        StudioPropsClient.layouts.checkpoint();
        switch (field) {
            case 0 -> prop.x+=sign*step;
            case 1 -> prop.y+=sign*step;
            case 2 -> prop.z+=sign*step;
            case 3 -> prop.yaw=wrap(prop.yaw+sign*angle);
            case 4 -> prop.pitch=wrap(prop.pitch+sign*angle);
            case 5 -> prop.roll=wrap(prop.roll+sign*angle);
            case 6 -> prop.scale=clamp(prop.scale+sign*step,.1f,10);
            case 7 -> prop.height=clamp(prop.height+sign*step,.4f,3);
            case 8 -> prop.pan=wrap(prop.pan+sign*angle);
            case 9 -> prop.tilt=wrap(prop.tilt+sign*angle);
            case 10 -> prop.extension=clamp(prop.extension+sign*step,.25f,4);
            case 11 -> prop.armAngle=wrap(prop.armAngle+sign*angle);
        }
        StudioPropsClient.save(); refresh();
    }
    private static float clamp(float x,float min,float max) { return Math.max(min,Math.min(max,x)); }
    private static float wrap(float x) { return ((x+180)%360+360)%360-180; }
    private double value(int field) {
        return switch (field) {
            case 0 -> prop.x; case 1 -> prop.y; case 2 -> prop.z;
            case 3 -> prop.yaw; case 4 -> prop.pitch; case 5 -> prop.roll;
            case 6 -> prop.scale; case 7 -> prop.height; case 8 -> prop.pan;
            case 9 -> prop.tilt; case 10 -> prop.extension; default -> prop.armAngle;
        };
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        g.fill(0,0,width,height,0xCC101722);
        int cx=width/2, top=Math.max(29,height/2-106);
        String title=switch(mode) {
            case BROWSER -> "Studio Props  ·  "+(page+1)+"/"+((Prop.Kind.values().length+7)/8);
            case EDIT -> prop.kind.label+"  ·  "+(page+1)+"/4";
            case LAYOUTS -> "Layouts";
            case IMAGES -> "Images  ·  config/studio-props/images";
        };
        g.centeredText(font,title,cx,top-17,0xFFFFFFFF);
        if (mode==Mode.EDIT) {
            for (int i=0;i<3;i++) {
                int f=page*3+i;
                String val=String.format(Locale.ROOT,"%.2f",value(f));
                g.centeredText(font,FIELDS[f]+"  "+val,cx,top+i*25+6,0xFFFFFFFF);
            }
            g.centeredText(font,"Page "+(page+1)+"/4  ·  Hold Shift for larger steps",cx,top+85,0xFFB7C7DA);
        }
        if (!status.isEmpty()) g.centeredText(font,status,cx,Math.min(height-12,top+195),0xFFFFAA88);
        super.extractRenderState(g,mx,my,delta);
    }
}
