package com.cowhat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

/**
 * Simplified seven-branched Menorah outline, in brass/gold. A center stem (tallest, the center
 * lamp) on a small base, with three mirrored pairs of branches fanning out and tapering in
 * height toward the outside — the classic Menorah/Emblem-of-Israel silhouette, rendered as a
 * plain wireframe to match this mod's other line-art icons.
 */
public final class Menorah {
    private static final float[] SEGMENTS = build();
    private static final int R = 212, G = 175, B = 55; // brass/gold

    private Menorah() {}

    public static void render(PoseStack.Pose pose, VertexConsumer vc) {
        Lines.draw(pose, vc, SEGMENTS, R, G, B);
    }

    private static float[] build() {
        float[] stem = Lines.segments(0F, 0.1F, 0F, -0.5F);
        float[] base = Lines.segments(-0.12F, 0.1F, 0.12F, 0.1F);

        // {joinY, outX, tipY} per branch, innermost to outermost; each becomes four segments:
        // a horizontal "join the stem" leg and a vertical "rise to the tip" leg, mirrored left/right.
        float[][] branches = {
                {-0.05F, 0.12F, -0.42F},
                { 0.00F, 0.22F, -0.33F},
                { 0.05F, 0.32F, -0.24F},
        };
        float[] arms = new float[0];
        for (float[] b : branches) {
            float joinY = b[0], outX = b[1], tipY = b[2];
            arms = Lines.concat(arms, Lines.segments(
                    0F, joinY, outX, joinY,
                    outX, joinY, outX, tipY,
                    0F, joinY, -outX, joinY,
                    -outX, joinY, -outX, tipY));
        }
        return Lines.concat(stem, base, arms);
    }
}
