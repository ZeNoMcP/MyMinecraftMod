package com.miraculousbreath;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

public final class Network {
    private static final String PROTOCOL = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MiraculousBreath.MODID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private Network() {}

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, ToggleMsg.class, ToggleMsg::encode, ToggleMsg::decode, ToggleMsg::handle);
        CHANNEL.registerMessage(id++, HoldMsg.class, HoldMsg::encode, HoldMsg::decode, HoldMsg::handle);
        CHANNEL.registerMessage(id++, StateMsg.class, StateMsg::encode, StateMsg::decode, StateMsg::handle);
    }

    /** Client -> server: toggle breathing mode on the held weapon. */
    public static class ToggleMsg {
        public static void encode(ToggleMsg msg, FriendlyByteBuf buf) {}

        public static ToggleMsg decode(FriendlyByteBuf buf) {
            return new ToggleMsg();
        }

        public static void handle(ToggleMsg msg, Supplier<NetworkEvent.Context> sup) {
            NetworkEvent.Context ctx = sup.get();
            ctx.enqueueWork(() -> {
                ServerPlayer player = ctx.getSender();
                if (player != null) Weapons.toggle(player);
            });
            ctx.setPacketHandled(true);
        }
    }

    /** Client -> server: right click is being held (sent every few ticks). */
    public static class HoldMsg {
        public final boolean offHand;

        public HoldMsg(boolean offHand) {
            this.offHand = offHand;
        }

        public static void encode(HoldMsg msg, FriendlyByteBuf buf) {
            buf.writeBoolean(msg.offHand);
        }

        public static HoldMsg decode(FriendlyByteBuf buf) {
            return new HoldMsg(buf.readBoolean());
        }

        public static void handle(HoldMsg msg, Supplier<NetworkEvent.Context> sup) {
            NetworkEvent.Context ctx = sup.get();
            ctx.enqueueWork(() -> {
                ServerPlayer player = ctx.getSender();
                if (player != null) ServerEvents.hold(player, msg.offHand);
            });
            ctx.setPacketHandled(true);
        }
    }

    /** Server -> clients: which hand (0 main, 1 off, -1 none) a player is breathing with. */
    public static class StateMsg {
        public final int entityId;
        public final int hand;

        public StateMsg(int entityId, int hand) {
            this.entityId = entityId;
            this.hand = hand;
        }

        public static void encode(StateMsg msg, FriendlyByteBuf buf) {
            buf.writeInt(msg.entityId);
            buf.writeInt(msg.hand);
        }

        public static StateMsg decode(FriendlyByteBuf buf) {
            return new StateMsg(buf.readInt(), buf.readInt());
        }

        public static void handle(StateMsg msg, Supplier<NetworkEvent.Context> sup) {
            NetworkEvent.Context ctx = sup.get();
            ctx.enqueueWork(() -> ClientState.setPose(msg.entityId, msg.hand));
            ctx.setPacketHandled(true);
        }
    }
}
