package de.slowhand.mixin;

import de.slowhand.SlowHandConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    /**
     * Verlängert die Schwung-Animation deiner eigenen Hand.
     * Nur Optik: Schaden, Cooldown und Treffer bleiben unverändert.
     */
    @Inject(method = "getCurrentSwingDuration", at = @At("RETURN"), cancellable = true, require = 0)
    private void slowhand$slowSwing(CallbackInfoReturnable<Integer> cir) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || (Object) this != mc.player) {
            return;
        }
        float factor = SlowHandConfig.factor();
        if (factor != 1.0f) {
            cir.setReturnValue(Math.max(1, Math.round(cir.getReturnValueI() * factor)));
        }
    }
}
