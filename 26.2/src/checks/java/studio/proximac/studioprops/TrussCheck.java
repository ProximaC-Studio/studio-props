package studio.proximac.studioprops;

import net.minecraft.world.phys.Vec3;

public final class TrussCheck {
    private static void check(boolean value,String message) {
        if (!value) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        for (Prop.Kind kind:Prop.Kind.values()) if (kind.isTruss()) {
            Prop p=new Prop(); p.kind=kind;
            p.x=5; p.y=70; p.z=3; p.yaw=90; p.pitch=30; p.roll=20; p.scale=1.5f; p.extension=2;
            for (int i=0;i<RigGeometry.ports(p).size();i++) {
                Vec3 end=RigGeometry.portWorld(p,i);
                var target=new TrussSnap.Target(p,i,end);
                for (Prop.Kind nextKind:Prop.Kind.values()) if (nextKind.isTruss()) {
                    Prop next=new Prop(); next.kind=nextKind;
                    TrussSnap.align(next,target);
                    check(RigGeometry.portWorld(next,0).distanceTo(end)<.0002,"Joined endpoints coincide");
                    check(RigGeometry.directionWorld(next,0).dot(RigGeometry.directionWorld(p,i))<-.9999,"Ports face each other");
                }
            }
            var end=RigGeometry.portWorld(p,0);
            check(TrussSnap.find(java.util.List.of(p),end.add(0,0,-4),new Vec3(0,0,1),10)!=null,"Find endpoint");
            check(TrussSnap.mount(java.util.List.of(p),new Vec3(5,70,3).add(0,0,-5),new Vec3(0,0,1),12)!=null,"Find mount");
        }
        check(TrussSnap.find(java.util.List.of(),Vec3.ZERO,new Vec3(0,0,1),12)==null,"Empty rig");
        System.out.println("Truss checks passed");
    }
}
