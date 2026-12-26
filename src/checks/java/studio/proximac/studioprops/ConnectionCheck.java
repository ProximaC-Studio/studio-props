package studio.proximac.studioprops;

public final class ConnectionCheck {
    public static void main(String[] args) {
        for (Prop.Kind a:Prop.Kind.values()) if (a.isTruss()) {
            Prop target=new Prop(); target.kind=a; target.yaw=37; target.pitch=23; target.roll=-15;
            target.x=12; target.y=64; target.z=-7; target.scale=1.5f; target.extension=2;
            for (int i=0;i<RigGeometry.ports(target).size();i++) {
                var point=RigGeometry.portWorld(target,i);
                var direction=RigGeometry.directionWorld(target,i);
                var snap=new TrussSnap.Target(target,i,point);
                for (Prop.Kind b:Prop.Kind.values()) if (b.isTruss()) {
                    Prop preview=new Prop(); preview.kind=b;
                    for (int port=0;port<RigGeometry.ports(preview).size();port++) for (int twist=0;twist<4;twist++) {
                        TrussSnap.align(preview,snap,port,twist);
                        if (RigGeometry.portWorld(preview,port).distanceTo(point)>.0005
                            || RigGeometry.directionWorld(preview,port).dot(direction)>-.9999)
                            throw new AssertionError("Invalid connection "+a+" / "+b+" / "+port+" / "+twist);
                    }
                }
            }
        }
        System.out.println("Connection checks passed");
    }
}
