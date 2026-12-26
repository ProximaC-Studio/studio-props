package studio.proximac.studioprops;

import net.minecraft.world.phys.Vec3;

public final class PanelCheck {
    private static void check(boolean value,String message) {
        if (!value) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        for (float pitch:new float[]{0,90,-90,35}) for (float yaw:new float[]{0,90,37}) {
            Prop base=new Prop(); base.kind=Prop.Kind.GREEN_PANEL;
            base.x=120; base.y=65; base.z=-20; base.pitch=pitch; base.yaw=yaw;
            Prop small=new Prop(); small.kind=Prop.Kind.BLUE_TILE;
            var hit=new PanelSnap.Hit(base,new Vec3(.48,.1,0),3);
            PanelSnap.join(small,hit);
            check(!PanelSnap.overlaps(small,java.util.List.of(base)),"Adjacent mixed sizes do not overlap");
            Vec3 local=PanelSnap.local(base,new Vec3(small.x,small.y,small.z));
            check(Math.abs(local.x-.625)<.0002,"Edges meet");
            small.x=base.x; small.y=base.y; small.z=base.z;
            check(PanelSnap.overlaps(small,java.util.List.of(base)),"Overlap detected");
            small.x=base.x+10;
            check(!PanelSnap.overlaps(small,java.util.List.of(base)),"Separate panels");
        }
        Prop floor=new Prop(); floor.kind=Prop.Kind.GREEN_PANEL;
        PanelSnap.surface(floor,new Vec3(12.2,64,-2.3),new Vec3(0,1,0),
            PanelSnap.Orientation.AUTO,new Vec3(0,-1,0),0,true);
        check(Math.abs(floor.pitch-90)<.001 && Math.abs(floor.x-12.5)<.001,"Horizontal grid");
        System.out.println("Panel checks passed");
    }
}
