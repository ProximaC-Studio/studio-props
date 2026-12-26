package studio.proximac.studioprops;

import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import java.util.List;

final class RigGeometry {
    static final Vec3 Z=new Vec3(0,0,1), X=new Vec3(1,0,0), Y=new Vec3(0,1,0);
    record Bar(Vec3 a,Vec3 b) {}
    record Port(Vec3 point,Vec3 direction) {}
    static Quaternionf rotation(Prop p) {
        float r=(float)Math.PI/180;
        return new Quaternionf().rotationYXZ(p.yaw*r,p.pitch*r,p.roll*r);
    }
    static Vec3 rotate(Vec3 v,Quaternionf q) {
        Vector3f a=new Vector3f((float)v.x,(float)v.y,(float)v.z).rotate(q);
        return new Vec3(a.x,a.y,a.z);
    }
    static Vec3 world(Prop p,Vec3 local) {
        return new Vec3(p.x,p.y,p.z).add(rotate(local.scale(p.scale),rotation(p)));
    }
    static List<Port> ports(Prop p) {
        double e=p.extension;
        return switch(p.kind) {
            case TRUSS -> radial(e,Z.scale(-1),Z);
            case TRUSS_VERTICAL -> radial(e,Y.scale(-1),Y);
            case TRUSS_T -> radial(e,Z.scale(-1),Z,X);
            case TRUSS_PLUS -> radial(e,Z.scale(-1),Z,X.scale(-1),X);
            case TRUSS_60 -> radial(e,Z.scale(-1),new Vec3(Math.sqrt(3)/2,0,.5));
            case TRUSS_SQUARE -> List.of(
                new Port(new Vec3(-e,0,-e),new Vec3(-1,0,-1).normalize()),
                new Port(new Vec3(e,0,-e),new Vec3(1,0,-1).normalize()),
                new Port(new Vec3(e,0,e),new Vec3(1,0,1).normalize()),
                new Port(new Vec3(-e,0,e),new Vec3(-1,0,1).normalize()));
            default -> List.of();
        };
    }
    private static List<Port> radial(double e,Vec3... dirs) {
        return java.util.Arrays.stream(dirs).map(d->new Port(d.scale(e),d)).toList();
    }
    static List<Bar> bars(Prop p) {
        if (p.kind==Prop.Kind.TRUSS_SQUARE) {
            double e=p.extension;
            Vec3 a=new Vec3(-e,0,-e),b=new Vec3(e,0,-e),c=new Vec3(e,0,e),d=new Vec3(-e,0,e);
            return List.of(new Bar(a,b),new Bar(b,c),new Bar(c,d),new Bar(d,a));
        }
        List<Port> ports=ports(p);
        if (p.kind==Prop.Kind.TRUSS || p.kind==Prop.Kind.TRUSS_VERTICAL)
            return List.of(new Bar(ports.get(0).point,ports.get(1).point));
        return ports.stream().map(port->new Bar(Vec3.ZERO,port.point)).toList();
    }
    static Vec3 portWorld(Prop p,int index) { return world(p,ports(p).get(index).point); }
    static Vec3 directionWorld(Prop p,int index) { return rotate(ports(p).get(index).direction,rotation(p)).normalize(); }
}
