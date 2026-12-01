package com.antijitter.mixin;

import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {

    @Shadow private double accumulatedDX;
    @Shadow private double accumulatedDY;

    // Durunca oynayan mikro değerleri keser. Hala durunca titriyorsa 3.0 yap.
    private static final double STOP_LIMIT = 2.0;

    @Inject(method = "turnPlayer", at = @At("HEAD"))
    private void onTurnPlayer(double movementTime, CallbackInfo ci) {
        if (Math.abs(this.accumulatedDX) < STOP_LIMIT) {
            this.accumulatedDX = 0.0;
        }
        if (Math.abs(this.accumulatedDY) < STOP_LIMIT) {
            this.accumulatedDY = 0.0;
        }
    }
}
