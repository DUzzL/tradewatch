# TradeWatch

TradeWatch is a client-side Fabric mod for Minecraft **26.3** that finds librarian enchanted-book trades you actually want. It never rerolls, clicks trades, interacts with blocks, breaks lecterns, or automates villagers.

## Requirements

Minecraft 26.3, Java 25, Fabric Loader 0.19.5 or newer, and Fabric API 0.160.5+26.3 are required. Mod Menu 21.0.0-beta.1 (for Minecraft 26.3) is optional.

## Using TradeWatch

Open the configuration screen with the default **G** key (rebindable in Minecraft Controls), `/tradewatch`, or Mod Menu's **Configure** button. Search by enchantment name (`eff`, `mend`) or registry ID (`minecraft:efficiency`), select an enchantment, enable its individual levels, and set each level's independent maximum price with a 1–64 emerald slider.
Only enchanted-book offers in the villager merchant screen are checked; other results are ignored. TradeWatch uses the actual current emerald stack shown by the offer, including discounts, and ignores the required Book input. Matching rows are green, a vanilla ping is played once per opened merchant screen, and a non-blocking center-screen panel provides! **Stop watching <enchantment>** actions. Stopping removes all watched levels for that enchantment.

Wishlist entries use Minecraft registry identifiers and independent prices per level. For example, Efficiency IV can be watched for 15 emeralds while Efficiency V is watched for 32. Invalid or unavailable registry entries are safely removed after registry synchronization.

## Commands

```
/tradewatch
/tradewatch add minecraft:efficiency 5 price:32
/tradewatch remove minecraft:efficiency
/tradewatch remove minecraft:efficiency 5
/tradewatch list
/tradewatch clear
/tradewatch clear confirm
```

`add` validates the runtime registry identifier, supported level, and 1–64 price. The exact `price:32` syntax is required. `remove <enchantment>` removes every watched level for that enchantment; `remove <enchantment> <level>` only removes that level. `clear` requires the explicit `confirm` literal. Prices are configured per enchantment level, not globally.

![The interface](https://cdn.modrinth.com/data/cached_images/dfea059fa43fa30c3d31bd1567f05210518ca98e.png)

## Building and testing

With Java 25 installed, run `bash gradlew build`. The installable mod is written to `build/libs/tradewatch-1.0.1+26.3.jar`.

Run `bash gradlew runClientGameTest` to launch the automated client test. It checks the G key binding, configuration screens, discounted enchanted-book matching, price limits, ignored non-book trades, merchant highlighting, and removal of watched enchantments. Test worlds and configuration are isolated in the Gradle game-test run directory.

## 1.0.1+26.3

- Updated Minecraft, Fabric Loader, Fabric API, Gradle, and the optional Mod Menu compile dependency for 26.3; pinned Loom to 1.17.19.
- Migrated the G key binding from GLFW/KEYSYM to Minecraft's SDL-compatible KEYBOARD input constants.
- Added an automated client regression test.
- Removed generated build and IDE output from version control; these files are recreated by the build.
