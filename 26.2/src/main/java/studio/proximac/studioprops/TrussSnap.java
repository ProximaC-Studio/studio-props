package studio.proximac.studioprops;

import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

final class TrussSnap {
    record Target(Prop prop,int index,Vec3 point) {}
    record Mount(Prop prop,Vec3 point) {}
    static Target find(Iterable<Prop> props,Vec3 origin,Vec3 dir,double range) {
        Target best=null; double score=Double.POSITIVE_INFINITY;
        for (Prop p:props) {
            if (!p.kind.isTruss()) continue;
            for (int i=0;i<RigGeometry.ports(p).size();i++) {
                Vec3 point=RigGeometry.portWorld(p,i), delta=point.subtract(origin);
                double t=delta.dot(dir);
                if (t<0 || t>range) continue;
                double distance=delta.subtract(dir.scale(t)).length();
                double radius=Math.max(.35,Math.min(1.2,.65*p.scale));
                if (distance>radius) continue;
                double candidate=distance/radius+t*.002;
                if (candidate<score) { score=candidate; best=new Target(p,i,point); }
            }
        }
        return best;
    }
    static void align(Prop preview,Target target) { align(preview,target,0,0); }
    static void align(Prop preview,Target target,int incoming,int quarterTurns) {
        Prop p=target.prop();
        preview.scale=p.scale; preview.extension=p.extension;
        Vec3 from=RigGeometry.ports(preview).get(incoming).direction();
        Vec3 to=RigGeometry.ports(p).get(target.index()).direction().scale(-1);
        Quaternionf adjust=new Quaternionf();
        Vector3f a=new Vector3f((float)from.x,(float)from.y,(float)from.z);
        Vector3f b=new Vector3f((float)to.x,(float)to.y,(float)to.z);
        if (a.dot(b)<-.9999f) {
            Vector3f axis=Math.abs(a.y)<.9f?new Vector3f(0,1,0):new Vector3f(1,0,0);
            adjust.rotationAxis((float)Math.PI,axis);
        } else adjust.rotationTo(a,b);
        Quaternionf q=RigGeometry.rotation(p).mul(adjust).normalize();
        Vec3 axis=RigGeometry.directionWorld(p,target.index());
        Quaternionf twist=new Quaternionf().rotationAxis((float)(Math.floorMod(quarterTurns,4)*Math.PI/2),
            (float)axis.x,(float)axis.y,(float)axis.z);
        q=new Quaternionf(twist).mul(q).normalize();
        Vector3f angles=q.getEulerAnglesYXZ(new Vector3f());
        float deg=(float)(180/Math.PI);
        preview.pitch=angles.x*deg; preview.yaw=angles.y*deg; preview.roll=angles.z*deg;
        Vec3 offset=RigGeometry.rotate(RigGeometry.ports(preview).get(incoming).point().scale(preview.scale),q);
        Vec3 center=target.point().subtract(offset);
        preview.x=center.x; preview.y=center.y; preview.z=center.z;
    }
    static Mount mount(Iterable<Prop> props,Vec3 origin,Vec3 dir,double range) {
        Mount best=null; double score=Double.POSITIVE_INFINITY;
        for (Prop p:props) {
            if (!p.kind.isTruss()) continue;
            for (var bar:RigGeometry.bars(p)) {
                Vec3 a=RigGeometry.world(p,bar.a()), b=RigGeometry.world(p,bar.b());
                Vec3 v=b.subtract(a), w=a.subtract(origin);
                double vv=v.dot(v), dv=dir.dot(v), denom=vv-dv*dv;
                double u=denom<1e-8 ? 0.5 : Math.max(0,Math.min(1,(dv*dir.dot(w)-v.dot(w))/denom));
                Vec3 point=a.add(v.scale(u));
                double t=point.subtract(origin).dot(dir);
                if (t<0 || t>range) continue;
                double dist=point.subtract(origin.add(dir.scale(t))).length();
                if (dist<Math.max(.4,Math.min(1.1,.7*p.scale)) && dist+t*.002<score) {
                    score=dist+t*.002;
                    Vec3 anchor=RigGeometry.world(p,bar.a().add(bar.b().subtract(bar.a()).scale(u)).add(0,-.24,0));
                    best=new Mount(p,anchor);
                }
            }
        }
        return best;
    }
}
