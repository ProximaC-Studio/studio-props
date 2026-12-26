package studio.proximac.studioprops;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import org.joml.Quaternionf;
import org.joml.Vector3f;

final class Models {
    private final PoseStack s;
    private final Mesh m;
    private Models(PoseStack s, Mesh m) { this.s=s; this.m=m; }
    static void draw(Prop p, PoseStack s, Mesh m) { new Models(s,m).model(p); }
    private void rotate(float yaw, float pitch, float roll) {
        s.mulPose(Axis.YP.rotationDegrees(yaw));
        s.mulPose(Axis.XP.rotationDegrees(pitch));
        s.mulPose(Axis.ZP.rotationDegrees(roll));
    }
    private void model(Prop p) {
        if (p.kind.isPanel() || p.kind==Prop.Kind.TRACKING_MARKER || p.kind==Prop.Kind.CHROMA_STAND || p.kind==Prop.Kind.CHROMA_ROLL) {
            ChromaModels.draw(p,s,m); return;
        }
        if (p.kind.isTruss() || p.kind.isLamp()) { RigModels.draw(p,s,m); return; }
        switch (p.kind) {
            case BROADCAST_CAMERA, PEDESTAL_CAMERA -> camera(p);
            case CEILING_BOOM, FLOOR_BOOM -> boom(p);
            case SPOTLIGHT, SOFTBOX -> light(p);
            case TRUSS -> truss(p);
            case MONITOR -> monitor(p);
            case ON_AIR -> sign(p);
            default -> ExtraModels.draw(p,s,m);
        }
    }
    private void segment(float x, float y, float z, float X, float Y, float Z, float width, int tile) {
        Vector3f delta = new Vector3f(X-x,Y-y,Z-z);
        float length = delta.length();
        if (length < .0001f) return;
        s.pushPose();
        s.translate(x,y,z);
        s.mulPose(new Quaternionf().rotationTo(new Vector3f(0,1,0), delta.normalize()));
        m.box(-width/2,0,-width/2,width,length,width,tile);
        s.popPose();
    }
    private void tripod(float h, boolean pedestal) {
        if (pedestal) {
            m.box(-.55f,.13f,-.55f,1.1f,.18f,1.1f,0);
            for (float x : new float[]{-.46f,.34f}) for (float z : new float[]{-.46f,.34f})
                m.box(x,0,z,.15f,.16f,.15f,8);
            m.box(-.16f,.3f,-.16f,.32f,h-.3f,.32f,1);
        } else {
            for (int i=0;i<3;i++) {
                double a = Math.PI*2*i/3;
                float x=(float)Math.cos(a)*.67f, z=(float)Math.sin(a)*.67f;
                segment(x,.08f,z,0,h-.12f,0,.075f,1);
                segment(x,.08f,z,x*.55f,h*.48f,z*.55f,.095f,0);
                segment(0,h*.36f,0,x*.65f,h*.4f,z*.65f,.035f,1);
                m.box(x-.09f,0,z-.09f,.18f,.09f,.18f,8);
            }
            m.box(-.075f,h*.4f,-.075f,.15f,h*.6f,.15f,1);
        }
        m.box(-.16f,h-.1f,-.16f,.32f,.16f,.32f,0);
    }
    private void camera(Prop p) {
        float h=1.35f*p.height;
        tripod(h,p.kind==Prop.Kind.PEDESTAL_CAMERA);
        s.pushPose(); s.translate(0,h+.04f,0); rotate(p.pan,p.tilt,0);
        m.box(-.12f,0,-.12f,.24f,.13f,.24f,1);
        m.box(-.27f,.12f,-.37f,.54f,.43f,.85f,0);
        m.box(-.28f,.2f,-.23f,.025f,.24f,.4f,3);
        m.box(.255f,.19f,-.19f,.03f,.25f,.42f,4);
        m.box(-.19f,.18f,-.58f,.38f,.34f,.23f,8,2);
        m.box(-.15f,.22f,-.73f,.3f,.26f,.17f,0,2);
        m.box(-.21f,.54f,-.13f,.42f,.055f,.42f,8);
        m.box(-.18f,.54f,.1f,.075f,.15f,.075f,1);
        m.box(-.25f,.66f,-.01f,.3f,.18f,.21f,0,6);
        m.box(-.075f,.54f,.36f,.15f,.1f,.12f,p.lit?5:8);
        segment(.22f,.17f,.36f,.28f,.13f,.85f,.045f,1);
        m.box(.24f,.09f,.73f,.08f,.08f,.19f,8);
        s.popPose();
    }
    private void boom(Prop p) {
        boolean ceiling=p.kind==Prop.Kind.CEILING_BOOM;
        float h=ceiling?0:1.55f*p.height;
        if (ceiling) {
            m.box(-.22f,-.09f,-.22f,.44f,.09f,.44f,1);
            m.box(-.06f,-.31f,-.06f,.12f,.23f,.12f,0);
        } else tripod(h,false);
        s.pushPose(); s.translate(0,ceiling?-.3f:h,0);
        rotate(p.pan,p.armAngle,0);
        float len=1.65f*p.extension;
        m.box(-.13f,-.13f,-.13f,.26f,.26f,.26f,0);
        segment(0,0,0,0,0,-len,.075f,1);
        segment(.11f,0,0,.11f,0,-len*.6f,.045f,0);
        segment(.11f,0,-len*.6f,0,0,-len,.045f,0);
        segment(0,.06f,0,0,.06f,-len,.025f,10);
        s.translate(0,0,-len); rotate(0,p.tilt,0);
        m.box(-.09f,-.09f,-.1f,.18f,.18f,.2f,0);
        m.box(-.085f,-.085f,-.46f,.17f,.17f,.37f,3);
        m.box(-.1f,-.1f,-.52f,.2f,.2f,.12f,8);
        s.popPose();
    }
    private void light(Prop p) {
        float h=1.65f*p.height;
        tripod(h,false);
        s.pushPose(); s.translate(0,h,0); rotate(p.pan,0,0);
        m.box(-.38f,0,-.055f,.08f,.5f,.11f,1);
        m.box(.3f,0,-.055f,.08f,.5f,.11f,1);
        m.box(-.38f,0,-.055f,.76f,.075f,.11f,1);
        s.translate(0,.42f,0); rotate(0,p.tilt,0);
        if (p.kind==Prop.Kind.SOFTBOX) {
            m.box(-.46f,-.38f,-.4f,.92f,.76f,.52f,0);
            m.box(-.42f,-.34f,-.42f,.84f,.68f,.03f,0,p.lit?9:7);
        } else {
            m.box(-.27f,-.23f,-.34f,.54f,.46f,.58f,0);
            m.box(-.23f,-.19f,-.39f,.46f,.38f,.07f,1,p.lit?9:7);
            m.box(-.26f,-.25f,-.48f,.52f,.04f,.16f,8);
            m.box(-.26f,.21f,-.48f,.52f,.04f,.16f,8);
        }
        s.popPose();
    }
    private void truss(Prop p) {
        float len=2*p.extension;
        for (float x : new float[]{-.24f,.24f}) for (float y : new float[]{-.24f,.24f})
            m.box(x-.035f,y-.035f,-len/2,.07f,.07f,len,13);
        int n=Math.max(2,(int)(len/.45f));
        for (int i=0;i<n;i++) {
            float a=-len/2+len*i/n, b=-len/2+len*(i+1)/n;
            for (float x : new float[]{-.24f,.24f}) {
                segment(x,-.24f,a,x,.24f,b,.045f,1);
                segment(x,.24f,a,x,-.24f,b,.045f,1);
            }
        }
    }
    private void monitor(Prop p) {
        float h=1.2f*p.height;
        tripod(h,false);
        s.pushPose(); s.translate(0,h,0); rotate(p.pan,p.tilt,0);
        m.box(-.57f,0,-.1f,1.14f,.73f,.2f,0,6);
        m.box(-.5f,-.06f,-.06f,1,.06f,.12f,8);
        s.popPose();
    }
    private void sign(Prop p) {
        m.box(-.8f,-.28f,-.08f,1.6f,.56f,.16f,0);
        // Pixel lettering is built from geometry so the sign remains readable close up.
        String[] glyph={"111101101101111","101111111101101","111100110100111",
                        "101101101101111","111100110100111"};
        for (int c=0;c<5;c++) for (int r=0;r<5;r++) for (int col=0;col<3;col++)
            if (glyph[c].charAt(r*3+col)=='1')
                m.box(-.65f+c*.27f+col*.065f,.16f-r*.07f,-.1f,.06f,.065f,.025f,p.lit?5:8);
    }
}
