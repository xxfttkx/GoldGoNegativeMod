package patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;

import com.megacrit.cardcrawl.shop.ShopScreen;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

import basemod.ReflectionHacks;

@SpirePatch(
    clz = ShopScreen.class,
    method = "purchasePurge"
)
public class PurchasePurgeNegativePatch {

    @SpirePrefixPatch
    public static SpireReturn<Void> prefix(ShopScreen __instance) {

        // 等同于 if 里逻辑：直接设置 purgeHovered = false
        ReflectionHacks.setPrivate(__instance, ShopScreen.class, "purgeHovered", false);
        AbstractDungeon.previousScreen = AbstractDungeon.CurrentScreen.SHOP;
        AbstractDungeon.gridSelectScreen.open(
            CardGroup.getGroupWithoutBottledCards(AbstractDungeon.player.masterDeck.getPurgeableCards()), 1, __instance.NAMES[13], false, false, true, true);
        return SpireReturn.Return(null);
    }
}
