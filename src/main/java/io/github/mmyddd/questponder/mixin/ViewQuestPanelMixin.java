package io.github.mmyddd.questponder.mixin;

import net.minecraft.network.chat.Component;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.ftb.mods.ftblibrary.ui.TextField;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import io.github.mmyddd.questponder.client.QuestPonderField;

@Pseudo
@Mixin(targets = "dev.ftb.mods.ftbquests.client.gui.quests.ViewQuestPanel", remap = false)
public abstract class ViewQuestPanelMixin {

    @WrapOperation(method = "addDescriptionText", at = @At(value = "INVOKE",
            target = "Ldev/ftb/mods/ftblibrary/ui/TextField;setText(Lnet/minecraft/network/chat/Component;)Ldev/ftb/mods/ftblibrary/ui/TextField;"),
            require = 0)
    private TextField questponder$embed(TextField field, Component text, Operation<TextField> original) {
        return QuestPonderField.replace(original.call(field, text), text.getString().trim());
    }
}
