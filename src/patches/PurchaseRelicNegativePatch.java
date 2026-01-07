package patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;

import com.megacrit.cardcrawl.shop.StoreRelic;
import com.megacrit.cardcrawl.shop.ShopScreen;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.rooms.ShopRoom;

import basemod.ReflectionHacks;


@SpirePatch(
    clz = StoreRelic.class,
    method = "purchaseRelic"
)
public class PurchaseRelicNegativePatch {

    @SpirePrefixPatch
    public static SpireReturn<Void> prefix(StoreRelic relicSlot) {

        AbstractRelic relic = getRelic(relicSlot);
        ShopScreen shopScreen = getShopScreen(relicSlot);

        // 不再判断金币，直接扣钱（允许负数）
        AbstractDungeon.player.gold -= getPrice(relicSlot);

        // 商店房间遗物触发 onSpendGold
        if (AbstractDungeon.getCurrRoom() instanceof ShopRoom) {
            for (AbstractRelic r : AbstractDungeon.player.relics) {
                r.onSpendGold();
            }
        }

        // 播放购买声音、记录数据
        CardCrawlGame.sound.play("SHOP_PURCHASE", 0.1F);
        CardCrawlGame.metricData.addShopPurchaseData(relic.relicId);

        // 添加遗物到房间和玩家
        AbstractDungeon.getCurrRoom().relics.add(relic);
        relic.instantObtain(AbstractDungeon.player, AbstractDungeon.player.relics.size(), true);
        relic.flash();

        // 特殊遗物处理
        if (relic.relicId.equals("Membership Card"))
            shopScreen.applyDiscount(0.5F, true);

        if (relic.relicId.equals("Smiling Mask"))
            ShopScreen.actualPurgeCost = 50;

        // 触发遗物 onPreviewObtainCard
        for (AbstractCard c : shopScreen.coloredCards)
            relic.onPreviewObtainCard(c);
        for (AbstractCard c : shopScreen.colorlessCards)
            relic.onPreviewObtainCard(c);

        // 播放购买音效、台词
        shopScreen.playBuySfx();
        shopScreen.createSpeech(ShopScreen.getBuyMsg());

        // Courier 遗物处理
        if (relic.relicId.equals("The Courier") || AbstractDungeon.player.hasRelic("The Courier")) {
            AbstractRelic tempRelic = AbstractDungeon.returnRandomRelicEnd(shopScreen.rollRelicTier());
            while (tempRelic instanceof com.megacrit.cardcrawl.relics.OldCoin ||
                   tempRelic instanceof com.megacrit.cardcrawl.relics.SmilingMask ||
                   tempRelic instanceof com.megacrit.cardcrawl.relics.MawBank ||
                   tempRelic instanceof com.megacrit.cardcrawl.relics.Courier)
            {
                tempRelic = AbstractDungeon.returnRandomRelicEnd(shopScreen.rollRelicTier());
            }
            setRelic(relicSlot, tempRelic);
            setPrice(relicSlot, tempRelic.getPrice());
            shopScreen.getNewPrice(relicSlot);
        } else {
            setIsPurchased(relicSlot, true);
        }

        return SpireReturn.Return(null);
    }

    // ------------------ 私有辅助方法 ------------------
    private static ShopScreen getShopScreen(StoreRelic relicSlot) {
        return (ShopScreen) ReflectionHacks.getPrivate(relicSlot, StoreRelic.class, "shopScreen");
    }

    private static AbstractRelic getRelic(StoreRelic relicSlot) {
        return (AbstractRelic) ReflectionHacks.getPrivate(relicSlot, StoreRelic.class, "relic");
    }

    private static void setRelic(StoreRelic relicSlot, AbstractRelic relic) {
        ReflectionHacks.setPrivate(relicSlot, StoreRelic.class, "relic", relic);
    }

    private static int getPrice(StoreRelic relicSlot) {
        return (int) ReflectionHacks.getPrivate(relicSlot, StoreRelic.class, "price");
    }

    private static void setPrice(StoreRelic relicSlot, int price) {
        ReflectionHacks.setPrivate(relicSlot, StoreRelic.class, "price", price);
    }

    private static void setIsPurchased(StoreRelic relicSlot, boolean purchased) {
        ReflectionHacks.setPrivate(relicSlot, StoreRelic.class, "isPurchased", purchased);
    }
}
