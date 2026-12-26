package studio.proximac.studioprops;

import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

final class ImageLibrary {
    private final Path directory=FabricLoader.getInstance().getConfigDir().resolve("studio-props/images");
    private final Map<String,Identifier> loaded=new HashMap<>();
    private final Set<String> failed=new HashSet<>();
    List<String> names() throws IOException {
        Files.createDirectories(directory);
        try (var files=Files.list(directory)) {
            return files.filter(Files::isRegularFile).map(p->p.getFileName().toString())
                .filter(n->n.matches("[a-z0-9_-]{1,48}\\.png")).sorted().toList();
        }
    }
    Identifier get(String name) { return loaded.get(name); }
    void ensure(String name) {
        if (name==null || !name.matches("[a-z0-9_-]{1,48}\\.png") || loaded.containsKey(name) || failed.contains(name)) return;
        try {
            if (loaded.size()>=64) throw new IOException("Image limit reached");
            Path file=directory.resolve(name);
            if (!Files.isRegularFile(file) || Files.size(file)>8_000_000) throw new IOException("Missing or oversized PNG");
            try (var stream=ImageIO.createImageInputStream(file.toFile())) {
                var readers=ImageIO.getImageReaders(stream);
                if (!readers.hasNext()) throw new IOException("Invalid image");
                var reader=readers.next();
                try {
                    reader.setInput(stream);
                    if (!reader.getFormatName().equalsIgnoreCase("png") || reader.getWidth(0)>1024 || reader.getHeight(0)>1024)
                        throw new IOException("Use a PNG up to 1024 × 1024");
                } finally { reader.dispose(); }
            }
            NativeImage image;
            try (var input=Files.newInputStream(file)) { image=NativeImage.read(input); }
            Identifier id=Identifier.parse("studio_props:dynamic/"+name.substring(0,name.length()-4));
            Minecraft.getInstance().getTextureManager().register(id,new DynamicTexture(() -> "studio props "+name,image));
            loaded.put(name,id);
        } catch (Exception e) {
            failed.add(name); System.err.println("[Studio Props] Cannot load image "+name+": "+e);
        }
    }
    void reload() {
        var manager=Minecraft.getInstance().getTextureManager();
        loaded.values().forEach(manager::release); loaded.clear(); failed.clear();
    }
}
