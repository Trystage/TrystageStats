package cn.trystage.stats.forge1710;

import cn.trystage.stats.core.KeyStore;
import net.minecraftforge.client.event.ClientChatReceivedEvent;

/** 聊天抓 key（1.7.10）。 */
final class ChatCapture {

    private static final KeyStore KEYS = new KeyStore("");

    @net.minecraftforge.fml.common.eventhandler.SubscribeEvent
    public void onChat(ClientChatReceivedEvent event) {
        if (event.type != 0) {
            return;
        }
        if (KEYS.acceptChatLine(event.message.getUnformattedText())) {
            TrystageStatsMod.settings.apiKey = KEYS.get();
            ForgePlatform.INSTANCE.log("captured api key from chat");
        }
    }
}
