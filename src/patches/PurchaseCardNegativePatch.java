package patches;

import com.evacipated.cardcrawl.modthespire.lib.*;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.AbstractCard.CardColor;
import com.megacrit.cardcrawl.cards.AbstractCard.CardRarity;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.shop.ShopScreen;
import com.megacrit.cardcrawl.vfx.FastCardObtainEffect;
import com.megacrit.cardcrawl.helpers.input.InputHelper;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.badlogic.gdx.math.MathUtils;

import basemod.ReflectionHacks;

@SpirePatch(
    clz = ShopScreen.class,
    method = "purchaseCard"
)
public class PurchaseCardNegativePatch {

    @SpirePrefixPatch
    public static SpireReturn<Void> prefix(ShopScreen __instance, AbstractCard hoveredCard) {

        // 直接扣钱，允许负数
        AbstractDungeon.player.gold -= hoveredCard.price;

        // 添加购买动画
        CardCrawlGame.metricData.addShopPurchaseData(hoveredCard.getMetricID());
        AbstractDungeon.topLevelEffects.add(new FastCardObtainEffect(hoveredCard, hoveredCard.current_x, hoveredCard.current_y));

        // 购买音效
        CardCrawlGame.sound.play("SHOP_PURCHASE", 0.1F);

        // Courier 遗物逻辑
        if (AbstractDungeon.player.hasRelic("The Courier")) {
            AbstractCard c = getReplacementCard(hoveredCard);

            // 遗物预览
            for (AbstractRelic r : AbstractDungeon.player.relics)
                r.onPreviewObtainCard(c);

            // 坐标保持
            c.current_x = hoveredCard.current_x;
            c.current_y = hoveredCard.current_y;
            c.target_x = c.current_x;
            c.target_y = c.current_y;

            setPrice(c);

            if (hoveredCard.color == CardColor.COLORLESS)
                setColorlessCard(__instance, hoveredCard, c);
            else
                setColoredCard(__instance, hoveredCard, c);
        } else {
            removeCard(__instance, hoveredCard);
        }

        // 重置状态
        hoveredCard = null;
        InputHelper.justClickedLeft = false;
        setNotHoveredTimer(__instance, 1.0F);
        setSpeechTimer(__instance, MathUtils.random(40.0F, 60.0F));

        playBuySfx(__instance);
        __instance.createSpeech(__instance.getBuyMsg());

        return SpireReturn.Return(null);
    }

    // ------------------- ReflectionHacks 封装 -------------------

    private static AbstractCard getReplacementCard(AbstractCard hoveredCard) {
        AbstractCard c;
        if (hoveredCard.color == CardColor.COLORLESS) {
            CardRarity tempRarity = CardRarity.UNCOMMON;
            if (AbstractDungeon.merchantRng.random() < AbstractDungeon.colorlessRareChance)
                tempRarity = CardRarity.RARE;
            c = AbstractDungeon.getColorlessCardFromPool(tempRarity).makeCopy();
        } else {
            c = AbstractDungeon.getCardFromPool(AbstractDungeon.rollRarity(), hoveredCard.type, false).makeCopy();
            while (c.color == CardColor.COLORLESS)
                c = AbstractDungeon.getCardFromPool(AbstractDungeon.rollRarity(), hoveredCard.type, false).makeCopy();
        }
        return c;
    }

    private static void setPrice(AbstractCard c) {
        ReflectionHacks.setPrivate(c, AbstractCard.class, "price", c.price);
    }

    private static void setNotHoveredTimer(ShopScreen screen, float value) {
        ReflectionHacks.setPrivate(screen, ShopScreen.class, "notHoveredTimer", value);
    }

    private static void setSpeechTimer(ShopScreen screen, float value) {
        ReflectionHacks.setPrivate(screen, ShopScreen.class, "speechTimer", value);
    }

    @SuppressWarnings("unchecked")
    private static void setColorlessCard(ShopScreen screen, AbstractCard oldCard, AbstractCard newCard) {
        java.util.List<AbstractCard> list = (java.util.List<AbstractCard>) ReflectionHacks.getPrivate(screen, ShopScreen.class, "colorlessCards");
        list.set(list.indexOf(oldCard), newCard);
        ReflectionHacks.setPrivate(screen, ShopScreen.class, "colorlessCards", list);
    }

    @SuppressWarnings("unchecked")
    private static void setColoredCard(ShopScreen screen, AbstractCard oldCard, AbstractCard newCard) {
        java.util.List<AbstractCard> list = (java.util.List<AbstractCard>) ReflectionHacks.getPrivate(screen, ShopScreen.class, "coloredCards");
        list.set(list.indexOf(oldCard), newCard);
        ReflectionHacks.setPrivate(screen, ShopScreen.class, "coloredCards", list);
    }


    private static void removeCard(ShopScreen screen, AbstractCard card) {
        screen.coloredCards.remove(card);
        screen.colorlessCards.remove(card);
    }

    private static void playBuySfx(ShopScreen screen) {
        // ReflectionHacks.invokePrivate(screen, ShopScreen.class, "playBuySfx");
        // ReflectionHacks.invokePrivate(screen, "playBuySfx");
        ReflectionHelper.invokePrivate(screen, "playBuySfx");
    }
}
