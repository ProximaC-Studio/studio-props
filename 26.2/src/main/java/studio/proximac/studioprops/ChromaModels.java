package studio.proximac.studioprops;

import com.mojang.blaze3d.vertex.PoseStack;

final class ChromaModels {
    static void draw(Prop p,PoseStack s,Mesh m) {
        if (p.kind.isPanel()) {
            float h=p.kind.panelSize()/2;
            m.chromaBox(-h,-h,-.012f,2*h,2*h,.024f,p.kind.isBlue()?15:14);
        } else if (p.kind==Prop.Kind.TRACKING_MARKER) {
            m.box(-.07f,-.018f,-.014f,.14f,.036f,.028f,9);
            m.box(-.018f,-.07f,-.015f,.036f,.14f,.028f,9);
        } else if (p.kind==Prop.Kind.CHROMA_ROLL) {
            float w=2*p.extension;
            m.box(-w/2,-.12f,-.12f,w,.24f,.24f,1);
            m.chromaBox(-w/2+.06f,-.14f,-.14f,w-.12f,.28f,.28f,p.accent==1?15:14);
            m.box(-w/2-.06f,-.15f,-.15f,.08f,.3f,.3f,0);
            m.box(w/2-.02f,-.15f,-.15f,.08f,.3f,.3f,0);
        } else if (p.kind==Prop.Kind.CHROMA_STAND) {
            float w=2.5f*p.extension,h=2.2f*p.height;
            for (float x:new float[]{-w/2,w/2}) {
                m.box(x-.28f,0,-.43f,.56f,.07f,.86f,0);
                m.box(x-.045f,.07f,-.045f,.09f,h,.09f,1);
            }
            m.box(-w/2,h-.05f,-.05f,w,.1f,.1f,1);
            m.chromaBox(-w/2+.05f,.12f,-.025f,w-.1f,h-.18f,.035f,p.accent==1?15:14);
        }
    }
}
