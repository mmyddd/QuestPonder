package io.github.mmyddd.questponder.client;

import net.createmod.catnip.gui.ScreenOpener;
import net.createmod.ponder.api.registration.StoryBoardEntry;
import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

import com.mojang.logging.LogUtils;
import dev.ftb.mods.ftblibrary.ui.TextField;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftblibrary.ui.input.MouseButton;

public final class QuestPonderField extends TextField {

    private static final int BAR_HEIGHT = 16;
    private static final int INSET = 19;
    private boolean seeking;
    private int seekTick;
    private final StoryBoardEntry entry;
    private final boolean loop;
    private final boolean showText;
    private final int previewWidth;
    private QuestPonderPlayer player;
    private boolean paused;
    private boolean pressed;
    private boolean dragged;
    private boolean failed;
    private long lastDraw;
    private long lastClick;
    private long elapsed;

    public static TextField replace(TextField original, String line) {
        if (!line.startsWith("{ponder:") || !line.endsWith("}")) return original;
        String[] args = line.substring(8, line.length() - 1).trim().split("\\s+");
        ResourceLocation id = ResourceLocation.tryParse(args[0]);
        if (id == null) return original;
        for (var registered : PonderIndex.getSceneAccess().getRegisteredEntries()) {
            StoryBoardEntry entry = registered.getValue();
            if (!entry.getSchematicLocation().equals(id)) continue;
            try {
                return new QuestPonderField(original, entry, args);
            } catch (IllegalArgumentException invalid) {
                return original;
            }
        }
        return original;
    }

    private QuestPonderField(TextField original, StoryBoardEntry entry, String[] args) {
        super(original.getParent());
        this.entry = entry;
        int percent = 100;
        double ratio = 16.0 / 9;
        boolean repeat = true;
        boolean captions = true;
        for (int i = 1; i < args.length; i++) {
            String[] option = args[i].split(":", 2);
            if (option.length != 2) throw new IllegalArgumentException();
            String value = option[1];
            switch (option[0]) {
                case "width" -> percent = Integer.parseInt(value.replaceFirst("%$", ""));
                case "ratio" -> {
                    String[] sides = value.split(":", 2);
                    if (sides.length != 2) throw new IllegalArgumentException();
                    ratio = Integer.parseInt(sides[0]) / (double) Integer.parseInt(sides[1]);
                }
                case "autoplay" -> paused = !flag(value);
                case "loop" -> repeat = flag(value);
                case "showText" -> captions = flag(value);
                default -> throw new IllegalArgumentException();
            }
        }
        if (percent < 10 || percent > 100 || !(ratio >= 0.5 && ratio <= 3)) throw new IllegalArgumentException();
        loop = repeat;
        showText = captions;
        previewWidth = Math.min(parent.width, Math.max(64, parent.width * percent / 100));
        setSize(parent.width, BAR_HEIGHT + Math.max(1, (int) Math.round(previewWidth / ratio)));
    }

    private static boolean flag(String value) {
        if (!value.equals("true") && !value.equals("false")) throw new IllegalArgumentException();
        return Boolean.parseBoolean(value);
    }

    @Override
    public void draw(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
        if (y + h <= parent.getY() || y >= parent.getY() + parent.height) return;
        int left = x + (w - previewWidth) / 2;
        if (!failed) {
            try {
                if (player == null) {
                    player = new QuestPonderPlayer(entry);
                    player.advance(loop);
                }
                long now = Util.getMillis();
                if (!paused && lastDraw != 0 && now - lastDraw < 500) elapsed += now - lastDraw;
                lastDraw = now;
                while (elapsed >= 50) {
                    player.advance(loop);
                    elapsed -= 50;
                }
                player.preview(graphics, left, y, previewWidth, h - BAR_HEIGHT, elapsed / 50f, showText);
                drawControls(graphics, left, y + h - BAR_HEIGHT);
                return;
            } catch (RuntimeException e) {
                failed = true;
                LogUtils.getLogger().warn("Cannot preview {}", entry.getSchematicLocation(), e);
            }
        }
        graphics.drawString(net.minecraft.client.Minecraft.getInstance().font,
                entry.getSchematicLocation().toString(), left, y, 0xffff8888);
    }

