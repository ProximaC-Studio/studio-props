package studio.proximac.studioprops;

import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Locale;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.*;

final class PropsCommands {
    private static final ArrayDeque<Runnable> pending=new ArrayDeque<>();
    private static void queue(Runnable action) { pending.addLast(action); }
    static void drain() { while (!pending.isEmpty()) pending.removeFirst().run(); }
    private static LiteralArgumentBuilder<FabricClientCommandSource> action(String name,String action) {
        return literal(name).executes(ctx->{ queue(()->StudioPropsClient.action(action)); return 1; });
    }
    static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher,registry)->{
            var root=action("props","menu");
            root.then(literal("help").executes(ctx->{
                var source=ctx.getSource();
                for (String line:new String[]{
                    "/props — open browser",
                    "/props choose <kind> — preview a prop; /props place to place it",
                    "/props select | edit | delete | cancel | undo",
                    "/props show | hide | toggle",
                    "/props snap [on|off|toggle]",
                    "/props orientation [auto|vertical|horizontal]",
                    "/props rotate <degrees>",
                    "/props layout <name> — load a saved layout",
                    "/props list — list prop names"
                }) source.sendFeedback(Component.literal(line));
                return 1;
            }));
            for (String name:new String[]{"select","edit","delete","cancel","undo","show","hide","toggle"})
                root.then(action(name,name));
            root.then(action("open","menu"));
            root.then(action("confirm","place"));
            root.then(literal("choose").then(kindArgument()));
            root.then(literal("place").executes(ctx->{queue(()->StudioPropsClient.action("place")); return 1;})
                .then(kindArgument()));
            root.then(literal("list").executes(ctx->{
                ctx.getSource().sendFeedback(Component.literal("Props: "+String.join(", ",
                    Arrays.stream(Prop.Kind.values()).map(PropsCommands::id).toList())));
                return 1;
            }));
            var snap=action("snap","snap");
            snap.then(literal("on").executes(ctx->{queue(()->StudioPropsClient.setSnap(true)); return 1;}));
            snap.then(literal("off").executes(ctx->{queue(()->StudioPropsClient.setSnap(false)); return 1;}));
            snap.then(action("toggle","snap")); root.then(snap);
            var orientation=action("orientation","orientation");
            for (var o:PanelSnap.Orientation.values())
                orientation.then(literal(o.name().toLowerCase(Locale.ROOT)).executes(ctx->{
                    queue(()->StudioPropsClient.setOrientation(o)); return 1;
                }));
            root.then(orientation);
            root.then(literal("rotate").executes(ctx->{queue(()->StudioPropsClient.rotatePreview(90)); return 1;}).then(argument("degrees",FloatArgumentType.floatArg(-360,360))
                .executes(ctx->{
                    float degrees=FloatArgumentType.getFloat(ctx,"degrees");
                    queue(()->StudioPropsClient.rotatePreview(degrees)); return 1;
                })));
            root.then(literal("layout").then(argument("name",StringArgumentType.word())
                .suggests((ctx,builder)->{
                    try {
                        for (String n:StudioPropsClient.layouts.names())
                            if (n.startsWith(builder.getRemaining().toLowerCase(Locale.ROOT))) builder.suggest(n);
                    } catch (java.io.IOException ignored) {}
                    return builder.buildFuture();
                }).executes(ctx->{
                    String name=StringArgumentType.getString(ctx,"name");
                    queue(()->StudioPropsClient.loadLayout(name)); return 1;
                })));
            dispatcher.register(root);
        });
    }
    private static RequiredArgumentBuilder<FabricClientCommandSource,String> kindArgument() {
        return argument("kind",StringArgumentType.word()).suggests((ctx,builder)->{
            String prefix=builder.getRemaining().toLowerCase(Locale.ROOT);
            for (Prop.Kind k:Prop.Kind.values()) if (id(k).startsWith(prefix)) builder.suggest(id(k));
            return builder.buildFuture();
        }).executes(ctx->{
            String name=StringArgumentType.getString(ctx,"kind");
            for (Prop.Kind k:Prop.Kind.values()) if (id(k).equals(name)) {
                queue(()->StudioPropsClient.arm(k)); return 1;
            }
            ctx.getSource().sendError(Component.literal("Unknown prop. Use /props list."));
            return 0;
        });
    }
    private static String id(Prop.Kind kind) { return kind.name().toLowerCase(Locale.ROOT); }
}
