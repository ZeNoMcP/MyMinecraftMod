package com.miraculousbreath;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Plain data holder (no client-only imports so it is safe to load on a server). */
public final class ClientState {
    private static final Map<Integer, Integer> POSES = new ConcurrentHashMap<>();
    private static final float[] PREV = new float[2];
    private static final float[] CUR = new float[2];

    private ClientState() {}

    public static void setPose(int entityId, int hand) {
        if (hand < 0) POSES.remove(entityId);
        else POSES.put(entityId, hand);
    }

    public static int getPose(int entityId) {
        return POSES.getOrDefault(entityId, -1);
    }

    public static void clear() {
        POSES.clear();
        for (int i = 0; i < 2; i++) {
            PREV[i] = 0;
            CUR[i] = 0;
        }
    }

    /** Called every client tick. activeHand: 0 main, 1 off, -1 none. */
    public static void tick(int activeHand) {
        for (int i = 0; i < 2; i++) {
            PREV[i] = CUR[i];
            float target = (i == activeHand) ? 1f : 0f;
            float d = target - CUR[i];
            CUR[i] += Math.max(-0.2f, Math.min(0.2f, d));
        }
    }

    public static float progress(int hand, float partialTick) {
        return PREV[hand] + (CUR[hand] - PREV[hand]) * partialTick;
    }
}
