package dev.duzzl.tradewatch.mixin;

import dev.duzzl.tradewatch.trade.MerchantScreenState;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MerchantScreen.class)
abstract class MerchantScreenMixin {
    @Inject(method = "extractContents", at = @At("TAIL"))
    private void tradewatch$overlay(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        MerchantScreen screen = (MerchantScreen) (Object) this;
        MerchantScreenState.extractOverlay(graphics, screen.width, screen.height);
    }
    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void tradewatch$clickOverlay(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        MerchantScreen screen = (MerchantScreen) (Object) this;
        if (MerchantScreenState.click(event.x(), event.y(), screen.width, screen.height)) cir.setReturnValue(true);
    }
}
