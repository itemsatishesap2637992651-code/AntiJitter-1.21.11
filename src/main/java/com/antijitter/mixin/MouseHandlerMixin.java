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

    private double lastFilteredDX = 0.0;
    private double lastFilteredDY = 0.0;

    // Parmağın sabit dururkenki titreme eşiği (Piksel cinsinden)
    private static final double DEADZONE = 1.8;
    // Yumuşatma katsayısı (0.1 = çok yumuşak, 0.9 = keskin)
    private static final double SMOOTHING = 0.45;

    @Inject(method = "turnPlayer", at = @At("HEAD"))
    private void onTurnPlayer(double movementTime, CallbackInfo ci) {
        double dx = this.accumulatedDX;
        double dy = this.accumulatedDY;

        double magnitude = Math.hypot(dx, dy);

        // Eşik altındaki istemsiz dokunmatik titremeleri sıfırla
        if (magnitude < DEADZONE) {
            this.accumulatedDX = 0.0;
            this.accumulatedDY = 0.0;
            this.lastFilteredDX = 0.0;
            this.lastFilteredDY = 0.0;
            return;
        }

        // Hareket halindeki ani sıçramaları (jitter) yumuşat
        double filteredDX = lastFilteredDX + SMOOTHING * (dx - lastFilteredDX);
        double filteredDY = lastFilteredDY + SMOOTHING * (dy - lastFilteredDY);

        this.accumulatedDX = filteredDX;
        this.accumulatedDY = filteredDY;

        this.lastFilteredDX = filteredDX;
        this.lastFilteredDY = filteredDY;
    }
}
