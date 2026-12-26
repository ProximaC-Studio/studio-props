package studio.proximac.studioprops;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

final class Layouts {
    private static final Gson JSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path directory;
    private final Deque<String> history = new ArrayDeque<>();
    private List<Prop> props = new ArrayList<>();
    private String name = "default";
    Layouts(Path directory) { this.directory = directory; }
    List<Prop> props() { return Collections.unmodifiableList(props); }
    String name() { return name; }
    static String validName(String input) {
        if (input == null || !input.matches("[a-zA-Z0-9_-]{1,48}"))
            throw new IllegalArgumentException("Use 1–48 letters, digits, hyphens or underscores.");
        return input.toLowerCase(Locale.ROOT);
    }
    List<String> names() throws IOException {
        if (!Files.exists(directory)) return List.of("default");
        try (var stream = Files.list(directory)) {
            var names = new TreeSet<String>();
            names.add("default");
            stream.filter(p -> p.getFileName().toString().matches("[a-z0-9_-]{1,48}\\.json"))
                .forEach(p -> names.add(p.getFileName().toString().replaceFirst("\\.json$", "")));
            return new ArrayList<>(names);
        }
    }
    void load(String requested) throws IOException {
        String n = validName(requested);
        Path file = directory.resolve(n+".json");
        List<Prop> loaded;
        if (!Files.exists(file) && n.equals("default")) loaded = new ArrayList<>();
        else {
            if (Files.size(file) > 4_000_000) throw new IOException("Layout is too large");
            try {
                Data data = JSON.fromJson(Files.readString(file), Data.class);
                if (data == null || data.version != 1 || data.props == null || data.props.size() > 2000)
                    throw new IllegalArgumentException("Unsupported layout");
                loaded = new ArrayList<>(data.props);
                for (Prop p : loaded) validate(p);
            } catch (RuntimeException e) { throw new IOException("Invalid layout: "+e.getMessage(), e); }
        }
        props = loaded; name = n; history.clear();
    }
    private static void validate(Prop p) {
        if (p==null || p.kind==null || p.id==null || !Double.isFinite(p.x) || !Double.isFinite(p.y)
            || !Double.isFinite(p.z) || !Float.isFinite(p.yaw) || !Float.isFinite(p.pitch)
            || !Float.isFinite(p.roll) || !Float.isFinite(p.pan) || !Float.isFinite(p.tilt)
            || !Float.isFinite(p.armAngle) || !(p.scale>=.1f && p.scale<=10)
            || !(p.speed>=0 && p.speed<=4) || !(p.height>=.4f && p.height<=3) || !(p.extension>=.25f && p.extension<=4))
            throw new IllegalArgumentException("Invalid prop");
    }
    private static final class Data {
        int version = 1;
        List<Prop> props;
        Data(List<Prop> props) { this.props = props; }
    }
    private String snapshot() { return JSON.toJson(new Data(props)); }
    void checkpoint() {
        history.addLast(snapshot());
        if (history.size() > 50) history.removeFirst();
    }
    boolean undo() throws IOException {
        if (history.isEmpty()) return false;
        props = new ArrayList<>(JSON.fromJson(history.removeLast(), Data.class).props);
        save(); return true;
    }
    void add(Prop p) {
        if (props.size() >= 2000) throw new IllegalStateException("Layout has reached 2000 props");
        checkpoint(); props.add(p);
    }
    void remove(Prop p) { checkpoint(); props.remove(p); }
    void save() throws IOException { write(name, false); }
    void createBlank(String requested) throws IOException {
        String n = validName(requested);
        if (n.equals("default") || Files.exists(directory.resolve(n+".json")))
            throw new IOException("Layout already exists");
        List<Prop> previous = props;
        props = new ArrayList<>();
        try { write(n, true); }
        catch (IOException e) { props = previous; throw e; }
        name = n; history.clear();
    }
    void saveAs(String requested) throws IOException {
        String n = validName(requested);
        if (Files.exists(directory.resolve(n+".json"))) throw new IOException("Layout already exists");
        write(n, true); name = n; history.clear();
    }
    private void write(String target, boolean newFile) throws IOException {
        Files.createDirectories(directory);
        Path dest = directory.resolve(target+".json");
        Path temp = Files.createTempFile(directory, "layout-", ".tmp");
        try {
            Files.writeString(temp, snapshot());
            if (newFile) Files.move(temp, dest);
            else {
                try { Files.move(temp, dest, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
                catch (AtomicMoveNotSupportedException e) { Files.move(temp, dest, StandardCopyOption.REPLACE_EXISTING); }
            }
        } finally { Files.deleteIfExists(temp); }
    }
}
