package studio.proximac.studioprops;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

final class RigModels {
    static void draw(Prop p,PoseStack s,Mesh m) {
        if (p.kind.isTruss()) {
            for (var bar:RigGeometry.bars(p)) beam(bar.a(),bar.b(),s,m);
            if (p.kind!=Prop.Kind.TRUSS && p.kind!=Prop.Kind.TRUSS_VERTICAL && p.kind!=Prop.Kind.TRUSS_SQUARE)
                m.box(-.27f,-.27f,-.27f,.54f,.54f,.54f,1);
        } else lamp(p,s,m);
    }
    private static void beam(Vec3 a,Vec3 b,PoseStack s,Mesh m) {
        Vec3 delta=b.subtract(a); float len=(float)delta.length();
        if (len<.001f) return;
        s.pushPose(); s.translate(a.x,a.y,a.z);
        s.mulPose(new Quaternionf().rotationTo(new Vector3f(0,0,1),
            new Vector3f((float)delta.x,(float)delta.y,(float)delta.z).normalize()));
        for (float x:new float[]{-.24f,.24f}) for (float y:new float[]{-.24f,.24f})
            m.box(x-.035f,y-.035f,0,.07f,.07f,len,1);
        int n=Math.max(1,(int)Math.ceil(len/.48f));
        for (int i=0;i<n;i++) {
            float z=len*i/n, d=len/n;
            for (float x:new float[]{-.24f,.24f}) {
                strut(new Vec3(x,-.24,z),new Vec3(x,.24,z+d),s,m);
                strut(new Vec3(x,.24,z),new Vec3(x,-.24,z+d),s,m);
            }
            for (float y:new float[]{-.24f,.24f})
                strut(new Vec3(-.24,y,z),new Vec3(.24,y,z+d),s,m);
        }
        s.popPose();
    }
    private static void strut(Vec3 a,Vec3 b,PoseStack s,Mesh m) {
        Vec3 d=b.subtract(a); float len=(float)d.length();
        s.pushPose(); s.translate(a.x,a.y,a.z);
        s.mulPose(new Quaternionf().rotationTo(new Vector3f(0,1,0),
            new Vector3f((float)d.x,(float)d.y,(float)d.z).normalize()));
        m.box(-.023f,0,-.023f,.046f,len,.046f,1); s.popPose();
    }
    static Vec3 lensDirection(int i,int count) {
        if (count==1) return new Vec3(0,-1,0);
        double a=2*Math.PI*i/count, t=Math.toRadians(38);
        return new Vec3(Math.sin(a)*Math.sin(t),-Math.cos(t),Math.cos(a)*Math.sin(t));
    }
    static int lenses(Prop p) { return p.kind==Prop.Kind.PARTY_LAMP?4:1; }
    private static void lamp(Prop p,PoseStack s,Mesh m) {
        m.box(-.12f,-.08f,-.12f,.24f,.16f,.24f,1);
        m.box(-.08f,-.21f,-.08f,.16f,.15f,.16f,0);
        if (p.kind==Prop.Kind.LED_BAR) {
            s.pushPose(); s.translate(0,-.2,0);
            s.mulPose(Axis.YP.rotationDegrees(p.pan)); s.mulPose(Axis.XP.rotationDegrees(p.tilt));
            float w=1.5f*p.extension;
            m.box(-w/2,-.18f,-.15f,w,.18f,.3f,0);
            int n=Math.max(2,(int)(w/.2f));
            for (int i=0;i<n;i++) m.box(-w/2+(i+.15f)*w/n,-.2f,-.11f,w/n*.7f,.025f,.22f,p.lit?p.accentTile():8);
            s.popPose(); return;
        }
        s.pushPose(); s.translate(0,-.2,0);
        s.mulPose(Axis.YP.rotationDegrees(p.pan+p.livePan));
        m.box(-.23f,-.25f,-.06f,.065f,.25f,.12f,1);
        m.box(.165f,-.25f,-.06f,.065f,.25f,.12f,1);
        s.translate(0,-.22,0); s.mulPose(Axis.XP.rotationDegrees(p.tilt+p.liveTilt));
        m.box(-.17f,-.16f,-.17f,.34f,.3f,.34f,0);
        int n=lenses(p);
        for (int i=0;i<n;i++) {
            Vec3 d=lensDirection(i,n);
            s.pushPose();
            s.mulPose(new Quaternionf().rotationTo(new Vector3f(0,-1,0),
                new Vector3f((float)d.x,(float)d.y,(float)d.z)));
            m.box(-.09f,-.27f,-.09f,.18f,.12f,.18f,8);
            int tile=n>1?new int[]{5,12,11,6}[i]:p.accentTile();
            m.box(-.065f,-.28f,-.065f,.13f,.02f,.13f,p.lit?tile:8);
            s.popPose();
        }
        s.popPose();
    }
}
