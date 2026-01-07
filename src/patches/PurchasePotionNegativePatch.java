package patches;

import com.evacipated.cardcrawl.modthespire.lib.*;
import com.megacrit.cardcrawl.shop.StorePotion;
import com.megacrit.cardcrawl.shop.ShopScreen;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.potions.AbstractPotion;
import com.megacrit.cardcrawl.relics.AbstractRelic;

import basemod.ReflectionHacks;

@SpirePatch(
    clz = StorePotion.class,
    method = "purchasePotion"
)
public class PurchasePotionNegativePatch {

    @SpirePrefixPatch
    public static SpireReturn<Void> prefix(StorePotion potionSlot) {

        // 获取私有字段：药水和价格
        AbstractPotion potion = getPotion(potionSlot);
        int price = getPrice(potionSlot);
        ShopScreen shopScreen = getShopScreen(potionSlot);

        // 如果有 Sozu 遗物，正常处理
        if (AbstractDungeon.player.hasRelic("Sozu")) {
            AbstractDungeon.player.getRelic("Sozu").flash();
            return SpireReturn.Return(null);
        }

        // 扣钱（允许负数）
        AbstractDungeon.player.gold -= price;

        // 玩家获得药水
        if (AbstractDungeon.player.obtainPotion(potion)) {

            // 播放购买声音、记录数据
            CardCrawlGame.sound.play("SHOP_PURCHASE", 0.1F);
            CardCrawlGame.metricData.addShopPurchaseData(potion.ID);

            // 播放商店购买音效、台词
            shopScreen.playBuySfx();
            shopScreen.createSpeech(ShopScreen.getBuyMsg());

            // Courier 遗物处理
            if (AbstractDungeon.player.hasRelic("The Courier")) {
                setPotion(potionSlot, AbstractDungeon.returnRandomPotion());
                setPrice(potionSlot, getPotion(potionSlot).getPrice());
                shopScreen.getNewPrice(potionSlot);
            } else {
                setPurchased(potionSlot, true);
            }

            return SpireReturn.Return(null);
        } else {
            // 背包满或无法获得药水
            shopScreen.createSpeech(StorePotion.TEXT[0]);
            AbstractDungeon.topPanel.flashRed();
            return SpireReturn.Return(null);
        }
    }

    // ------------------ ReflectionHacks 私有字段访问 ------------------

    private static AbstractPotion getPotion(StorePotion slot) {
        return (AbstractPotion) ReflectionHacks.getPrivate(slot, StorePotion.class, "potion");
    }

    private static void setPotion(StorePotion slot, AbstractPotion potion) {
        ReflectionHacks.setPrivate(slot, StorePotion.class, "potion", potion);
    }

    private static int getPrice(StorePotion slot) {
        return (int) ReflectionHacks.getPrivate(slot, StorePotion.class, "price");
    }

    private static void setPrice(StorePotion slot, int price) {
        ReflectionHacks.setPrivate(slot, StorePotion.class, "price", price);
    }

    private static ShopScreen getShopScreen(StorePotion slot) {
        return (ShopScreen) ReflectionHacks.getPrivate(slot, StorePotion.class, "shopScreen");
    }

    private static void setPurchased(StorePotion slot, boolean purchased) {
        ReflectionHacks.setPrivate(slot, StorePotion.class, "isPurchased", purchased);
    }
}
