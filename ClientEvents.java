package com.miraculousbreath;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MiraculousBreath.MODID, value = Dist.CLIENT)
public class ClientEvents {
    // ---- Tweak these if the first-person arm looks off ----
    private static final float MOVE_X = -0.55f; // toward the middle of the screen (mirrored for left arm)
    private static final float MOVE_Y = 0.14f;  // up
    private static final float MOVE_Z = 0.38f;  // toward the camera
    private static final float TILT_Z = 10f;    // degrees
    private static final float TILT_X = -25f;   // degrees

    private static int holdTimer = 0;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;

        while (ClientModEvents.TOGGLE.consumeClick()) {
            if (player != null) Network.CHANNEL.sendToServer(new Network.ToggleMsg());
        }

        int hand = -1;
        if (player != null && mc.screen == null && !player.isSpectator() && mc.options.keyUse.isDown()) {
            if (Weapons.isBreathing(player.getMainHandItem())) hand = 0;
            else if (Weapons.isBreathing(player.getOffhandItem())) hand = 1;
        }

        ClientState.tick(hand);

        if (hand >= 0) {
            if (holdTimer <= 0) {
                Network.CHANNEL.sendToServer(new Network.HoldMsg(hand == 1));
                holdTimer = 4;
            }
            holdTimer--;
        } else {
            holdTimer = 0;
        }
    }

    /** First person: move the hand holding the weapon up to the mouth. */
    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;
        int idx = event.getHand() == InteractionHand.MAIN_HAND ? 0 : 1;
        float t = ClientState.progress(idx, event.getPartialTick());
        if (t <= 0.001f) return;

        HumanoidArm arm = idx == 0 ? player.getMainArm() : player.getMainArm().getOpposite();
        float side = arm == HumanoidArm.RIGHT ? 1f : -1f;
        float e = t * t * (3f - 2f * t);

        PoseStack ps = event.getPoseStack();
        ps.translate(side * MOVE_X * e, MOVE_Y * e, MOVE_Z * e);
        ps.mulPose(Axis.ZP.rotationDegrees(side * TILT_Z * e));
        ps.mulPose(Axis.XP.rotationDegrees(TILT_X * e));
    }

    /** Third person (and other players): raise the arm to the face. */
    @SubscribeEvent
    public static void onRenderLiving(RenderLivingEvent.Pre<?, ?> event) {
        LivingEntity entity = event.getEntity();
        if (!(entity instanceof Player player)) return;
        int hand = ClientState.getPose(player.getId());
        if (hand < 0) return;
        Object model = event.getRenderer().getModel();
        if (!(model instanceof HumanoidModel<?> humanoid)) return;
        HumanoidArm arm = hand == 0 ? player.getMainArm() : player.getMainArm().getOpposite();
        if (arm == HumanoidArm.RIGHT) humanoid.rightArmPose = HumanoidModel.ArmPose.SPYGLASS;
        else humanoid.leftArmPose = HumanoidModel.ArmPose.SPYGLASS;
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        if (Weapons.isBreathing(event.getItemStack())) {
            event.getToolTip().add(Component.translatable("tooltip.miraculous_breath.mode")
                    .withStyle(ChatFormatting.AQUA));
        }
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientState.clear();
    }
}
