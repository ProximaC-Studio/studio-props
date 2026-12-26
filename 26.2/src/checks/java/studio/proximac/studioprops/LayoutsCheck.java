package studio.proximac.studioprops;

import java.nio.file.*;
import java.util.Comparator;

public final class LayoutsCheck {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
    public static void main(String[] args) throws Exception {
        Path dir=Files.createTempDirectory("studio-props-check");
        try {
            Layouts layouts=new Layouts(dir);
            layouts.load("default");
            Prop p=new Prop(); p.kind=Prop.Kind.CEILING_BOOM; p.x=12.25; p.pan=35;
            layouts.add(p); layouts.save();
            layouts.checkpoint(); p.pan=80; layouts.save();
            check(layouts.undo(),"Undo available");
            check(layouts.props().get(0).pan==35,"Undo restores previous settings");
            layouts.saveAs("News_Set");
            check(layouts.names().contains("news_set"),"Named layouts listed");
            layouts.createBlank("interview");
            check(layouts.props().isEmpty(),"New layout is empty");
            layouts.load("news_set");
            check(layouts.props().size()==1 && layouts.props().get(0).x==12.25,"Layout round trip");
            check(layouts.props().get(0).kind==Prop.Kind.CEILING_BOOM,"Kind round trip");
            try { layouts.load("../escape"); throw new AssertionError("Unsafe name accepted"); }
            catch (IllegalArgumentException expected) {}
            try { layouts.saveAs("news_set"); throw new AssertionError("Existing layout overwritten"); }
            catch (java.io.IOException expected) {}
            Files.writeString(dir.resolve("broken.json"), "{bad");
            try { layouts.load("broken"); throw new AssertionError("Broken layout accepted"); }
            catch (java.io.IOException expected) {}
            check(layouts.name().equals("news_set"),"Failed load leaves current layout intact");
        } finally {
            try (var files=Files.walk(dir)) {
                for (Path path:files.sorted(Comparator.reverseOrder()).toList()) Files.delete(path);
            }
        }
        System.out.println("Layout checks passed");
    }
}
