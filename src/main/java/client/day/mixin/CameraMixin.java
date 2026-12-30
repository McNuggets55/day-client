package client.day.mixin;

import client.day.DayClient;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Narrows the field of view while the zoom key is held. */
@Mixin(Camera.class)
public class CameraMixin {
    @Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
    private void dayclient$zoom(float partialTick, CallbackInfoReturnable<Float> cir) {
        if (DayClient.zooming()) cir.setReturnValue(cir.getReturnValueF() / 4f);
    }
}
