package studio.proximac.studioprops;

import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

final class PanelSnap {
    enum Orientation { AUTO, VERTICAL, HORIZONTAL }
    record Hit(Prop panel,Vec3 local,double distance) {}
    record Join(Prop panel,Vec3 center) {}
    static Vec3 local(Prop p,Vec3 world) {
        return RigGeometry.rotate(world.subtract(new Vec3(p.x,p.y,p.z)),new Quaternionf(RigGeometry.rotation(p)).conjugate()).scale(1/p.scale);
    }
    static double half(Prop p) { return p.kind.panelSize()/2; }
    static Hit hit(Iterable<Prop> props,Vec3 origin,Vec3 dir,double range,double margin) {
        Hit best=null;
        for (Prop p:props) if (p.kind.isPanel()) {
            Vec3 o=local(p,origin);
            Vec3 d=RigGeometry.rotate(dir,new Quaternionf(RigGeometry.rotation(p)).conjugate()).scale(1/p.scale);
            if (Math.abs(d.z)<1e-5) continue;
            double t=-o.z/d.z;
            if (t<0 || t>range || (best!=null && t>=best.distance)) continue;
            Vec3 at=o.add(d.scale(t)); double h=half(p);
            if (Math.abs(at.x)>h+margin/p.scale || Math.abs(at.y)>h+margin/p.scale) continue;
            best=new Hit(p,at,t);
        }
        return best;
    }
    static Join join(Prop preview,Hit hit) {
        if (hit==null) return null;
        Prop p=hit.panel; double h=half(p), n=half(preview)*preview.scale/p.scale;
        double x=hit.local.x,y=hit.local.y;
        boolean horizontal=Math.abs(x)>=Math.abs(y);
        double sign=(horizontal?x:y)>=0?1:-1;
        double along=horizontal?y:x;
        double shift=n>=h?0:Math.max(-h+n,Math.min(h-n, -h+n+Math.floor((along+h)/(2*n))*2*n));
        Vec3 offset=horizontal?new Vec3(sign*(h+n),shift,0):new Vec3(shift,sign*(h+n),0);
        Vec3 center=RigGeometry.world(p,offset);
        preview.yaw=p.yaw; preview.pitch=p.pitch; preview.roll=p.roll;
        preview.x=center.x; preview.y=center.y; preview.z=center.z;
        return new Join(p,center);
    }
    static boolean overlaps(Prop p,Iterable<Prop> props) {
        Vec3 px=axis(p,new Vec3(1,0,0)),py=axis(p,new Vec3(0,1,0)),pn=axis(p,new Vec3(0,0,1));
        Vec3 pc=new Vec3(p.x,p.y,p.z); double ph=half(p)*p.scale;
        for (Prop q:props) if (q.kind.isPanel() && q!=p) {
            Vec3 qn=axis(q,new Vec3(0,0,1)), delta=new Vec3(q.x,q.y,q.z).subtract(pc);
            if (Math.abs(pn.dot(qn))<.9999 || Math.abs(delta.dot(pn))>.025) continue;
            Vec3 qx=axis(q,new Vec3(1,0,0)),qy=axis(q,new Vec3(0,1,0));
            double qh=half(q)*q.scale;
            boolean separated=false;
            for (Vec3 a:new Vec3[]{px,py,qx,qy}) {
                double r=ph*(Math.abs(px.dot(a))+Math.abs(py.dot(a)))+qh*(Math.abs(qx.dot(a))+Math.abs(qy.dot(a)));
                if (Math.abs(delta.dot(a))>=r-.0005) { separated=true; break; }
            }
            if (!separated) return true;
        }
        return false;
    }
    private static Vec3 axis(Prop p,Vec3 a) { return RigGeometry.rotate(a,RigGeometry.rotation(p)); }
    static void surface(Prop p,Vec3 point,Vec3 normal,Orientation orientation,Vec3 view,float spin,boolean grid) {
        Vec3 n=normal;
        if (orientation==Orientation.VERTICAL && Math.abs(n.y)>.5)
            n=new Vec3(-view.x,0,-view.z).normalize();
        if (orientation==Orientation.HORIZONTAL && Math.abs(n.y)<.5) n=new Vec3(0,1,0);
        if (n.lengthSqr()<.5) n=new Vec3(0,0,-1);
        p.yaw=Math.abs(n.y)>.999 ? 0 : (float)Math.toDegrees(Math.atan2(-n.x,-n.z));
        p.pitch=(float)Math.toDegrees(Math.asin(Math.max(-1,Math.min(1,n.y))));
        p.roll=spin;
        Quaternionf q=RigGeometry.rotation(p);
        double offset=.013;
        if (p.kind.isPanel() && Math.abs(n.dot(normal))<.5) offset=half(p)*p.scale+.013;
        Vec3 at=point.add(normal.scale(offset));
        if (Math.abs(n.dot(normal))<.5) at=at.add(n.scale(.013));
        if (grid && p.kind.isPanel()) {
            Vec3 reference=new Vec3(Math.floor(point.x),Math.floor(point.y),Math.floor(point.z));
            Vec3 v=RigGeometry.rotate(at.subtract(reference),new Quaternionf(q).conjugate());
            double size=p.kind.panelSize()*p.scale;
            v=new Vec3((Math.floor(v.x/size)+.5)*size,(Math.floor(v.y/size)+.5)*size,v.z);
            at=reference.add(RigGeometry.rotate(v,q));
        }
        p.x=at.x; p.y=at.y; p.z=at.z;
    }
}
