package studio.proximac.studioprops;

import java.util.UUID;

public final class Prop {
    public enum Kind {
        BROADCAST_CAMERA("Broadcast camera"), PEDESTAL_CAMERA("Pedestal camera"),
        CEILING_BOOM("Ceiling boom mic"), FLOOR_BOOM("Floor boom mic"),
        SPOTLIGHT("Studio spotlight"), SOFTBOX("Softbox"), TRUSS("Lighting truss"),
        MONITOR("Studio monitor"), ON_AIR("On air sign"),
        TELEPROMPTER("Teleprompter"), NEWS_DESK("News desk"), VIDEO_WALL("Video wall"),
        DESKTOP_MIC("Desktop microphone"), PRESENTER_CHAIR("Presenter chair"),
        CONTROL_CONSOLE("Control console"),
        TRUSS_T("T truss"), TRUSS_PLUS("Plus truss"), TRUSS_60("60 degree truss"),
        TRUSS_VERTICAL("Vertical truss"), TRUSS_SQUARE("Square frame truss"),
        PAR_LAMP("Truss PAR lamp"), MOVING_HEAD("Moving head"),
        PARTY_LAMP("Party lamp"), LED_BAR("Truss LED bar"),
        GREEN_PANEL("Green panel · 1 block"), GREEN_TILE("Green panel · ¼ block"),
        BLUE_PANEL("Blue panel · 1 block"), BLUE_TILE("Blue panel · ¼ block"),
        TRACKING_MARKER("Tracking marker"), CHROMA_STAND("Chroma backdrop stand"),
        CHROMA_ROLL("Chroma screen roll");
        public final String label;
        Kind(String label) { this.label = label; }
        public boolean isPanel() {
            return this==GREEN_PANEL || this==GREEN_TILE || this==BLUE_PANEL || this==BLUE_TILE;
        }
        public boolean isBlue() { return this==BLUE_PANEL || this==BLUE_TILE; }
        public float panelSize() { return this==GREEN_TILE || this==BLUE_TILE ? .25f : 1f; }
        public boolean isTruss() {
            return switch (this) {
                case TRUSS, TRUSS_T, TRUSS_PLUS, TRUSS_60, TRUSS_VERTICAL, TRUSS_SQUARE -> true;
                default -> false;
            };
        }
        public boolean isLamp() {
            return switch (this) {
                case PAR_LAMP, MOVING_HEAD, PARTY_LAMP, LED_BAR -> true;
                default -> false;
            };
        }
        public Kind next() { return values()[(ordinal() + 1) % values().length]; }
    }
    public String id = UUID.randomUUID().toString();
    public Kind kind = Kind.BROADCAST_CAMERA;
    public double x, y, z;
    public float yaw, pitch, roll, scale = 1;
    public float pan, tilt, height = 1, extension = 1, armAngle;
    public boolean lit = true;
    public int accent;
    public String image = "";
    public boolean beams = true;
    public float speed = 1;
    transient float livePan, liveTilt;
    public boolean supportsImage() {
        return switch (kind) {
            case NEWS_DESK, VIDEO_WALL, MONITOR, TELEPROMPTER -> true;
            default -> false;
        };
    }
    int accentTile() { return new int[]{6, 5, 12, 11, 9, 0}[Math.floorMod(accent, 6)]; }
    String accentName() { return new String[]{"Blue", "Red", "Green", "Amber", "White", "Dark"}[Math.floorMod(accent, 6)]; }

    public Prop copy() {
        Prop p = new Prop();
        p.kind = kind; p.x = x; p.y = y; p.z = z;
        p.yaw = yaw; p.pitch = pitch; p.roll = roll; p.scale = scale;
        p.pan = pan; p.tilt = tilt; p.height = height;
        p.extension = extension; p.armAngle = armAngle; p.lit = lit; p.accent = accent; p.image = image; p.beams = beams; p.speed = speed;
        return p;
    }
}
