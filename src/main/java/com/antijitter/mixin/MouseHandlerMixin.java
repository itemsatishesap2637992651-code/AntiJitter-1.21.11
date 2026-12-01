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

    private double lastValidDX = 0.0;
    private double lastValidDY = 0.0;

    // Sabit tutarken ve çok hafif kıpırdanmalarda sıfır titreme eşiği
    private static final double HARD_DEADZONE = 3.5;

    // Hareket ederken yönün bir anda tersine atlamasını kesen eşik
    private static final double REVERSAL_THRESHOLD = 4.0;

    // Tek karede gelebilecek uçuk dokunmatik sıçrama sınırı
    private static final double MAX_STEP = 140.0;

    private double filterAxis(double value, double lastValue) {
        if (Math.abs(value) < HARD_DEADZONE) {
            return 0.0;
        }

        // Önceki karede belirgin bir hareket varken bu karede aniden ters yöne küçük sıçrama gelirse yut
        if (Math.abs(lastValue) > REVERSAL_THRESHOLD && Math.signum(value) != Math.signum(lastValue)) {
            if (Math.abs(value) < Math.abs(lastValue) * 0.75) {
                return 0.0;
            }
        }

        if (Math.abs(value) > MAX_STEP) {
            return Math.copySign(MAX_STEP, value);
        }

        return value;
    }

    @Inject(method = "turnPlayer", at = @At("HEAD"))
    private void onTurnPlayer(double movementTime, CallbackInfo ci) {
        double filteredDX = filterAxis(this.accumulatedDX, this.lastValidDX);
        double filteredDY = filterAxis(this.accumulatedDY, this.lastValidDY);

        this.accumulatedDX = filteredDX;
        this.accumulatedDY = filteredDY;

        if (filteredDX != 0.0) {
            this.lastValidDX = filteredDX;
        } else if (Math.abs(this.accumulatedDX) < HARD_DEADZONE) {
            this.lastValidDX = 0.0;
        }

        if (filteredDY != 0.0) {
            this.lastValidDY = filteredDY;
        } else if (Math.abs(this.accumulatedDY) < HARD_DEADZONE) {
            this.lastValidDY = 0.0;
        }
    }
}
