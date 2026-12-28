package vai.hbtweaks.context.client.network;

import fr.herobrine.network.movement.ServerboundClientSideDoubleJumpPacket;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import vai.hbtweaks.context.client.config.HBConfig;
import vai.hbtweaks.context.client.doublejump.DoubleJump;

public final class DoubleJumpPayloads {

    private DoubleJumpPayloads() {}

    public static void init() {
        Packets.registerC2S(ServerboundClientSideDoubleJumpPacket.PACKET_INFO);

        ClientPlayConnectionEvents.INIT.register((_, _) -> DoubleJump.reset());
        ClientPlayConnectionEvents.DISCONNECT.register((_, _) -> DoubleJump.reset());

        // A server that listens to this channel supports the client-side double jump.
        ClientPlayConnectionEvents.JOIN.register((_, _, _) -> {
            if (!ClientPlayNetworking.canSend(Packets.type(ServerboundClientSideDoubleJumpPacket.PACKET_INFO))) return;
            DoubleJump.allow();
            sendClientSideDoubleJump();
            DoubleJump.announce();
        });

        // The integrated server has no double jump of its own: listening is enough to allow it in singleplayer.
        ServerPlayNetworking.registerGlobalReceiver(Packets.type(ServerboundClientSideDoubleJumpPacket.PACKET_INFO), (_, _) -> {});

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player != null) DoubleJump.tick(client.player);
        });
    }

    public static void onOptionChanged() {
        if (!DoubleJump.isAllowed()) return;
        sendClientSideDoubleJump();
        DoubleJump.announce();
    }

    private static void sendClientSideDoubleJump() {
        ClientPlayNetworking.send(new ServerboundClientSideDoubleJumpPacket(HBConfig.get().clientDoubleJump));
    }
}
