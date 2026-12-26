package studio.proximac.studioprops;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.*;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import org.lwjgl.glfw.GLFW;
import java.io.IOException;

public final class StudioPropsClient implements ClientModInitializer {
    static Layouts layouts;
    static Prop selected, preview;
    static Prop.Kind brush = Prop.Kind.BROADCAST_CAMERA;
    static boolean visible = true;
    static ImageLibrary images;
    private static final Identifier ATLAS = Identifier.parse("studio_props:textures/studio_atlas.png");
    private static KeyMapping menu, place, select, edit, cancel, toggle, undo, rotate, snap, panelOrientation;
    private static PanelSnap.Orientation orientation=PanelSnap.Orientation.AUTO;
    private static boolean panelBlocked;
    private static PanelSnap.Join panelJoin;
    private static boolean snapping=true;
    private static float placementYaw;
    private static boolean migratedKeys;
    private static TrussSnap.Target snapTarget;
    private static String snapKey="";
    private static int snapChoice;
    private static TrussSnap.Mount mountTarget;
    @Override public void onInitializeClient() {
        images = new ImageLibrary();
        layouts = new Layouts(FabricLoader.getInstance().getConfigDir().resolve("studio-props/layouts"));
        try { layouts.load("default"); } catch (IOException e) { System.err.println("[Studio Props] "+e); }
        var category = KeyMapping.Category.register(Identifier.parse("studio_props:controls"));
        menu = key("menu", GLFW.GLFW_KEY_UNKNOWN, category);
        place = key("place", GLFW.GLFW_KEY_UNKNOWN, category);
        select = key("select", GLFW.GLFW_KEY_UNKNOWN, category);
        edit = key("edit", GLFW.GLFW_KEY_UNKNOWN, category);
        cancel = key("cancel", GLFW.GLFW_KEY_UNKNOWN, category);
        toggle = key("visibility", GLFW.GLFW_KEY_UNKNOWN, category);
        undo = key("undo", GLFW.GLFW_KEY_UNKNOWN, category);
        rotate = key("rotate_preview", GLFW.GLFW_KEY_UNKNOWN, category);
        snap = key("truss_snap", GLFW.GLFW_KEY_UNKNOWN, category);
        panelOrientation=key("panel_orientation",GLFW.GLFW_KEY_UNKNOWN,category);
        PropsCommands.register();
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        LevelRenderEvents.COLLECT_SUBMITS.register(ctx -> {
            Minecraft mc = Minecraft.getInstance();
            if (!visible || mc.level == null) return;
            Vec3 camera = ctx.gameRenderer().mainCamera().position();
            PoseStack stack = new PoseStack();
            var collector = ctx.submitNodeCollector();
            collector.submitCustomGeometry(stack, RenderTypes.entityCutout(ATLAS), (pose, out) -> {
                PoseStack local = new PoseStack();
                Mesh mesh = new Mesh(local, out);
                for (Prop p : layouts.props()) render(p, camera, local, mesh);
                if (preview != null && mc.gui.screen() == null &&
                    !preview.kind.isTruss() && !preview.kind.isLamp() && !preview.kind.isPanel())
                    render(preview, camera, local, mesh);
            });
            for (Prop p : layouts.props()) {
                var texture = images.get(p.image);
                if (texture != null && p.supportsImage() && new Vec3(p.x,p.y,p.z).distanceToSqr(camera)<=96*96)
                    collector.submitCustomGeometry(stack, RenderTypes.entityCutout(texture), (pose, out) -> {
                        PoseStack local = new PoseStack();
                        renderPanel(p,camera,local,new Mesh(local,out));
                    });
            }
            if (!RigLighting.beams.isEmpty() || (preview!=null && mc.gui.screen()==null &&
                (preview.kind.isTruss() || preview.kind.isLamp() || preview.kind.isPanel()))) {
                collector.submitCustomGeometry(stack, RenderTypes.entityTranslucent(ATLAS), (pose, out) -> {
                    PoseStack local = new PoseStack();
                    LightEffects.draw(new Mesh(local,out),camera);
                    drawBlueprint(mc,camera,local,out);
                });
            }
        });
    }
    private static void drawBlueprint(Minecraft mc, Vec3 camera, PoseStack stack, com.mojang.blaze3d.vertex.VertexConsumer out) {
        if (preview!=null && mc.gui.screen()==null && (preview.kind.isTruss() || preview.kind.isLamp() || preview.kind.isPanel())) {
            Mesh blueprint=new Mesh(stack,out,115);
            if (snapping && preview.kind.isTruss()) for (Prop p:layouts.props()) if (p.kind.isTruss()) {
                for (int i=0;i<RigGeometry.ports(p).size();i++) {
                    Vec3 point=RigGeometry.portWorld(p,i);
                    if (point.distanceToSqr(camera)>12*12) continue;
                    stack.pushPose(); stack.translate(point.x-camera.x,point.y-camera.y,point.z-camera.z);
                    float r=snapTarget!=null && snapTarget.prop()==p && snapTarget.index()==i ? .14f : .08f;
                    blueprint.box(-r,-r,-r,2*r,2*r,2*r,12);
                    stack.popPose();
                }
            }
            if (mountTarget!=null && preview.kind.isLamp()) {
                Vec3 point=mountTarget.point();
                stack.pushPose(); stack.translate(point.x-camera.x,point.y-camera.y,point.z-camera.z);
                blueprint.box(-.12f,-.12f,-.12f,.24f,.24f,.24f,12); stack.popPose();
            }
            if (panelBlocked && preview.kind.isPanel()) {
                stack.pushPose(); stack.translate(preview.x-camera.x,preview.y-camera.y,preview.z-camera.z);
                blueprint.box(-.05f,-.05f,-.05f,.1f,.1f,.1f,5); stack.popPose();
            }
            if (panelJoin!=null && preview.kind.isPanel()) {
                Vec3 point=panelJoin.center();
                stack.pushPose(); stack.translate(point.x-camera.x,point.y-camera.y,point.z-camera.z);
                blueprint.box(-.035f,-.035f,-.035f,.07f,.07f,.07f,12); stack.popPose();
            }
            render(preview,camera,stack,blueprint);
        }
    }
    private static KeyMapping key(String name, int code, KeyMapping.Category category) {
        return KeyMappingHelper.registerKeyMapping(new KeyMapping("key.studio_props."+name, code, category));
    }
    private static void render(Prop p, Vec3 cam, PoseStack s, Mesh mesh) {
        if (new Vec3(p.x,p.y,p.z).distanceToSqr(cam) > 96*96) return;
        s.pushPose();
        s.translate(p.x-cam.x,p.y-cam.y,p.z-cam.z);
        s.mulPose(Axis.YP.rotationDegrees(p.yaw));
        s.mulPose(Axis.XP.rotationDegrees(p.pitch));
        s.mulPose(Axis.ZP.rotationDegrees(p.roll));
        s.scale(p.scale,p.scale,p.scale);
        Models.draw(p,s,mesh);
        s.popPose();
    }
    private static void renderPanel(Prop p, Vec3 cam, PoseStack s, Mesh mesh) {
        s.pushPose(); s.translate(p.x-cam.x,p.y-cam.y,p.z-cam.z);
        s.mulPose(Axis.YP.rotationDegrees(p.yaw)); s.mulPose(Axis.XP.rotationDegrees(p.pitch));
        s.mulPose(Axis.ZP.rotationDegrees(p.roll)); s.scale(p.scale,p.scale,p.scale);
        ExtraModels.imagePanel(p,s,mesh); s.popPose();
    }
    static void action(String action) {
        Minecraft mc=Minecraft.getInstance();
        if (mc.level==null) return;
        switch (action) {
            case "menu" -> { preview=null; mc.setScreenAndShow(new StudioScreen()); }
            case "select" -> { preview=null; selected=pick(mc); message(selected==null?"No prop selected":selected.kind.label+" selected"); }
            case "edit" -> {
                if (selected!=null) { preview=null; mc.setScreenAndShow(new StudioScreen(selected)); }
                else message("Select a prop first");
            }
            case "cancel" -> { preview=null; selected=null; }
            case "toggle" -> { visible=!visible; message("Props "+(visible?"visible":"hidden")); }
            case "show" -> { visible=true; message("Props visible"); }
            case "hide" -> { visible=false; message("Props hidden"); }
            case "undo" -> {
                try { if (layouts.undo()) { selected=null; message("Undone"); } else message("Nothing to undo"); }
                catch (IOException e) { error(e); }
            }
            case "place" -> placePreview();
            case "snap" -> setSnap(!snapping);
            case "orientation" -> setOrientation(PanelSnap.Orientation.values()[(orientation.ordinal()+1)%3]);
            case "delete" -> {
                if (selected==null) { message("Select a prop first"); break; }
                layouts.remove(selected); selected=null; save(); message("Deleted selected prop");
            }
        }
    }
    public static boolean shardHeld() {
        Minecraft mc=Minecraft.getInstance();
        return mc!=null && mc.level!=null && mc.gui.screen()==null && mc.player!=null
            && mc.player.getMainHandItem().is(net.minecraft.world.item.Items.PRISMARINE_SHARD);
    }
    public static void shardClick() {
        if (!shardHeld()) return;
        if (preview==null) { message("Choose a prop with /props place <kind>"); return; }
        placePreview();
    }
    public static void shardScroll(int steps) {
        if (!shardHeld() || preview==null) return;
        if (preview.kind.isTruss() && snapTarget!=null) {
            int count=RigGeometry.ports(preview).size()*4;
            snapChoice=Math.floorMod(snapChoice+steps,count);
            message("Connection "+(snapChoice/4+1)+" · twist "+(snapChoice%4*90)+"°");
        } else {
            placementYaw+=steps*(preview.kind.isPanel()?90:15);
            message("Preview rotation: "+placementYaw+"°");
        }
    }
    static void setSnap(boolean value) { snapping=value; message("Snapping "+(value?"on":"off")); }
    static void setOrientation(PanelSnap.Orientation value) { orientation=value; message("Panel orientation: "+orientation); }
    static void rotatePreview(float degrees) {
        if (preview==null) { message("Choose a prop first"); return; }
        placementYaw+=degrees; message("Preview rotation: "+placementYaw+" degrees");
    }
    static void loadLayout(String name) {
        try {
            layouts.load(name); selected=null; preview=null; visible=true; message("Loaded layout "+layouts.name());
        } catch (IOException | IllegalArgumentException e) { error(e); }
    }
    private static void placePreview() {
        Minecraft mc=Minecraft.getInstance();
        if (preview==null) { message("Choose a prop with /props choose <name>"); return; }
        updatePreview(mc);
        if (preview.kind.isPanel() && panelBlocked) { message("Panel overlaps another panel"); return; }
        Prop p=preview.copy(); p.kind=brush;
        try {
            layouts.add(p); layouts.save(); selected=p; visible=true;
            if (p.kind.isTruss() || p.kind.isLamp() || p.kind.isPanel()) {
                preview=new Prop(); preview.kind=p.kind;
                message(p.kind.label+" placed. Continue placing or cancel.");
            } else { preview=null; message("Placed "+p.kind.label); }
        } catch (IOException | IllegalStateException e) { error(e); }
    }
    private static void migrateKeys(Minecraft mc) {
        if (migratedKeys) return;
        migratedKeys=true;
        var flag=FabricLoader.getInstance().getConfigDir().resolve("studio-props/keybinds-v041.flag");
        if (java.nio.file.Files.exists(flag)) return;
        KeyMapping[] keys={menu,place,select,edit,cancel,toggle,undo,rotate,snap,panelOrientation};
        int[] old={GLFW.GLFW_KEY_G,GLFW.GLFW_KEY_P,GLFW.GLFW_KEY_O,GLFW.GLFW_KEY_K,GLFW.GLFW_KEY_J,
            GLFW.GLFW_KEY_V,GLFW.GLFW_KEY_Z,GLFW.GLFW_KEY_R,GLFW.GLFW_KEY_N,GLFW.GLFW_KEY_H};
        boolean changed=false;
        for (int i=0;i<keys.length;i++) {
            var previous=com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM.getOrCreate(old[i]);
            if (keys[i].saveString().equals(previous.getName())) {
                keys[i].setKey(com.mojang.blaze3d.platform.InputConstants.UNKNOWN); changed=true;
            }
        }
        if (changed) { KeyMapping.resetMapping(); mc.options.save(); }
        try {
            java.nio.file.Files.createDirectories(flag.getParent());
            java.nio.file.Files.writeString(flag,"Previous default Studio Props bindings were cleared.\n");
        } catch (IOException e) { System.err.println("[Studio Props] Cannot save key migration: "+e); }
    }
    private void tick(Minecraft mc) {
        migrateKeys(mc);
        RigLighting.update(mc,layouts.props());
        if (mc.level == null) { preview=null; selected=null; return; }
        for (Prop p:layouts.props()) if (p.supportsImage()) images.ensure(p.image);
        if (mc.gui.screen() != null) return;
        PropsCommands.drain();
        if (mc.gui.screen() != null) return;
        while (menu.consumeClick()) { preview=null; mc.setScreenAndShow(new StudioScreen()); }
        if (mc.gui.screen() != null) return;
        while (toggle.consumeClick()) { visible=!visible; message("Props "+(visible?"visible":"hidden")); }
        while (cancel.consumeClick()) { preview=null; selected=null; }
        while (undo.consumeClick()) {
            try { if (layouts.undo()) { selected=null; message("Undone"); } }
            catch (IOException e) { error(e); }
        }
        while (select.consumeClick()) { preview=null; selected=pick(mc); message(selected==null?"No prop selected":selected.kind.label+" selected"); }
        while (edit.consumeClick()) {
            if (selected!=null) { preview=null; mc.setScreenAndShow(new StudioScreen(selected)); }
            else message("Select a prop first");
        }
        if (mc.gui.screen() != null) return;
        while (snap.consumeClick()) { snapping=!snapping; message("Rig snapping "+(snapping?"on":"off")); }
        while (panelOrientation.consumeClick()) {
            orientation=PanelSnap.Orientation.values()[(orientation.ordinal()+1)%3];
            message("Panel orientation: "+orientation);
        }
        while (rotate.consumeClick()) {
            if (preview!=null) placementYaw+=preview.kind.isPanel()?(mc.hasShiftDown()?15:90):(mc.hasShiftDown()?45:15);
        }
        if (preview != null) updatePreview(mc);
        while (place.consumeClick()) placePreview();
    }
    static void arm(Prop.Kind kind) {
        brush=kind; preview=new Prop(); preview.kind=kind; visible=true; placementYaw=0; snapTarget=null; mountTarget=null;
        snapKey=""; snapChoice=0;
        message(kind.isPanel()?"Aim at a surface. Use /props orientation to change orientation.":"Aim at a surface, then use /props place.");
    }
    private static void updatePreview(Minecraft mc) {
        Camera c=mc.gameRenderer.mainCamera();
        Vec3 start=c.position(), dir=new Vec3(c.forwardVector()), end=start.add(dir.scale(12));
        HitResult hit=mc.level.clip(new ClipContext(start,end,ClipContext.Block.OUTLINE,
            ClipContext.Fluid.NONE, mc.getCameraEntity()));
        Vec3 pos=hit.getType()==HitResult.Type.MISS?start.add(dir.scale(4)):hit.getLocation();
        preview.x=pos.x; preview.y=pos.y; preview.z=pos.z; preview.yaw=180-c.yRot()+placementYaw;
        snapTarget=null; mountTarget=null; panelJoin=null; panelBlocked=false;
        if (preview.kind.isPanel() || preview.kind==Prop.Kind.TRACKING_MARKER) {
            double range=hit.getType()==HitResult.Type.MISS?12:start.distanceTo(hit.getLocation())+.06;
            double margin=preview.kind.isPanel() && snapping ? preview.kind.panelSize()/2+.15 : 0;
            PanelSnap.Hit panel=PanelSnap.hit(layouts.props(),start,dir,range,margin);
            if (preview.kind==Prop.Kind.TRACKING_MARKER && panel!=null) {
                Prop base=panel.panel();
                Vec3 local=panel.local();
                Vec3 point=RigGeometry.world(base,new Vec3(local.x,local.y,Math.copySign(.028/base.scale,local.z==0?1:local.z)));
                preview.x=point.x; preview.y=point.y; preview.z=point.z;
                preview.yaw=base.yaw; preview.pitch=base.pitch; preview.roll=base.roll;
                return;
            }
            if (preview.kind.isPanel() && snapping && panel!=null) {
                panelJoin=PanelSnap.join(preview,panel);
            } else {
                Vec3 normal;
                if (hit instanceof BlockHitResult block && hit.getType()==HitResult.Type.BLOCK) {
                    var face=block.getDirection(); normal=new Vec3(face.getStepX(),face.getStepY(),face.getStepZ());
                } else normal=new Vec3(-dir.x,0,-dir.z).normalize();
                PanelSnap.surface(preview,pos,normal,preview.kind.isPanel()?orientation:PanelSnap.Orientation.AUTO,
                    dir,placementYaw,snapping);
            }
            if (preview.kind.isPanel()) panelBlocked=PanelSnap.overlaps(preview,layouts.props());
            return;
        }
        if (preview.kind.isTruss() || preview.kind.isLamp()) {
            preview.pitch=0; preview.roll=0; preview.scale=1; preview.extension=1;
            if (snapping) {
                double range=hit.getType()==HitResult.Type.MISS?12:start.distanceTo(hit.getLocation())+.25;
                if (preview.kind.isTruss()) {
                    snapTarget=TrussSnap.find(layouts.props(),start,dir,range);
                    if (snapTarget!=null) {
                        String key=snapTarget.prop().id+":"+snapTarget.index()+":"+preview.kind;
                        if (!key.equals(snapKey)) { snapKey=key; snapChoice=0; }
                        int ports=RigGeometry.ports(preview).size();
                        snapChoice=Math.floorMod(snapChoice,ports*4);
                        TrussSnap.align(preview,snapTarget,snapChoice/4,snapChoice%4);
                    } else { snapKey=""; snapChoice=0; }
                } else {
                    mountTarget=TrussSnap.mount(layouts.props(),start,dir,range);
                    if (mountTarget!=null) {
                        Vec3 mount=mountTarget.point();
                        preview.x=mount.x; preview.y=mount.y; preview.z=mount.z; preview.yaw=mountTarget.prop().yaw;
                    }
                }
            }
        }
    }
    private static Prop pick(Minecraft mc) {
        Camera c=mc.gameRenderer.mainCamera();
        Vec3 origin=c.position(), dir=new Vec3(c.forwardVector());
        HitResult block=mc.level.clip(new ClipContext(origin,origin.add(dir.scale(12)),
            ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,mc.getCameraEntity()));
        float nearest=block.getType()==HitResult.Type.MISS?12:(float)origin.distanceTo(block.getLocation())+.05f;
        Prop best=null;
        for (Prop p:layouts.props()) {
            Vec3 relative=origin.subtract(p.x,p.y,p.z);
            if (relative.length()>80) continue;
            PoseStack stack=new PoseStack();
            stack.mulPose(Axis.YP.rotationDegrees(p.yaw));
            stack.mulPose(Axis.XP.rotationDegrees(p.pitch));
            stack.mulPose(Axis.ZP.rotationDegrees(p.roll));
            stack.scale(p.scale,p.scale,p.scale);
            Mesh mesh=new Mesh(stack,new org.joml.Vector3f((float)relative.x,(float)relative.y,(float)relative.z),
                new org.joml.Vector3f((float)dir.x,(float)dir.y,(float)dir.z));
            Models.draw(p,stack,mesh);
            if (mesh.nearest<nearest) { nearest=mesh.nearest; best=p; }
        }
        return best;
    }
    static void message(String text) {
        Minecraft mc=Minecraft.getInstance();
        if (mc.player!=null) mc.player.sendOverlayMessage(Component.literal("[Studio Props] "+text));
    }
    static void error(Exception e) { System.err.println("[Studio Props] "+e); message("Save/load failed: "+e.getMessage()); }
    static void save() {
        try { layouts.save(); } catch (IOException e) { error(e); }
    }
}
