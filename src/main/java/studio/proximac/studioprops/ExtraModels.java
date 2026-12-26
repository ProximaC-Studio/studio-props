package studio.proximac.studioprops;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

final class ExtraModels {
    private final PoseStack s;
    private final Mesh m;
    private ExtraModels(PoseStack s, Mesh m) { this.s=s; this.m=m; }
    static void draw(Prop p, PoseStack s, Mesh m) { new ExtraModels(s,m).draw(p); }
    private void draw(Prop p) {
        switch (p.kind) {
            case TELEPROMPTER -> teleprompter(p);
            case NEWS_DESK -> desk(p);
            case VIDEO_WALL -> wall(p);
            case DESKTOP_MIC -> mic(p);
            case PRESENTER_CHAIR -> chair(p);
            case CONTROL_CONSOLE -> console(p);
            default -> {}
        }
    }
    private void tilt(float pan,float tilt) {
        s.mulPose(Axis.YP.rotationDegrees(pan)); s.mulPose(Axis.XP.rotationDegrees(tilt));
    }
    private void base(float w,float d) { m.box(-w/2,0,-d/2,w,.09f,d,0); }
    private void teleprompter(Prop p) {
        base(.65f,.65f);
        float h=1.35f*p.height;
        m.box(-.07f,.09f,-.07f,.14f,h-.09f,.14f,1);
        s.pushPose(); s.translate(0,h,0); tilt(p.pan,0);
        m.box(-.38f,0,-.52f,.76f,.12f,.9f,0);
        m.box(-.3f,.12f,.03f,.6f,.37f,.38f,0,6);
        s.translate(0,.15f,-.35f); tilt(0,45+p.tilt);
        m.box(-.46f,0,-.035f,.92f,.65f,.07f,0,6);
        s.popPose();
    }
    private void desk(Prop p) {
        float w=2.4f*p.extension, h=1.05f*p.height;
        m.box(-w/2,.08f,-.48f,w,h-.18f,.96f,0);
        m.box(-w/2-.07f,0,-.53f,w+.14f,.12f,1.06f,1);
        m.box(-w/2-.12f,h-.1f,-.59f,w+.24f,.13f,1.18f,1);
        m.box(-w/2+.1f,.2f,-.5f,w-.2f,Math.max(.05f,h-.4f),.035f,p.accentTile());
        m.box(-.28f,h*.52f,-.545f,.56f,.2f,.04f,0,6);
    }
    private void wall(Prop p) {
        float w=3*p.extension, h=1.8f*p.height;
        m.box(-w/2,0,-.12f,w,h,.24f,0);
        m.box(-w/2+.07f,.07f,-.14f,w-.14f,h-.14f,.03f,0,6);
    }
    private void mic(Prop p) {
        base(.44f,.38f);
        float h=.55f*p.height;
        m.box(-.035f,.09f,-.035f,.07f,h,.07f,1);
        s.pushPose(); s.translate(0,h+.09f,0); tilt(p.pan,p.tilt);
        m.box(-.085f,-.085f,-.08f,.17f,.17f,.16f,1);
        m.box(-.07f,-.07f,-.32f,.14f,.14f,.24f,3);
        m.box(-.085f,-.085f,-.39f,.17f,.17f,.09f,8);
        s.popPose();
    }
    private void chair(Prop p) {
        base(.7f,.7f);
        float h=.7f*p.height;
        m.box(-.07f,.09f,-.07f,.14f,h-.09f,.14f,1);
        s.pushPose(); s.translate(0,h,0); tilt(p.pan,p.tilt);
        m.box(-.36f,0,-.35f,.72f,.13f,.7f,0,p.accentTile());
        m.box(-.36f,.1f,.24f,.72f,.67f,.13f,p.accentTile());
        for (float x:new float[]{-.43f,.36f}) {
            m.box(x,.1f,.1f,.07f,.24f,.07f,1);
            m.box(x,.31f,-.23f,.07f,.07f,.4f,8);
        }
        s.popPose();
    }
    private void console(Prop p) {
        float w=2*p.extension, h=.95f*p.height;
        m.box(-w/2,0,-.47f,w,h,.94f,0);
        s.pushPose(); s.translate(0,h,0); tilt(0,12+p.tilt);
        m.box(-w/2-.05f,0,-.55f,w+.1f,.12f,1.1f,1);
        m.box(-w/2+.06f,.12f,-.46f,w-.12f,.025f,.3f,4);
        int n=Math.max(2,(int)(w/.2f));
        for (int i=0;i<n;i++) {
            float x=-w/2+.07f+i*(w-.14f)/n;
            m.box(x,.145f,-.06f,.07f,.025f,.35f,8);
            m.box(x,.17f,.03f,.07f,.055f,.07f,i%3==0?p.accentTile():1);
        }
        s.popPose();
    }
    static void imagePanel(Prop p, PoseStack s, Mesh m) {
        switch (p.kind) {
            case VIDEO_WALL -> {
                float w=3*p.extension,h=1.8f*p.height;
                m.panel(-w/2+.07f,.07f,-.145f,w-.14f,h-.14f);
            }
            case NEWS_DESK -> {
                float w=2.4f*p.extension,h=1.05f*p.height;
                m.panel(-w/2+.1f,.2f,-.55f,w-.2f,Math.max(.05f,h-.4f));
            }
            case MONITOR -> {
                s.pushPose(); s.translate(0,1.2f*p.height,0);
                s.mulPose(Axis.YP.rotationDegrees(p.pan)); s.mulPose(Axis.XP.rotationDegrees(p.tilt));
                m.panel(-.51f,.06f,-.105f,1.02f,.61f); s.popPose();
            }
            case TELEPROMPTER -> {
                s.pushPose(); s.translate(0,1.35f*p.height,0);
                s.mulPose(Axis.YP.rotationDegrees(p.pan)); s.translate(0,.15f,-.35f);
                s.mulPose(Axis.XP.rotationDegrees(45+p.tilt));
                m.panel(-.42f,.04f,-.04f,.84f,.57f); s.popPose();
            }
            default -> {}
        }
    }
}
