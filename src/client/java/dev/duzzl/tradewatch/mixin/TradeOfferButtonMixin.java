package dev.duzzl.tradewatch.mixin;

import dev.duzzl.tradewatch.trade.MerchantScreenState;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Since 26.4 each trade row is a real button widget, so the highlight is drawn per button. */
@Mixin(targets = "net.minecraft.client.gui.screens.inventory.MerchantScreen$TradeOfferButton")
abstract class TradeOfferButtonMixin {
    @Shadow @Final private MerchantOffer offer;
    @Inject(method = "extractContents", at = @At("TAIL"))
    private void tradewatch$highlight(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (!MerchantScreenState.isMatchingOffer(offer)) return;
        AbstractWidget button = (AbstractWidget) (Object) this;
        graphics.fill(button.getX(), button.getY(), button.getX() + button.getWidth(), button.getY() + button.getHeight(), 0x6040FF40);
    }
}
