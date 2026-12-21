package io.github.mmyddd.questponder.client;

import net.minecraft.world.level.LevelAccessor;

import java.util.Map;
import java.util.WeakHashMap;

/** Render-thread only. A clock must not keep a closed quest's world alive. */
public final class PreviewClock {
    private static final Map<LevelAccessor, PreviewClock> CLOCKS = new WeakHashMap<>();
    private int ticks;
    private float partial;

    public static PreviewClock forLevel(LevelAccessor level) {
        return CLOCKS.get(level);
    }

    void advance(LevelAccessor level) {
        if (ticks == 0) CLOCKS.put(level, this);
        ticks++;
        partial = 0;
    }

    void interpolate(float fraction) {
        partial = fraction;
    }

    void seek(int time) {
        ticks = time;
        partial = 0;
    }

    public int ticks() {
        return ticks;
    }

    public float partial() {
        return partial;
    }
}
