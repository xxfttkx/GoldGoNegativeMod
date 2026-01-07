package patches;

import com.evacipated.cardcrawl.modthespire.lib.*;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.rooms.ShopRoom;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.relics.AbstractRelic;

@SpirePatch(
    clz = AbstractPlayer.class,
    method = "loseGold"
)
public class LoseGoldPatch {

    @SpirePrefixPatch
    public static SpireReturn<Void> prefix(AbstractPlayer player, int goldAmount) {
        // goldAmount <= 0，保持原行为
        if (goldAmount <= 0) {
            return SpireReturn.Continue();
        }

        // 扣钱（允许负数）
        adjustGold(player, -goldAmount);

        // 商店房间触发遗物 onSpendGold
        if (AbstractDungeon.getCurrRoom() instanceof ShopRoom) {
            for (AbstractRelic r : player.relics) {
                r.onSpendGold();
            }
        }

        // 非商店房间播放声音
        if (!(AbstractDungeon.getCurrRoom() instanceof ShopRoom)
                && AbstractDungeon.getCurrRoom().phase != AbstractRoom.RoomPhase.COMBAT) {
            CardCrawlGame.sound.play("EVENT_PURCHASE");
        }

        // 触发遗物 onLoseGold
        for (AbstractRelic r : player.relics) {
            r.onLoseGold();
        }

        return SpireReturn.Return(null); // 阻止原方法执行
    }

    // ------------------ 私有辅助方法 ------------------
    private static void adjustGold(AbstractPlayer player, int amount) {
        player.gold += amount; // 支持负数
    }

}
