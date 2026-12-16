package com.ru0ling.createaddition.batteries;

import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.blaze3d.vertex.VertexConsumer;

// Coordinates in local block space. The frame projects 1/16 block past the wall.
// All four directions share a 64x32 opaque atlas. No per-frame model, matrix or list allocation.
final class MeterMesh {
    static void draw(VertexConsumer v, Pose p, int light, int overlay, boolean flow, int width, int height, float fill) {
        float mid = width * .5f, y = height - .5f;
        face(v, p, light, overlay, flow, mid, y, width, 0, 1, fill);
        face(v, p, light, overlay, flow, mid, y, 0, 0, -1, fill);
        face(v, p, light, overlay, flow, width, y, mid, 1, 0, fill);
        face(v, p, light, overlay, flow, 0, y, mid, -1, 0, fill);
    }

    private static void face(VertexConsumer v, Pose p, int l, int o, boolean flow, float x, float y, float z, int nx,
                             int nz, float f) {
        float a = flow ? .25f : .375f, b = flow ? .25f : .1875f, d = .0625f;
        // panel, then narrow rim surfaces, wound outwards
        rect(v, p, l, o, x, y, z, nx, nz, -a, -b, a, b, d, 0, flow ? 0 : 16, flow ? 16 : 24, flow ? 16 : 28);
        for (int s = -1; s <= 1; s += 2) {
            float edge = a * s;
            float qx = x + nz * edge, qz = z - nx * edge;
            rect(v, p, l, o, qx, y, qz, s * nz, -s * nx, s > 0 ? -d : 0, -b, s > 0 ? 0 : d, b, 0, 57, 1, 59, 3);
            float h = y + b * s;
            vert(v, p, l, o, x - nz * a * s, h, z + nx * a * s, 57, 1, 0, s, 0);
            vert(v, p, l, o, x - nz * a * s + nx * d, h, z + nx * a * s + nz * d, 57, 3, 0, s, 0);
            vert(v, p, l, o, x + nz * a * s + nx * d, h, z - nx * a * s + nz * d, 59, 3, 0, s, 0);
            vert(v, p, l, o, x + nz * a * s, h, z - nx * a * s, 59, 1, 0, s, 0);
        }
        if (f <= 0) return;
        float front = d + .0015f;
        if (flow) {
            float y1 = -.15625f + .3125f * f;
            rect(v, p, l, o, x, y, z, nx, nz, -.15625f, -.15625f, .15625f, y1, front, 32, 10 - 10 * f, 42, 10);
            rect(v, p, l, o, x, y, z, nx, nz, -.15625f, Math.max(-.15625f, y1 - .026f), .15625f, y1,
                    front + .001f, 32, 12, 42, 13);
        } else {
            rect(v, p, l, o, x, y, z, nx, nz, -.3125f, -.09375f, -.3125f + .625f * f, .09375f,
                    front, 32, 16, 32 + 20 * f, 22);
        }
    }

    private static void rect(VertexConsumer v, Pose p, int l, int o, float x, float y, float z, int nx, int nz,
                             float x0, float y0, float x1, float y1, float d, float u0, float v0, float u1, float v1) {
        x += nx * d;
        z += nz * d;
        vert(v, p, l, o, x + nz * x0, y + y0, z - nx * x0, u0, v1, nx, 0, nz);
        vert(v, p, l, o, x + nz * x1, y + y0, z - nx * x1, u1, v1, nx, 0, nz);
        vert(v, p, l, o, x + nz * x1, y + y1, z - nx * x1, u1, v0, nx, 0, nz);
        vert(v, p, l, o, x + nz * x0, y + y1, z - nx * x0, u0, v0, nx, 0, nz);
    }

    private static void vert(VertexConsumer v, Pose p, int l, int o, float x, float y, float z, float u, float t,
                             int nx, int ny, int nz) {
        v.addVertex(p, x, y, z).setColor(-1).setUv(u / 64, t / 32).setOverlay(o).setLight(l).setNormal(p, nx, ny, nz);
    }
}

