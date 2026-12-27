package dev.hypen;

import java.util.UUID;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.RotationAxis;

/**
 * Oyuncu ve yakındaki diğer Hypen kullanıcıları için tam 3D, animasyonlu kozmetik katmanı.
 */
public class CosmeticFeatureRenderer extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    private static final int FULLBRIGHT = LightmapTextureManager.MAX_LIGHT_COORDINATE;

    public CosmeticFeatureRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
        super(context);
    }

    @Override
    public void render(MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
                       PlayerEntityRenderState state, float limbAngle, float limbDistance) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || state.invisible) return;
        Entity entity = client.world.getEntityById(state.id);
        if (!(entity instanceof PlayerEntity player)) return;

        // Birinci şahısta oyun içinde görüşü kapatmasın; menü önizlemesinde ise hep göster
        boolean isSelf = player == client.player;
        if (isSelf && client.options.getPerspective().isFirstPerson() && client.currentScreen == null) return;

        UUID uuid = player.getUuid();
        boolean wings = Presence.wears(uuid, "wings");
        boolean dragonWings = Presence.wears(uuid, "dragonwings");
        boolean butterfly = Presence.wears(uuid, "butterfly");
        boolean katana = Presence.wears(uuid, "katana");
        boolean scarf = Presence.wears(uuid, "scarf");

        boolean halo = Presence.wears(uuid, "halo");
        boolean crown = Presence.wears(uuid, "crown");
        boolean horns = Presence.wears(uuid, "horns");
        boolean catEars = Presence.wears(uuid, "catears");
        boolean glasses = Presence.wears(uuid, "glasses");

        boolean orbs = Presence.wears(uuid, "orbs");
        boolean aura = Presence.wears(uuid, "aura");

        if (!wings && !dragonWings && !butterfly && !katana && !scarf
                && !halo && !crown && !horns && !catEars && !glasses
                && !orbs && !aura) return;

        CosmeticTextures.ensureRegistered();

        int accent = Presence.color(uuid);
        float time = (System.currentTimeMillis() % 100000L) / 1000f;
        float speedFactor = Math.min(1f, limbDistance * 1.4f);

        RenderLayer solid = RenderLayers.entityCutoutNoCull(CosmeticTextures.WHITE, false);
        RenderLayer glow = RenderLayers.entityTranslucentEmissive(CosmeticTextures.WHITE, false);
        RenderLayer trans = RenderLayers.entityTranslucent(CosmeticTextures.WHITE, false);

        PlayerEntityModel model = getContextModel();

        // Gövdeye bağlı 3D kozmetikler
        if (wings || dragonWings || butterfly || katana || scarf) {
            matrices.push();
            model.body.applyTransform(matrices);
            if (wings) renderAngelWings(matrices, queue, solid, glow, light, time, speedFactor, accent);
            if (dragonWings) renderDragonWings(matrices, queue, solid, glow, light, time, speedFactor, accent);
            if (butterfly) renderButterflyWings(matrices, queue, glow, trans, time, speedFactor, accent);
            if (katana) renderKatana(matrices, queue, solid, glow, light, accent);
            if (scarf) renderScarf(matrices, queue, solid, light, time, speedFactor, accent);
            matrices.pop();
        }

        // Başa bağlı 3D kozmetikler
        if (halo || crown || horns || catEars || glasses) {
            matrices.push();
            model.head.applyTransform(matrices);
            if (halo) renderHalo(matrices, queue, glow, time, accent);
            if (crown) renderCrown(matrices, queue, solid, glow, light, accent);
            if (horns) renderHorns(matrices, queue, solid, glow, light, accent);
            if (catEars) renderCatEars(matrices, queue, solid, light, accent);
            if (glasses) renderGlasses(matrices, queue, solid, glow, light, accent);
            matrices.pop();
        }

        // Oyuncunun etrafında dönen 3D yörünge / aura kozmetikleri
        if (orbs) renderOrbs(matrices, queue, glow, time, accent);
        if (aura) renderAura(matrices, queue, glow, time, accent);
    }

    // ==================== BAŞ KOZMETİKLERİ ====================

    private static void renderHalo(MatrixStack matrices, OrderedRenderCommandQueue queue,
                                   RenderLayer glow, float time, int accent) {
        matrices.push();
        float bob = (float) Math.sin(time * 3.0f) * 0.028f;
        matrices.translate(0f, -0.68f + bob, 0f);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float) Math.sin(time * 1.4f) * 6f));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(time * 38f));

        int outerCol = brighten(accent, 0.35f);
        queue.submitCustom(matrices, glow, (entry, vc) -> {
            int segs = 20;
            float r = 0.25f;
            float thick = 0.022f;
            for (int i = 0; i < segs; i++) {
                float a0 = (float) (Math.PI * 2 * i / segs);
                float a1 = (float) (Math.PI * 2 * (i + 1) / segs);
                float mx = (float) Math.cos((a0 + a1) * 0.5f) * r;
                float mz = (float) Math.sin((a0 + a1) * 0.5f) * r;
                float dx = (float) (Math.cos(a1) - Math.cos(a0)) * r;
                float dz = (float) (Math.sin(a1) - Math.sin(a0)) * r;
                float len = (float) Math.hypot(dx, dz);
                float nx = -dz / len * thick;
                float nz = dx / len * thick;
                float x0 = (float) Math.cos(a0) * r, z0 = (float) Math.sin(a0) * r;
                float x1 = (float) Math.cos(a1) * r, z1 = (float) Math.sin(a1) * r;
                doubleQuad(vc, entry, x0 - nx, -thick, z0 - nz, x0 + nx, -thick, z0 + nz,
                        x1 + nx, -thick, z1 + nz, x1 - nx, -thick, z1 - nz, 0, -1, 0, outerCol, 225, FULLBRIGHT);
                doubleQuad(vc, entry, x0 - nx, thick, z0 - nz, x0 + nx, thick, z0 + nz,
                        x1 + nx, thick, z1 + nz, x1 - nx, thick, z1 - nz, 0, 1, 0, 0xFFF7FAFF, 210, FULLBRIGHT);
                doubleQuad(vc, entry, x0 + nx, -thick, z0 + nz, x0 + nx, thick, z0 + nz,
                        x1 + nx, thick, z1 + nz, x1 + nx, -thick, z1 + nz, nx, 0, nz, accent, 215, FULLBRIGHT);
                doubleQuad(vc, entry, x0 - nx, -thick, z0 - nz, x0 - nx, thick, z0 - nz,
                        x1 - nx, thick, z1 - nz, x1 - nx, -thick, z1 - nz, -nx, 0, -nz, accent, 215, FULLBRIGHT);
                if (i % 2 == 0) {
                    box(vc, entry, mx - 0.015f, -0.045f, mz - 0.015f, 0.03f, 0.025f, 0.03f, accent, 145, FULLBRIGHT);
                }
            }
        });
        matrices.pop();
    }

    private static void renderCrown(MatrixStack matrices, OrderedRenderCommandQueue queue,
                                    RenderLayer solid, RenderLayer glow, int light, int accent) {
        matrices.push();
        matrices.translate(0f, -0.505f, 0f);
        queue.submitCustom(matrices, solid, (entry, vc) -> {
            int gold = 0xFFF5C542;
            int goldDark = 0xFFC9921A;
            float r = 0.255f, t = 0.03f;
            box(vc, entry, -r, -0.095f, -r, r * 2, 0.095f, t, gold, 255, light);
            box(vc, entry, -r, -0.095f, r - t, r * 2, 0.095f, t, gold, 255, light);
            box(vc, entry, -r, -0.095f, -r, t, 0.095f, r * 2, goldDark, 255, light);
            box(vc, entry, r - t, -0.095f, -r, t, 0.095f, r * 2, goldDark, 255, light);

            float[][] spikes = {
                    {0f, -r + t * 0.5f, 0.14f},
                    {-0.16f, -r + t * 0.5f, 0.09f},
                    {0.16f, -r + t * 0.5f, 0.09f},
                    {0f, r - t * 0.5f, 0.12f},
                    {-r + t * 0.5f, -0.11f, 0.10f},
                    {-r + t * 0.5f, 0.11f, 0.10f},
                    {r - t * 0.5f, -0.11f, 0.10f},
                    {r - t * 0.5f, 0.11f, 0.10f},
            };
            for (float[] s : spikes) {
                box(vc, entry, s[0] - 0.032f, -0.095f - s[2], s[1] - 0.025f, 0.064f, s[2], 0.05f, gold, 255, light);
                box(vc, entry, s[0] - 0.018f, -0.125f - s[2], s[1] - 0.018f, 0.036f, 0.035f, 0.036f, 0xFFFFE57F, 255, light);
            }
        });
        queue.submitCustom(matrices, glow, (entry, vc) -> {
            float r = 0.268f;
            box(vc, entry, -0.03f, -0.07f, -r - 0.008f, 0.06f, 0.05f, 0.022f, accent, 255, FULLBRIGHT);
            box(vc, entry, -0.17f, -0.065f, -r - 0.006f, 0.035f, 0.035f, 0.018f, 0xFFEF4444, 245, FULLBRIGHT);
            box(vc, entry, 0.135f, -0.065f, -r - 0.006f, 0.035f, 0.035f, 0.018f, 0xFF22C55E, 245, FULLBRIGHT);
            box(vc, entry, -0.025f, -0.07f, r - 0.014f, 0.05f, 0.045f, 0.02f, accent, 240, FULLBRIGHT);
            box(vc, entry, -r - 0.008f, -0.065f, -0.025f, 0.02f, 0.04f, 0.05f, 0xFF38BDF8, 240, FULLBRIGHT);
            box(vc, entry, r - 0.012f, -0.065f, -0.025f, 0.02f, 0.04f, 0.05f, 0xFF38BDF8, 240, FULLBRIGHT);
        });
        matrices.pop();
    }

    private static void renderHorns(MatrixStack matrices, OrderedRenderCommandQueue queue,
                                    RenderLayer solid, RenderLayer glow, int light, int accent) {
        for (int side = -1; side <= 1; side += 2) {
            matrices.push();
            matrices.translate(side * 0.17f, -0.46f, -0.16f);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * 24f));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-28f));
            queue.submitCustom(matrices, solid, (entry, vc) -> {
                box(vc, entry, -0.042f, -0.09f, -0.042f, 0.084f, 0.10f, 0.084f, 0xFF1F1622, 255, light);
                box(vc, entry, -0.034f, -0.17f, -0.022f, 0.068f, 0.09f, 0.068f, 0xFF3B1A2A, 255, light);
                box(vc, entry, -0.024f, -0.25f, 0.008f, 0.048f, 0.09f, 0.048f, 0xFF7A1C32, 255, light);
            });
            queue.submitCustom(matrices, glow, (entry, vc) -> {
                int tip = brighten(accent, 0.1f);
                box(vc, entry, -0.016f, -0.32f, 0.035f, 0.032f, 0.08f, 0.032f, tip, 245, FULLBRIGHT);
            });
            matrices.pop();
        }
    }

    private static void renderCatEars(MatrixStack matrices, OrderedRenderCommandQueue queue,
                                      RenderLayer solid, int light, int accent) {
        int outer = 0xFF1A1A26;
        int inner = mixColor(0xFFFF8EC7, accent, 0.35f);
        for (int side = -1; side <= 1; side += 2) {
            matrices.push();
            matrices.translate(side * 0.165f, -0.495f, -0.02f);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * 12f));
            queue.submitCustom(matrices, solid, (entry, vc) -> {
                box(vc, entry, -0.065f, -0.065f, -0.03f, 0.13f, 0.075f, 0.06f, outer, 255, light);
                box(vc, entry, -0.048f, -0.12f, -0.026f, 0.096f, 0.06f, 0.052f, outer, 255, light);
                box(vc, entry, -0.028f, -0.165f, -0.02f, 0.056f, 0.05f, 0.04f, outer, 255, light);
                box(vc, entry, -0.038f, -0.085f, -0.035f, 0.076f, 0.07f, 0.012f, inner, 255, light);
                box(vc, entry, -0.022f, -0.12f, -0.033f, 0.044f, 0.04f, 0.010f, inner, 255, light);
            });
            matrices.pop();
        }
    }

    private static void renderGlasses(MatrixStack matrices, OrderedRenderCommandQueue queue,
                                      RenderLayer solid, RenderLayer glow, int light, int accent) {
        matrices.push();
        matrices.translate(0f, -0.255f, -0.268f);
        queue.submitCustom(matrices, solid, (entry, vc) -> {
            int frame = 0xFF14141E;
            box(vc, entry, -0.265f, -0.055f, -0.015f, 0.53f, 0.022f, 0.025f, frame, 255, light);
            box(vc, entry, -0.255f, 0.042f, -0.015f, 0.195f, 0.018f, 0.022f, frame, 255, light);
            box(vc, entry, 0.06f, 0.042f, -0.015f, 0.195f, 0.018f, 0.022f, frame, 255, light);
            box(vc, entry, -0.055f, -0.035f, -0.015f, 0.11f, 0.032f, 0.022f, frame, 255, light);
            box(vc, entry, -0.268f, -0.045f, 0.0f, 0.018f, 0.028f, 0.28f, frame, 255, light);
            box(vc, entry, 0.25f, -0.045f, 0.0f, 0.018f, 0.028f, 0.28f, frame, 255, light);
        });
        queue.submitCustom(matrices, glow, (entry, vc) -> {
            int lens = brighten(accent, 0.25f);
            box(vc, entry, -0.24f, -0.035f, -0.012f, 0.18f, 0.078f, 0.012f, lens, 190, FULLBRIGHT);
            box(vc, entry, 0.06f, -0.035f, -0.012f, 0.18f, 0.078f, 0.012f, lens, 190, FULLBRIGHT);
            box(vc, entry, -0.22f, -0.022f, -0.016f, 0.08f, 0.016f, 0.008f, 0xFFFFFFFF, 200, FULLBRIGHT);
            box(vc, entry, 0.08f, -0.022f, -0.016f, 0.08f, 0.016f, 0.008f, 0xFFFFFFFF, 200, FULLBRIGHT);
        });
        matrices.pop();
    }

    // ==================== SIRT VE KANAT KOZMETİKLERİ ====================

    private static void renderAngelWings(MatrixStack matrices, OrderedRenderCommandQueue queue,
                                         RenderLayer solid, RenderLayer glow, int light,
                                         float time, float speedFactor, int accent) {
        float flap = 22f + (float) Math.sin(time * (2.6f + speedFactor * 3.8f)) * (11f + speedFactor * 14f);
        int tipColor = brighten(accent, 0.45f);
        int featherBase = 0xFFF2F6FF;
        int featherShade = 0xFFD4DEEE;

        for (int side = -1; side <= 1; side += 2) {
            matrices.push();
            matrices.translate(side * 0.09f, 0.16f, 0.155f);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * -flap));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * -10f));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(8f));
            final int s = side;
            queue.submitCustom(matrices, solid, (entry, vc) -> {
                box(vc, entry, s > 0 ? 0f : -0.18f, -0.08f, -0.025f, 0.18f, 0.14f, 0.055f, featherBase, 255, light);
                box(vc, entry, s > 0 ? 0.14f : -0.38f, -0.18f, -0.02f, 0.24f, 0.12f, 0.048f, featherBase, 255, light);
                box(vc, entry, s > 0 ? 0.34f : -0.62f, -0.26f, -0.018f, 0.28f, 0.10f, 0.042f, featherBase, 255, light);
                float[][] feathers = {
                        {0.10f, -0.04f, 0.12f, 0.44f},
                        {0.22f, -0.10f, 0.12f, 0.52f},
                        {0.34f, -0.15f, 0.12f, 0.56f},
                        {0.46f, -0.20f, 0.12f, 0.54f},
                        {0.58f, -0.24f, 0.13f, 0.46f},
                        {0.70f, -0.22f, 0.12f, 0.34f},
                };
                for (int i = 0; i < feathers.length; i++) {
                    float[] f = feathers[i];
                    float fx = s > 0 ? f[0] : -(f[0] + f[2]);
                    int col = i % 2 == 0 ? featherBase : featherShade;
                    box(vc, entry, fx, f[1], -0.012f, f[2], f[3], 0.028f, col, 255, light);
                }
            });
            queue.submitCustom(matrices, glow, (entry, vc) -> {
                float[][] tips = {
                        {0.34f, 0.39f, 0.12f, 0.08f},
                        {0.46f, 0.32f, 0.12f, 0.08f},
                        {0.58f, 0.20f, 0.13f, 0.08f},
                        {0.70f, 0.10f, 0.12f, 0.07f},
                };
                for (float[] t : tips) {
                    float tx = s > 0 ? t[0] : -(t[0] + t[2]);
                    box(vc, entry, tx, t[1], -0.016f, t[2], t[3], 0.036f, tipColor, 215, FULLBRIGHT);
                }
            });
            matrices.pop();
        }
    }

    private static void renderDragonWings(MatrixStack matrices, OrderedRenderCommandQueue queue,
                                          RenderLayer solid, RenderLayer glow, int light,
                                          float time, float speedFactor, int accent) {
        float flap = 20f + (float) Math.sin(time * (2.2f + speedFactor * 3.5f)) * (14f + speedFactor * 14f);
        int bone = 0xFF14141F;
        int boneEdge = 0xFF28283A;

        for (int side = -1; side <= 1; side += 2) {
            matrices.push();
            matrices.translate(side * 0.09f, 0.15f, 0.16f);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * -flap));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * -8f));
            final int s = side;
            queue.submitCustom(matrices, solid, (entry, vc) -> {
                box(vc, entry, s > 0 ? 0f : -0.32f, -0.08f, -0.025f, 0.32f, 0.055f, 0.05f, bone, 255, light);
                box(vc, entry, s > 0 ? 0.28f : -0.68f, -0.26f, -0.022f, 0.40f, 0.05f, 0.044f, bone, 255, light);
                box(vc, entry, s > 0 ? 0.64f : -0.96f, -0.18f, -0.018f, 0.32f, 0.042f, 0.036f, boneEdge, 255, light);
                box(vc, entry, s > 0 ? 0.34f : -0.38f, -0.22f, -0.018f, 0.04f, 0.60f, 0.036f, bone, 255, light);
                box(vc, entry, s > 0 ? 0.60f : -0.64f, -0.24f, -0.018f, 0.038f, 0.66f, 0.034f, bone, 255, light);
                box(vc, entry, s > 0 ? 0.28f : -0.33f, -0.34f, -0.02f, 0.05f, 0.09f, 0.04f, accent, 255, light);
            });
            queue.submitCustom(matrices, glow, (entry, vc) -> {
                int mem = brighten(accent, 0.05f);
                doubleQuad(vc, entry,
                        0f, -0.04f, 0f,
                        s * 0.35f, -0.20f, 0f,
                        s * 0.35f, 0.34f, 0f,
                        s * 0.06f, 0.28f, 0f,
                        0, 0, 1, mem, 175, FULLBRIGHT);
                doubleQuad(vc, entry,
                        s * 0.35f, -0.20f, 0f,
                        s * 0.62f, -0.22f, 0f,
                        s * 0.62f, 0.38f, 0f,
                        s * 0.35f, 0.34f, 0f,
                        0, 0, 1, mixColor(mem, 0xFF0A0A14, 0.25f), 170, FULLBRIGHT);
                doubleQuad(vc, entry,
                        s * 0.62f, -0.20f, 0f,
                        s * 0.96f, -0.14f, 0f,
                        s * 0.80f, 0.28f, 0f,
                        s * 0.62f, 0.38f, 0f,
                        0, 0, 1, mem, 160, FULLBRIGHT);
            });
            matrices.pop();
        }
    }

    private static void renderButterflyWings(MatrixStack matrices, OrderedRenderCommandQueue queue,
                                             RenderLayer glow, RenderLayer trans, float time,
                                             float speedFactor, int accent) {
        float flap = 26f + (float) Math.sin(time * (4.6f + speedFactor * 5.0f)) * 24f;
        int outer = brighten(accent, 0.35f);
        int secondary = mixColor(accent, 0xFFFF79C6, 0.48f);

        for (int side = -1; side <= 1; side += 2) {
            matrices.push();
            matrices.translate(side * 0.05f, 0.16f, 0.155f);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * -flap));
            final int s = side;
            queue.submitCustom(matrices, glow, (entry, vc) -> {
                doubleQuad(vc, entry,
                        0f, 0.02f, 0f,
                        s * 0.64f, -0.34f, 0.02f,
                        s * 0.56f, 0.14f, 0.02f,
                        0f, 0.14f, 0f,
                        0, 0, 1, accent, 200, FULLBRIGHT);
                doubleQuad(vc, entry,
                        0f, 0.12f, 0f,
                        s * 0.44f, 0.14f, 0.015f,
                        s * 0.34f, 0.50f, 0.015f,
                        0f, 0.28f, 0f,
                        0, 0, 1, secondary, 195, FULLBRIGHT);
                box(vc, entry, s > 0 ? 0.36f : -0.45f, -0.14f, -0.01f, 0.09f, 0.09f, 0.03f, 0xFFFFFFFF, 225, FULLBRIGHT);
                box(vc, entry, s > 0 ? 0.19f : -0.26f, 0.22f, -0.01f, 0.07f, 0.07f, 0.03f, outer, 225, FULLBRIGHT);
            });
            queue.submitCustom(matrices, trans, (entry, vc) -> {
                box(vc, entry, s > 0 ? 0f : -0.60f, -0.24f, -0.008f, 0.60f, 0.022f, 0.02f, 0xFF141422, 220, FULLBRIGHT);
            });
            matrices.pop();
        }
    }

    private static void renderKatana(MatrixStack matrices, OrderedRenderCommandQueue queue,
                                     RenderLayer solid, RenderLayer glow, int light, int accent) {
        matrices.push();
        matrices.translate(0.02f, 0.34f, 0.175f);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-42f));
        queue.submitCustom(matrices, solid, (entry, vc) -> {
            box(vc, entry, -0.028f, -0.12f, -0.02f, 0.056f, 0.72f, 0.042f, 0xFF161622, 255, light);
            box(vc, entry, -0.032f, 0.54f, -0.024f, 0.064f, 0.07f, 0.05f, 0xFFD9B44A, 255, light);
            box(vc, entry, -0.078f, -0.15f, -0.055f, 0.156f, 0.028f, 0.11f, 0xFFE6BE4C, 255, light);
            box(vc, entry, -0.026f, -0.40f, -0.022f, 0.052f, 0.25f, 0.044f, 0xFF1E1E2E, 255, light);
            box(vc, entry, -0.03f, -0.43f, -0.026f, 0.06f, 0.035f, 0.052f, 0xFFD9B44A, 255, light);
            box(vc, entry, -0.034f, 0.10f, -0.026f, 0.068f, 0.045f, 0.054f, 0xFFB91C1C, 255, light);
        });
        queue.submitCustom(matrices, glow, (entry, vc) -> {
            box(vc, entry, -0.012f, -0.06f, 0.022f, 0.024f, 0.56f, 0.008f, accent, 220, FULLBRIGHT);
            for (int i = 0; i < 4; i++) {
                box(vc, entry, -0.03f, -0.37f + i * 0.055f, -0.026f, 0.06f, 0.022f, 0.052f, accent, 210, FULLBRIGHT);
            }
        });
        matrices.pop();
    }

    private static void renderScarf(MatrixStack matrices, OrderedRenderCommandQueue queue,
                                    RenderLayer solid, int light, float time, float speedFactor, int accent) {
        int main = accent;
        int dark = darken(accent, 0.72f);
        int stripe = brighten(accent, 0.55f);

        queue.submitCustom(matrices, solid, (entry, vc) -> {
            box(vc, entry, -0.285f, -0.02f, -0.175f, 0.57f, 0.105f, 0.35f, main, 255, light);
            box(vc, entry, -0.292f, 0.03f, -0.182f, 0.584f, 0.028f, 0.364f, stripe, 255, light);
        });

        float sway = (float) Math.sin(time * (3.2f + speedFactor * 4.5f)) * (8f + speedFactor * 16f);
        matrices.push();
        matrices.translate(0.11f, 0.06f, 0.16f);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(10f + speedFactor * 38f + Math.abs(sway) * 0.4f));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(sway * 0.6f));
        queue.submitCustom(matrices, solid, (entry, vc) -> {
            box(vc, entry, -0.075f, 0f, -0.02f, 0.15f, 0.36f, 0.042f, dark, 255, light);
            box(vc, entry, -0.075f, 0.24f, -0.022f, 0.15f, 0.045f, 0.046f, stripe, 255, light);
            box(vc, entry, -0.075f, 0.36f, -0.018f, 0.04f, 0.07f, 0.036f, main, 255, light);
            box(vc, entry, 0.035f, 0.36f, -0.018f, 0.04f, 0.07f, 0.036f, main, 255, light);
        });
        matrices.pop();
    }

    // ==================== YÖRÜNGE & AURA KOZMETİKLERİ ====================

    private static void renderOrbs(MatrixStack matrices, OrderedRenderCommandQueue queue,
                                   RenderLayer glow, float time, int accent) {
        int col2 = brighten(accent, 0.45f);
        for (int i = 0; i < 3; i++) {
            double angle = time * 1.65 + (Math.PI * 2 * i / 3.0);
            float ox = (float) Math.cos(angle) * 0.72f;
            float oz = (float) Math.sin(angle) * 0.72f;
            float oy = 0.48f + (float) Math.sin(time * 2.8 + i * 2.1) * 0.16f;
            matrices.push();
            matrices.translate(ox, oy, oz);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(time * 120f + i * 120f));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(45f));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(45f));
            final int idx = i;
            queue.submitCustom(matrices, glow, (entry, vc) -> {
                box(vc, entry, -0.06f, -0.06f, -0.06f, 0.12f, 0.12f, 0.12f, idx == 1 ? col2 : accent, 230, FULLBRIGHT);
                box(vc, entry, -0.035f, -0.035f, -0.035f, 0.07f, 0.07f, 0.07f, 0xFFFFFFFF, 240, FULLBRIGHT);
            });
            matrices.pop();
        }
    }

    private static void renderAura(MatrixStack matrices, OrderedRenderCommandQueue queue,
                                   RenderLayer glow, float time, int accent) {
        matrices.push();
        matrices.translate(0f, 1.46f, 0f);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(time * 42f));
        int bright = brighten(accent, 0.4f);
        queue.submitCustom(matrices, glow, (entry, vc) -> {
            drawRing(vc, entry, 0.72f, 0.035f, 24, accent, 175);
            drawRing(vc, entry, 0.48f, 0.022f, 18, bright, 150);
            for (int i = 0; i < 4; i++) {
                float a = (float) (Math.PI * 0.5 * i);
                float px = (float) Math.cos(a) * 0.72f;
                float pz = (float) Math.sin(a) * 0.72f;
                box(vc, entry, px - 0.045f, -0.02f, pz - 0.045f, 0.09f, 0.035f, 0.09f, 0xFFFFFFFF, 210, FULLBRIGHT);
            }
        });
        matrices.pop();
    }

    // ==================== 3D ÇİZİM YARDIMCILARI ====================

    private static void drawRing(VertexConsumer vc, MatrixStack.Entry entry,
                                 float radius, float halfWidth, int segs, int rgb, int alpha) {
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2 * i / segs);
            float a1 = (float) (Math.PI * 2 * (i + 1) / segs);
            float rIn = radius - halfWidth, rOut = radius + halfWidth;
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            doubleQuad(vc, entry,
                    c0 * rIn, 0f, s0 * rIn,
                    c0 * rOut, 0f, s0 * rOut,
                    c1 * rOut, 0f, s1 * rOut,
                    c1 * rIn, 0f, s1 * rIn,
                    0, 1, 0, rgb, alpha, FULLBRIGHT);
        }
    }

    private static void box(VertexConsumer vc, MatrixStack.Entry entry,
                            float x, float y, float z, float w, float h, float d,
                            int rgb, int a, int light) {
        float x1 = x + w, y1 = y + h, z1 = z + d;
        quad(vc, entry, x, y, z, x1, y, z, x1, y1, z, x, y1, z, 0, 0, -1, rgb, a, light);
        quad(vc, entry, x1, y, z1, x, y, z1, x, y1, z1, x1, y1, z1, 0, 0, 1, rgb, a, light);
        quad(vc, entry, x, y, z1, x, y, z, x, y1, z, x, y1, z1, -1, 0, 0, darken(rgb, 0.88f), a, light);
        quad(vc, entry, x1, y, z, x1, y, z1, x1, y1, z1, x1, y1, z, 1, 0, 0, darken(rgb, 0.88f), a, light);
        quad(vc, entry, x, y, z1, x1, y, z1, x1, y, z, x, y, z, 0, -1, 0, brighten(rgb, 0.08f), a, light);
        quad(vc, entry, x, y1, z, x1, y1, z, x1, y1, z1, x, y1, z1, 0, 1, 0, darken(rgb, 0.78f), a, light);
    }

    private static void doubleQuad(VertexConsumer vc, MatrixStack.Entry entry,
                                   float x0, float y0, float z0, float x1, float y1, float z1,
                                   float x2, float y2, float z2, float x3, float y3, float z3,
                                   float nx, float ny, float nz, int rgb, int a, int light) {
        quad(vc, entry, x0, y0, z0, x1, y1, z1, x2, y2, z2, x3, y3, z3, nx, ny, nz, rgb, a, light);
        quad(vc, entry, x3, y3, z3, x2, y2, z2, x1, y1, z1, x0, y0, z0, -nx, -ny, -nz, rgb, a, light);
    }

    private static void quad(VertexConsumer vc, MatrixStack.Entry entry,
                             float x0, float y0, float z0, float x1, float y1, float z1,
                             float x2, float y2, float z2, float x3, float y3, float z3,
                             float nx, float ny, float nz, int rgb, int a, int light) {
        int r = (rgb >> 16) & 0xFF, g = (rgb >> 8) & 0xFF, b = rgb & 0xFF;
        vc.vertex(entry, x0, y0, z0).color(r, g, b, a).texture(0.5f, 0.5f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, nx, ny, nz);
        vc.vertex(entry, x1, y1, z1).color(r, g, b, a).texture(0.5f, 0.5f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, nx, ny, nz);
        vc.vertex(entry, x2, y2, z2).color(r, g, b, a).texture(0.5f, 0.5f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, nx, ny, nz);
        vc.vertex(entry, x3, y3, z3).color(r, g, b, a).texture(0.5f, 0.5f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, nx, ny, nz);
    }

    private static int darken(int rgb, float factor) {
        int r = Math.max(0, Math.min(255, Math.round(((rgb >> 16) & 0xFF) * factor)));
        int g = Math.max(0, Math.min(255, Math.round(((rgb >> 8) & 0xFF) * factor)));
        int b = Math.max(0, Math.min(255, Math.round((rgb & 0xFF) * factor)));
        return (r << 16) | (g << 8) | b;
    }

    private static int brighten(int rgb, float amount) {
        return mixColor(rgb, 0xFFFFFF, amount);
    }

    private static int mixColor(int a, int b, float t) {
        int r = Math.round(((a >> 16) & 0xFF) + (((b >> 16) & 0xFF) - ((a >> 16) & 0xFF)) * t);
        int g = Math.round(((a >> 8) & 0xFF) + (((b >> 8) & 0xFF) - ((a >> 8) & 0xFF)) * t);
        int bl = Math.round((a & 0xFF) + ((b & 0xFF) - (a & 0xFF)) * t);
        return (r << 16) | (g << 8) | bl;
    }
}
