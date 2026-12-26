package studio.proximac.studioprops.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import studio.proximac.studioprops.StudioPropsClient;

@Mixin(Minecraft.class)
abstract class MinecraftMixin {
    @Shadow private int rightClickDelay;
    @Inject(method="startAttack",at=@At("HEAD"),cancellable=true)
    private void studioProps$attack(CallbackInfoReturnable<Boolean> ci) {
        if (StudioPropsClient.shardHeld()) {
            StudioPropsClient.shardClick(); ci.setReturnValue(false);
        }
    }
    @Inject(method="startUseItem",at=@At("HEAD"),cancellable=true)
    private void studioProps$use(CallbackInfo ci) {
        if (StudioPropsClient.shardHeld()) {
            StudioPropsClient.shardClick(); rightClickDelay=4; ci.cancel();
        }
    }
    @Inject(method="continueAttack",at=@At("HEAD"),cancellable=true)
    private void studioProps$continueAttack(boolean attacking,CallbackInfo ci) {
        if (StudioPropsClient.shardHeld()) ci.cancel();
    }
}
