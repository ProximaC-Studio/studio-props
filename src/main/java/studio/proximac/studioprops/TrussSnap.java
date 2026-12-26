package studio.proximac.studioprops;

import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

final class TrussSnap {
    private TrussSnap() {}
    static Vec3 axis(Prop p) {
        float rad=(float)(Math.PI/180);
        Vector3f v=new Vector3f(0,0,1).rotate(new Quaternionf().rotationYXZ(p.yaw*rad,p.pitch*rad,p.roll*rad));
        return new Vec3(v.x,v.y,v.z).normalize();
    }
    static Vec3 endpoint(Prop p,int side) {
        return new Vec3(p.x,p.y,p.z).add(axis(p).scale(side*p.extension*p.scale));
    }
    record Target(Prop prop,int side,Vec3 point) {}
    static Target find(Iterable<Prop> props,Vec3 origin,Vec3 dir,double range) {
        Target best=null; double score=Double.POSITIVE_INFINITY;
        for (Prop p:props) {
            if (p.kind!=Prop.Kind.TRUSS) continue;
            for (int side:new int[]{-1,1}) {
                Vec3 point=endpoint(p,side), delta=point.subtract(origin);
                double t=delta.dot(dir);
                if (t<0 || t>range) continue;
                double distance=delta.subtract(dir.scale(t)).length();
                double radius=Math.max(.35,Math.min(1.2,.65*p.scale));
                if (distance>radius) continue;
                double candidate=distance/radius+t*.002;
                if (candidate<score) { score=candidate; best=new Target(p,side,point); }
            }
        }
        return best;
    }
    static void align(Prop preview,Target target) {
        Prop p=target.prop();
        preview.yaw=p.yaw; preview.pitch=p.pitch; preview.roll=p.roll;
        preview.scale=p.scale; preview.extension=p.extension;
        Vec3 center=target.point().add(axis(p).scale(target.side()*preview.scale*preview.extension));
        preview.x=center.x; preview.y=center.y; preview.z=center.z;
    }
}
