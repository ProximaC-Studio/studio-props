package studio.proximac.studioprops;

import net.minecraft.world.phys.Vec3;

public final class TrussCheck {
    private static void check(boolean value,String message) {
        if (!value) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        Prop p=new Prop(); p.kind=Prop.Kind.TRUSS;
        p.x=5; p.y=70; p.z=3; p.yaw=90; p.pitch=30; p.roll=20; p.scale=1.5f; p.extension=2;
        for (int side:new int[]{-1,1}) {
            Vec3 end=TrussSnap.endpoint(p,side);
            Vec3 origin=end.add(0,0,-4), dir=new Vec3(0,0,1);
            var target=TrussSnap.find(java.util.List.of(p),origin,dir,10);
            check(target!=null && target.side()==side,"Find endpoint");
            Prop next=new Prop(); next.kind=Prop.Kind.TRUSS;
            TrussSnap.align(next,target);
            check(TrussSnap.endpoint(next,-side).distanceTo(end)<.0001,"Joined endpoints coincide");
        }
        check(TrussSnap.find(java.util.List.of(p),new Vec3(100,0,0),new Vec3(0,0,1),12)==null,"Out of range");
        System.out.println("Truss checks passed");
    }
}
