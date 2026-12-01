package mod.emt.hyxcate.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import mod.emt.hyxcate.capability.CapabilityCelestialEvent;
import mod.emt.hyxcate.config.HyxcateGeneralConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityRenderer.class)
public abstract class HyxcateLightmapGammaMixin {
    @Shadow
    @Final
    private Minecraft mc;

    @SuppressWarnings("LocalMayBeArgsOnly")
    @ModifyExpressionValue(method = "updateLightmap", at = @At(value = "FIELD", target = "Lnet/minecraft/client/settings/GameSettings;gammaSetting:F", opcode = Opcodes.GETFIELD))
    private float hyxcate$modifyLightmapGamma(float original, @Local(ordinal = 0) int lightmapIndex, @Local(ordinal = 9) LocalFloatRef red, @Local(ordinal = 10) LocalFloatRef green, @Local(ordinal = 11) LocalFloatRef blue) {
        if (original == 0.0F || this.mc.world == null || !HyxcateGeneralConfig.GENERAL.eventTint) {
            return original;
        }

        int skyLight = lightmapIndex / 16;
        if (!HyxcateGeneralConfig.GENERAL.eventTintUnderground && skyLight == 0) {
            return original;
        }

        CapabilityCelestialEvent cap = CapabilityCelestialEvent.get(this.mc.world);
        if (cap == null) {
            return original;
        }

        boolean active = (cap.currentSolarEvent != null && cap.currentSolarEvent.getLightmapColor() != 0) || (cap.currentLunarEvent != null && cap.currentLunarEvent.getLightmapColor() != 0);
        if (!active) {
            return original;
        }

        float r = red.get();
        float g = green.get();
        float b = blue.get();
        float max = Math.max(r, Math.max(g, b));

        if (max <= 0.0F) {
            return 0.0F;
        }

        float inverse = 1.0F - max;
        float squared = inverse * inverse;
        float corrected = 1.0F - squared * squared;
        float brightness = max + (corrected - max) * original;
        float multiplier = brightness / max;

        red.set(Math.min(1.0F, r * multiplier));
        green.set(Math.min(1.0F, g * multiplier));
        blue.set(Math.min(1.0F, b * multiplier));

        return 0.0F;
    }
}