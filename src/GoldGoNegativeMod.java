import basemod.BaseMod;
import basemod.interfaces.PostInitializeSubscriber;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;

@SpireInitializer
public class GoldGoNegativeMod implements PostInitializeSubscriber {

    public static void initialize() {
        new GoldGoNegativeMod();
    }

    public GoldGoNegativeMod() {
        BaseMod.subscribe(this);
    }

    @Override
    public void receivePostInitialize() {
        System.out.println("GoldGoNegativeMod loaded!");
    }
}
