package dev.duzzl.tradewatch;

import com.mojang.blaze3d.platform.InputConstants;
import dev.duzzl.tradewatch.config.TradeWatchConfigManager;
import dev.duzzl.tradewatch.gui.TradeWatchScreen;
import dev.duzzl.tradewatch.gui.EnchantmentConfigScreen;
import dev.duzzl.tradewatch.trade.TradeMatcher;
import dev.duzzl.tradewatch.trade.MerchantScreenState;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.trading.*;
import java.util.Optional;

@SuppressWarnings("UnstableApiUsage")
public class TradeWatchClientTest implements FabricClientGameTest {
    @Override public void runTest(ClientGameTestContext context) {
        try (var world = context.worldBuilder().create()) {
            context.getInput().resizeWindow(854, 480);
            context.runOnClient(client -> {
                client.setScreenAndShow(null);
                KeyMapping.click(InputConstants.Type.KEYBOARD.getOrCreate(InputConstants.KEY_G));
            });
            context.waitForScreen(TradeWatchScreen.class);
            context.waitTicks(2);
            context.runOnClient(client -> {
                var enchantment = client.getConnection().registryAccess()
                        .lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.EFFICIENCY);
                client.setScreenAndShow(new EnchantmentConfigScreen(client.gui.screen(), enchantment.value()));
            });
            context.waitForScreen(EnchantmentConfigScreen.class);
            context.waitTicks(2);
            context.runOnClient(client -> {
                var enchantment = client.getConnection().registryAccess()
                        .lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.EFFICIENCY);
                TradeWatchConfigManager.watch("minecraft:efficiency", 5, 15);
                var book = new ItemStack(Items.ENCHANTED_BOOK);
                book.enchant(enchantment, 5);
                var offer = new MerchantOffer(new ItemCost(Items.EMERALD, 20),
                        Optional.of(new ItemCost(Items.BOOK)), book, 12, 1, 0.0f);
                var offers = new MerchantOffers();
                offers.add(new MerchantOffer(new ItemCost(Items.EMERALD), new ItemStack(Items.BREAD), 12, 1, 0.0f));
                offers.add(offer);
                if (!TradeMatcher.findMatches(offers).isEmpty()) throw new AssertionError("Over-budget trade matched");
                offer.setSpecialPriceDiff(-5);
                var matches = TradeMatcher.findMatches(offers);
                if (matches.size() != 1 || matches.getFirst().emeraldPrice() != 15 || matches.getFirst().offerIndex() != 1)
                    throw new AssertionError("Discounted book trade was not matched correctly");
                var menu = new MerchantMenu(1, client.player.getInventory());
                var merchantScreen = new MerchantScreen(menu, client.player.getInventory(), Component.literal("Librarian"));
                client.setScreenAndShow(merchantScreen);
                // Offers arrive after the screen is open, which is what builds the trade buttons in 26.4.
                menu.setOffers(offers);
                MerchantScreenState.tick(client);
                if (!MerchantScreenState.isMatch(1) || MerchantScreenState.isMatch(0))
                    throw new AssertionError("Incorrect merchant highlighting");
            });
            context.waitForScreen(MerchantScreen.class);
            context.waitTicks(2);
            context.takeScreenshot("tradewatch-26.4-merchant");
            context.runOnClient(client -> {
                TradeWatchConfigManager.removeEnchantment("minecraft:efficiency");
                if (!TradeMatcher.findMatches(((MerchantScreen) client.gui.screen()).getMenu().getOffers()).isEmpty())
                    throw new AssertionError("Removed wishlist entry still matches");
            });
        }
    }
}
