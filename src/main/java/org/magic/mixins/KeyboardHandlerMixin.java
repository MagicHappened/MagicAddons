package org.magic.mixins;

import org.magic.magicaddons.util.ErrorReporter;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.KeyEvent;
import com.mojang.blaze3d.platform.InputConstants;
import org.magic.magicaddons.commands.debug.CropCollector;
import org.magic.magicaddons.ui.screens.CollectScreen;
import org.magic.magicaddons.util.compat.McCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public class KeyboardHandlerMixin {

    @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
    private void magicaddons$openCollectChecklist(long window, int action, KeyEvent event, CallbackInfo ci) {
        if (action != InputConstants.PRESS) return;
        if (event.key() != InputConstants.KEY_G) return;

        if (McCompat.INSTANCE.currentScreen() != null) return;
        try {
            if (!CropCollector.INSTANCE.isCollectorActive()) return;
            McCompat.INSTANCE.setScreen(new CollectScreen());
        } catch (Throwable error) {
            ErrorReporter.INSTANCE.report("the collector key", error);
            return;
        }
        ci.cancel();
    }
}
