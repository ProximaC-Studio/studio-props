package studio.proximac.studioprops.mixin;

import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import studio.proximac.studioprops.StudioPropsClient;

@Mixin(MouseHandler.class)
abstract class MouseHandlerMixin {
    @Unique private double studioProps$scrollRemainder;
    @Inject(method="onScroll",at=@At("HEAD"),cancellable=true)
    private void studioProps$scroll(long window,double horizontal,double vertical,CallbackInfo ci) {
        if (!StudioPropsClient.shardHeld()) { studioProps$scrollRemainder=0; return; }
        studioProps$scrollRemainder+=vertical;
        int steps=(int)studioProps$scrollRemainder;
        if (steps!=0) {
            studioProps$scrollRemainder-=steps;
            StudioPropsClient.shardScroll(Math.max(-12,Math.min(12,steps)));
        }
        ci.cancel();
    }
}
