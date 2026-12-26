package studio.proximac.studioprops;

import java.util.UUID;

public final class Prop {
    public enum Kind {
        BROADCAST_CAMERA("Broadcast camera"), PEDESTAL_CAMERA("Pedestal camera"),
        CEILING_BOOM("Ceiling boom mic"), FLOOR_BOOM("Floor boom mic"),
        SPOTLIGHT("Studio spotlight"), SOFTBOX("Softbox"), TRUSS("Lighting truss"),
        MONITOR("Studio monitor"), ON_AIR("On air sign");
        public final String label;
        Kind(String label) { this.label = label; }
        public Kind next() { return values()[(ordinal() + 1) % values().length]; }
    }
    public String id = UUID.randomUUID().toString();
    public Kind kind = Kind.BROADCAST_CAMERA;
    public double x, y, z;
    public float yaw, pitch, roll, scale = 1;
    public float pan, tilt, height = 1, extension = 1, armAngle;
    public boolean lit = true;

    public Prop copy() {
        Prop p = new Prop();
        p.kind = kind; p.x = x; p.y = y; p.z = z;
        p.yaw = yaw; p.pitch = pitch; p.roll = roll; p.scale = scale;
        p.pan = pan; p.tilt = tilt; p.height = height;
        p.extension = extension; p.armAngle = armAngle; p.lit = lit;
        return p;
    }
}
