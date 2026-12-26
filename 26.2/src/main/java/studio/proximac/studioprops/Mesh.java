package studio.proximac.studioprops;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.joml.Matrix4f;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Cuboids use a shared pixel-art atlas. Coordinates are in blocks. */
final class Mesh {
    private final PoseStack pose;
    private final VertexConsumer out;
    private final int alpha;
    private final Vector3f rayOrigin, rayDirection;
    float nearest = Float.POSITIVE_INFINITY;
    Mesh(PoseStack pose, VertexConsumer out) {
        this(pose,out,255);
    }
    Mesh(PoseStack pose, VertexConsumer out,int alpha) {
        this.pose=pose; this.out=out; this.alpha=alpha; rayOrigin=null; rayDirection=null;
    }
    Mesh(PoseStack pose, Vector3f origin, Vector3f direction) {
        this.pose=pose; out=null; alpha=255; rayOrigin=origin; rayDirection=direction;
    }

    void box(float x, float y, float z, float w, float h, float d, int tile) {
        box(x, y, z, w, h, d, tile, tile);
    }
    void box(float x, float y, float z, float w, float h, float d, int tile, int front) {
        if (out==null) { intersect(x,y,z,w,h,d); return; }
        float X = x+w, Y = y+h, Z = z+d;
        face(tile, 0,-1,0, x,y,Z, X,y,Z, X,y,z, x,y,z);
        face(tile, 0,1,0, x,Y,z, X,Y,z, X,Y,Z, x,Y,Z);
        face(front, 0,0,-1, X,y,z, x,y,z, x,Y,z, X,Y,z);
        face(tile, 0,0,1, x,y,Z, X,y,Z, X,Y,Z, x,Y,Z);
        face(tile, -1,0,0, x,y,z, x,y,Z, x,Y,Z, x,Y,z);
        face(tile, 1,0,0, X,y,Z, X,y,z, X,Y,z, X,Y,Z);
    }
    /** A front-facing image in the full texture coordinates. */
    void panel(float x,float y,float z,float w,float h) {
        if (out==null) return;
        float[] xs={x+w,x,x,x+w}, ys={y,y,y+h,y+h};
        float[] us={1,0,0,1}, vs={1,1,0,0};
        for (int i=0;i<4;i++)
            out.addVertex(pose.last(),xs[i],ys[i],z).setColor(255,255,255,255)
                .setUv(us[i],vs[i]).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(0xF000F0).setNormal(pose.last(),0,0,-1);
    }
    void effectQuad(Vec3 a,Vec3 b,Vec3 c,Vec3 d,int color,int alphaA,int alphaB,int alphaC,int alphaD) {
        if (out==null) return;
        Vec3[] points={a,b,c,d}; int[] alphas={alphaA,alphaB,alphaC,alphaD};
        Vec3 normal=b.subtract(a).cross(c.subtract(a));
        if (normal.lengthSqr()<1e-10) normal=new Vec3(0,1,0); else normal=normal.normalize();
        for (int i=0;i<4;i++) {
            Vec3 v=points[i];
            out.addVertex(pose.last(),(float)v.x,(float)v.y,(float)v.z)
                .setColor((color>>16)&255,(color>>8)&255,color&255,alphas[i])
                .setUv(24.5f/128,24.5f/128).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(0xF000F0).setNormal(pose.last(),(float)normal.x,(float)normal.y,(float)normal.z);
        }
    }
    /** Flat keying surface with a constant world normal for consistent shading. */
    void chromaBox(float x,float y,float z,float w,float h,float d,int tile) {
        if (out==null) { intersect(x,y,z,w,h,d); return; }
        float X=x+w,Y=y+h,Z=z+d;
        flat(tile,x,y,Z,X,y,Z,X,y,z,x,y,z);
        flat(tile,x,Y,z,X,Y,z,X,Y,Z,x,Y,Z);
        flat(tile,X,y,z,x,y,z,x,Y,z,X,Y,z);
        flat(tile,x,y,Z,X,y,Z,X,Y,Z,x,Y,Z);
        flat(tile,x,y,z,x,y,Z,x,Y,Z,x,Y,z);
        flat(tile,X,y,Z,X,y,z,X,Y,z,X,Y,Z);
    }
    private void flat(int tile,float... v) {
        float u=((tile%8)*16+8.5f)/128, t=((tile/8)*16+8.5f)/128;
        for (int i=0;i<4;i++)
            out.addVertex(pose.last(),v[i*3],v[i*3+1],v[i*3+2])
                .setColor(255,255,255,alpha).setUv(u,t).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(0xF000F0).setNormal(0,1,0);
    }
    private void intersect(float x, float y, float z, float w, float h, float d) {
        Matrix4f inverse=new Matrix4f(pose.last().pose()).invert();
        Vector3f o=inverse.transformPosition(new Vector3f(rayOrigin));
        Vector3f v=inverse.transformDirection(new Vector3f(rayDirection));
        float near=0, far=nearest;
        float[] start={o.x,o.y,o.z}, dir={v.x,v.y,v.z};
        float[] low={x,y,z}, high={x+w,y+h,z+d};
        for (int i=0;i<3;i++) {
            if (Math.abs(dir[i])<1e-7f) {
                if (start[i]<low[i] || start[i]>high[i]) return;
            } else {
                float a=(low[i]-start[i])/dir[i], b=(high[i]-start[i])/dir[i];
                near=Math.max(near,Math.min(a,b)); far=Math.min(far,Math.max(a,b));
                if (near>far) return;
            }
        }
        nearest=near;
    }
    private void face(int tile, float nx, float ny, float nz, float... v) {
        float u0 = ((tile % 8)*16 + .05f)/128, v0 = ((tile / 8)*16 + .05f)/128;
        float u1 = ((tile % 8)*16 + 15.95f)/128, v1 = ((tile / 8)*16 + 15.95f)/128;
        float[] u = {u0,u1,u1,u0}, t = {v1,v1,v0,v0};
        for (int i=0;i<4;i++) {
            out.addVertex(pose.last(), v[i*3], v[i*3+1], v[i*3+2])
                .setColor(255,255,255,alpha).setUv(u[i],t[i])
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(pose.last(),nx,ny,nz);
        }
    }
}
