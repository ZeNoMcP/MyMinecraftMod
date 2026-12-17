package com.miraculousbreath;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = MiraculousBreath.MODID)
public class ServerEvents {
    /** player -> {game time the hold expires, hand (0 main / 1 off)} */
    private static final Map<UUID, long[]> HOLD = new HashMap<>();
    private static final Map<UUID, Integer> SENT = new HashMap<>();

    public static void hold(ServerPlayer player, boolean offHand) {
        HOLD.put(player.getUUID(), new long[]{player.serverLevel().getGameTime() + 8, offHand ? 1 : 0});
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        ServerLevel level = player.serverLevel();
        long now = level.getGameTime();

        int hand = -1;
        long[] h = HOLD.get(player.getUUID());
        if (h != null && now < h[0]) {
            InteractionHand ih = h[1] == 1 ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
            if (Weapons.isBreathing(player.getItemInHand(ih))) hand = (int) h[1];
        }

        int last = SENT.getOrDefault(player.getUUID(), -1);
        if (hand != last) {
            SENT.put(player.getUUID(), hand);
            Network.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                    new Network.StateMsg(player.getId(), hand));
        }

        if (hand >= 0 && player.isEyeInFluid(FluidTags.WATER)) {
            player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 30, 0, false, false, false));
            if (player.tickCount % 4 == 0) {
                Vec3 p = player.getEyePosition().add(player.getLookAngle().scale(0.35)).add(0, -0.15, 0);
                level.sendParticles(ParticleTypes.BUBBLE, p.x, p.y, p.z, 3, 0.08, 0.08, 0.08, 0.02);
            }
        }

        if (player.tickCount % 8 == 0) {
            aura(level, player, InteractionHand.MAIN_HAND);
            aura(level, player, InteractionHand.OFF_HAND);
        }
    }

    private static void aura(ServerLevel level, ServerPlayer player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!Weapons.isBreathing(stack)) return;
        float[] c = Weapons.color(Weapons.prefixOf(stack));
        level.sendParticles(new DustParticleOptions(new Vector3f(c[0], c[1], c[2]), 1.0f),
                player.getX(), player.getY() + 1.0, player.getZ(), 4, 0.35, 0.5, 0.35, 0.0);
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        HOLD.remove(event.getEntity().getUUID());
        SENT.remove(event.getEntity().getUUID());
    }
}
