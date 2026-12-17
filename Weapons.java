package com.miraculousbreath;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Map;

public final class Weapons {
    public static final String TAG = "MiraculousBreathing";

    private static final float[] DEFAULT_COLOR = {0.3f, 0.8f, 1.0f};
    private static final Map<String, float[]> COLORS = Map.of(
            "yoyo", new float[]{1.0f, 0.1f, 0.1f},
            "cat_staff", new float[]{0.2f, 1.0f, 0.3f},
            "butterfly_cane", new float[]{0.6f, 0.2f, 0.8f},
            "flute", new float[]{1.0f, 0.5f, 0.1f},
            "turtle_shield", new float[]{0.1f, 0.7f, 0.5f},
            "bee_spinning_top", new float[]{1.0f, 0.85f, 0.1f},
            "peacock_fan", new float[]{0.1f, 0.3f, 1.0f},
            "snake_lyre", new float[]{0.9f, 0.8f, 0.3f},
            "rabbit_umbrella", new float[]{1.0f, 0.6f, 0.8f}
    );

    private Weapons() {}

    /** Returns the matching prefix from the config, or null if this item is not a supported weapon. */
    public static String prefixOf(ItemStack stack) {
        if (stack.isEmpty() || !Config.SPEC.isLoaded()) return null;
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (key == null || !key.getNamespace().equals(Config.NAMESPACE.get())) return null;
        String path = key.getPath();
        for (String prefix : Config.PREFIXES.get()) {
            if (path.startsWith(prefix)) return prefix;
        }
        return null;
    }

    public static boolean isWeapon(ItemStack stack) {
        return prefixOf(stack) != null;
    }

    public static boolean isBreathing(ItemStack stack) {
        return !stack.isEmpty() && stack.hasTag() && stack.getTag().getBoolean(TAG) && isWeapon(stack);
    }

    public static float[] color(String prefix) {
        if (prefix == null) return DEFAULT_COLOR;
        return COLORS.getOrDefault(prefix, DEFAULT_COLOR);
    }

    public static void toggle(ServerPlayer player) {
        ItemStack target = ItemStack.EMPTY;
        if (isWeapon(player.getMainHandItem())) {
            target = player.getMainHandItem();
        } else if (isWeapon(player.getOffhandItem())) {
            target = player.getOffhandItem();
        }
        if (target.isEmpty()) {
            player.displayClientMessage(Component.translatable("msg.miraculous_breath.no_weapon"), true);
            return;
        }
        boolean turnOn = !isBreathing(target);
        if (turnOn) {
            target.getOrCreateTag().putBoolean(TAG, true);
        } else {
            CompoundTag tag = target.getTag();
            if (tag != null) {
                tag.remove(TAG);
                if (tag.isEmpty()) target.setTag(null);
            }
        }
        player.displayClientMessage(
                Component.translatable(turnOn ? "msg.miraculous_breath.on" : "msg.miraculous_breath.off"), true);
    }
}
