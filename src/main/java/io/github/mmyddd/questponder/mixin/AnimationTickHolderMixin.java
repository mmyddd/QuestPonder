package io.github.mmyddd.questponder.mixin;

import io.github.mmyddd.questponder.client.PreviewClock;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.ponder.api.level.PonderLevel;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;

@Mixin(value = AnimationTickHolder.class, remap = false)
public abstract class AnimationTickHolderMixin {
    @ModifyReturnValue(method = "getTicks(Lnet/minecraft/world/level/LevelAccessor;)I", at = @At("RETURN"))
    private static int questponder$ticks(int original, LevelAccessor level) {
        if (!(level instanceof PonderLevel)) return original;
        PreviewClock clock = PreviewClock.forLevel(level);
        return clock == null ? original : clock.ticks();
    }

    @ModifyReturnValue(method = "getPartialTicks(Lnet/minecraft/world/level/LevelAccessor;)F", at = @At("RETURN"))
    private static float questponder$partial(float original, LevelAccessor level) {
        if (!(level instanceof PonderLevel)) return original;
        PreviewClock clock = PreviewClock.forLevel(level);
        return clock == null ? original : clock.partial();
    }
}
