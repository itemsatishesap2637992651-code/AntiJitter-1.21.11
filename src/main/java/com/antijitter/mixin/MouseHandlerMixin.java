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

    // Parmağın sabit veya çok hafif durduğu anda oluşan kesirli mikro sızıntıları keser.
    // Yavaş ama bilinçli kaydırmaları kilitlememek için değeri düşük tutuyoruz.
    private static final double MICRO_NOISE_LIMIT = 0.65;

    // Aşırı uçuk dokunmatik sıçramalarını (glitch) sınırlamak için üst sınır.
    private static final double MAX_RAW_DELTA = 260.0;

    private double cleanAxis(double raw) {
        if (Double.isNaN(raw) || Double.isInfinite(raw)) {
            return 0.0;
        }

        // Tek karede gelen aşırı sıçramaları kırp
        if (Math.abs(raw) > MAX_RAW_DELTA) {
            raw = Math.copySign(MAX_RAW_DELTA, raw);
        }

        // Kesirli gürültüyü temizle, gerçek hareketi tam piksele sabitle
        double snapped = Math.rint(raw);
        if (Math.abs(snapped) < 1.0 && Math.abs(raw) < MICRO_NOISE_LIMIT) {
            return 0.0;
        }

        return snapped;
    }

    @Inject(method = "turnPlayer", at = @At("HEAD"))
    private void onTurnPlayer(double movementTime, CallbackInfo ci) {
        this.accumulatedDX = cleanAxis(this.accumulatedDX);
        this.accumulatedDY = cleanAxis(this.accumulatedDY);
    }
}