    private void drawControls(GuiGraphics g, int left, int top) {
        int right = left + previewWidth;
        int cy = top + BAR_HEIGHT / 2;
        int white = 0xffffffff;
        g.fill(left, top, right, top + BAR_HEIGHT, 0xff131a26);
        if (paused) {
            for (int i = 0; i < 6; i++) {
                int half = (6 - i) / 2;
                g.fill(left + 6 + i, cy - half, left + 7 + i, cy + half + 1, white);
            }
        } else {
            g.fill(left + 5, cy - 4, left + 7, cy + 4, white);
            g.fill(left + 9, cy - 4, left + 11, cy + 4, white);
        }
        for (int dx : new int[] {-4, 1}) {
            for (int dy : new int[] {-4, 1}) {
                int x = right - 8 + dx;
                int y = cy + dy;
                int edgeX = dx < 0 ? x : x + 2;
                int edgeY = dy < 0 ? y : y + 2;
                g.fill(x, edgeY, x + 3, edgeY + 1, white);
                g.fill(edgeX, y, edgeX + 1, y + 3, white);
            }
        }
        int start = left + INSET;
        int end = right - INSET;
        var scene = player.getActiveScene();
        int thumb = start + trackOffset(seeking ? seekTick : scene.getCurrentTime());
        int gray = 0x88cccccc;
        g.fill(start, cy - 1, end, cy + 2, gray);
        g.fill(end, cy, end + 1, cy + 1, gray);
        g.fill(start - 1, cy, start, cy + 1, white);
        g.fill(start, cy - 1, thumb, cy + 2, white);
        boolean overTrack = isMouseOver() && getMouseY() >= getY() + height - BAR_HEIGHT
                && mouseOffset() >= BAR_HEIGHT && mouseOffset() < previewWidth - BAR_HEIGHT;
        int highlighted = seeking ? seekTick : overTrack ? pointerTick() : -1;
        for (int i = 0; i < scene.getKeyframeCount(); i++) {
            int tick = scene.getKeyframeTime(i);
            if (tick <= 0 || tick >= scene.getTotalTime()) continue;
            int x = start + trackOffset(tick);
            boolean selected = tick == highlighted;
            int size = selected ? 5 : 3;
            g.fill(x, cy - size, x + 1, cy + size + 1, selected ? 0xffffd479 : 0xffd1d5dc);
            if (x < thumb && !selected) g.fill(x, cy - 1, x + 1, cy + 2, 0xff667080);
        }
        g.fill(thumb - 1, cy - 4, thumb + 2, cy + 5, white);
        g.fill(thumb, cy - 5, thumb + 1, cy + 6, white);
    }

    private int mouseOffset() {
        return getMouseX() - getX() - (width - previewWidth) / 2;
    }

    private int trackOffset(int tick) {
        int total = player.getActiveScene().getTotalTime();
        return total <= 0 ? 0 : Math.round((previewWidth - 2 * INSET) * (tick / (float) total));
    }

    private int pointerTick() {
        var scene = player.getActiveScene();
        int total = scene.getTotalTime();
        int length = previewWidth - 2 * INSET;
        int offset = mouseOffset() - INSET;
        if (total <= 0 || offset <= 0) return 0;
        if (offset >= length) return total;
        int target = Math.round(total * (offset / (float) length));
        int nearest = 3;
        for (int i = 0; i < scene.getKeyframeCount(); i++) {
            int tick = scene.getKeyframeTime(i);
            if (tick <= 0 || tick >= total) continue;
            int distance = Math.abs(trackOffset(tick) - offset);
            if (distance < nearest) {
                nearest = distance;
                target = tick;
            }
        }
        return target;
    }

    @Override
    public boolean mousePressed(MouseButton button) {
        if (!button.isLeft() || !isMouseOver() || player == null || failed) return false;
        int x = mouseOffset();
        if (x < 0 || x >= previewWidth) return false;
        if (getMouseY() >= getY() + height - BAR_HEIGHT) {
            lastClick = 0;
            if (x < BAR_HEIGHT) {
                paused = !paused;
            } else if (x >= previewWidth - BAR_HEIGHT) {
                ScreenOpener.transitionTo(player.fullscreen(entry));
            } else {
                paused = true;
                seeking = true;
                seekTick = pointerTick();
            }
            return true;
        }
        pressed = true;
        dragged = false;
        return true;
    }

    @Override
    public boolean mouseDragged(int button, double dx, double dy) {
        if (seeking && button == 0) {
            seekTick = pointerTick();
            return true;
        }
        if (!pressed || button != 0) return false;
        dragged = true;
        player.rotate(dx, dy);
        return true;
    }

    @Override
    public void mouseReleased(MouseButton button) {
        if (seeking && button.isLeft()) {
            seeking = false;
            paused = true;
            elapsed = 0;
            player.seek(pointerTick());
            return;
        }
        if (!pressed || !button.isLeft()) return;
        pressed = false;
        if (dragged || !isMouseOver()) return;
        long now = Util.getMillis();
        paused = !paused;
        if (now - lastClick < 300) {
            ScreenOpener.transitionTo(player.fullscreen(entry));
            lastClick = 0;
        } else {
            lastClick = now;
        }
    }
}
