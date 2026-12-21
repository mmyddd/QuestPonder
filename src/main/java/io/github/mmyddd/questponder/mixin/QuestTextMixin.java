package io.github.mmyddd.questponder.mixin;

import net.minecraft.network.chat.Component;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "dev.ftb.mods.ftbquests.util.TextUtils", remap = false)
public abstract class QuestTextMixin {

    // FTB Library would resolve the contents of {...} as a translation key.
    @Inject(method = "parseRawText", at = @At("HEAD"), cancellable = true, require = 0)
    private static void questponder$keepPonderLine(String raw, CallbackInfoReturnable<Component> cir) {
        if (raw.trim().startsWith("{ponder:") && raw.trim().endsWith("}")) {
            cir.setReturnValue(Component.literal(raw));
        }
    }
}
