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
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.RotationAxis;

/**
 * Yüksek detaylı, eğimli/konik 3D kozmetik katmanı (gerçek çok yüzeyli geometri ve renk geçişleri).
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
        if (state.invisible) return;
        Entity entity = client.world != null ? client.world.getEntityById(state.id) : null;
        boolean isPreview = entity == null && state.id == -9999;
        if (!isPreview && !(entity instanceof PlayerEntity)) return;

        boolean isSelf = isPreview || entity == client.player;
        if (isSelf && !isPreview && client.options.getPerspective().isFirstPerson() && client.currentScreen == null) return;

        UUID uuid = (entity instanceof PlayerEntity player) ? player.getUuid() : client.getSession().getUuidOrNull();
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
        boolean sneaking = state.sneaking || state.isInPose(EntityPose.CROUCHING);
        boolean swimming = state.isInPose(EntityPose.SWIMMING);
        boolean gliding = state.isInPose(EntityPose.GLIDING);
        boolean sleeping = state.isInPose(EntityPose.SLEEPING);
        boolean lowPose = swimming || gliding || sleeping;

        RenderLayer solid = RenderLayers.entityCutoutNoCull(CosmeticTextures.WHITE, false);
        RenderLayer glow = RenderLayers.entityTranslucentEmissive(CosmeticTextures.WHITE, false);

        PlayerEntityModel model = getContextModel();

        // Gövdeye bağlı 3D kozmetikler
        if (wings || dragonWings || butterfly || katana || scarf) {
            matrices.push();
            model.body.applyTransform(matrices);
            if (sneaking) matrices.translate(0f, -0.06f, 0f);
            if (wings) renderAngelWings(matrices, queue, solid, glow, light, time, speedFactor, accent);
            if (dragonWings) renderDragonWings(matrices, queue, solid, glow, light, time, speedFactor, accent);
            if (butterfly) renderButterflyWings(matrices, queue, solid, glow, time, speedFactor, accent);
            if (katana) renderKatana(matrices, queue, solid, glow, light, accent, sneaking);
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
            if (catEars) renderCatEars(matrices, queue, solid, light, time, accent);
            if (glasses) renderGlasses(matrices, queue, solid, glow, light, accent);
            matrices.pop();
        }

        // Oyuncunun etrafında dönen 3D yörünge / aura kozmetikleri
        if (orbs && !sleeping) renderOrbs(matrices, queue, solid, glow, time, accent, sneaking, lowPose);
        if (aura && !lowPose) renderAura(matrices, queue, glow, time, accent, sneaking);
    }

    // ==================== BAŞ KOZMETİKLERİ ====================

    /** Pürüzsüz 32 segmentli çift katmanlı parlayan hale + dönen elmas yıldızcıklar. */
    private static void renderHalo(MatrixStack matrices, OrderedRenderCommandQueue queue,
                                   RenderLayer glow, float time, int accent) {
        matrices.push();
        float bob = (float) Math.sin(time * 2.8f) * 0.022f;
        matrices.translate(0f, -0.665f + bob, 0f);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float) Math.sin(time * 1.2f) * 4.5f));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(time * 32f));

        int gold = 0xFFFFE58F;
        int rim = mixColor(0xFFFFFFFF, gold, 0.35f);
        int softAura = mixColor(accent, 0xFFFFF3C4, 0.55f);

        queue.submitCustom(matrices, glow, (entry, vc) -> {
            // İç parlak çekirdek halka (32 segment, altıgen kesitli yumuşak torus)
            torusRing(vc, entry, 0.245f, 0.015f, 0.014f, 32, rim, gold, 245);
            // Dış yumuşak hale ışığı
            torusRing(vc, entry, 0.245f, 0.032f, 0.008f, 32, softAura, softAura, 72);
            // İnce alt ışık izi
            flatRing(vc, entry, 0.228f, 0.262f, 0.022f, 32, softAura, softAura, 90);
            // 4 adet küçük süzülen yıldız kristali
            for (int i = 0; i < 4; i++) {
                double a = Math.PI * 0.5 * i + time * 1.6;
                float sx = (float) Math.cos(a) * 0.295f;
                float sz = (float) Math.sin(a) * 0.295f;
                float sy = (float) Math.sin(time * 4.2 + i * 1.7) * 0.018f;
                float r = 0.018f + (float) Math.sin(time * 5.0 + i) * 0.004f;
                octahedron(vc, entry, sx, sy, sz, r, r * 1.45f, r, 0xFFFFFFFF, gold, 240, FULLBRIGHT);
            }
        });
        matrices.pop();
    }

    /** Sivri üçgen uçlu, kadife iç astarlı ve çok yüzeyli mücevherli altın kral tacı. */
    private static void renderCrown(MatrixStack matrices, OrderedRenderCommandQueue queue,
                                    RenderLayer solid, RenderLayer glow, int light, int accent) {
        matrices.push();
        matrices.translate(0f, -0.495f, 0f);
        int goldBright = 0xFFFBE076;
        int gold = 0xFFE5B332;
        int goldDark = 0xFFAA7616;
        int velvet = 0xFF7F1D2D;
        int velvetTop = 0xFFB0283E;

        queue.submitCustom(matrices, solid, (entry, vc) -> {
            float r = 0.258f;
            float bandH = 0.082f;
            float t = 0.022f;

            // Alt kabartmalı altın şerit (çift kademeli ince bordür)
            ringBand(vc, entry, r + 0.008f, t, -0.02f, 0.022f, goldBright, goldDark, light);
            ringBand(vc, entry, r, t, -bandH, 0.004f, gold, goldDark, light);
            ringBand(vc, entry, r + 0.006f, t * 0.85f, -bandH - 0.014f, -bandH + 0.002f, goldBright, gold, light);

            // İç kırmızı kadife kubbe
            taperBox(vc, entry, -r + t, -bandH - 0.005f, -r + t, r * 2 - t * 2, bandH, r * 2 - t * 2,
                    0.82f, 0.82f, 0f, 0f, velvetTop, velvet, 255, light);

            // 8 adet gerçek konik / üçgen sivri taç ucu + inci tepe noktaları
            float[][] points = {
                    {0f, -r + 0.01f, 0.145f, 0.058f},
                    {-0.155f, -r + 0.01f, 0.095f, 0.044f},
                    {0.155f, -r + 0.01f, 0.095f, 0.044f},
                    {0f, r - 0.01f, 0.115f, 0.050f},
                    {-r + 0.01f, -0.10f, 0.098f, 0.044f},
                    {-r + 0.01f, 0.10f, 0.098f, 0.044f},
                    {r - 0.01f, -0.10f, 0.098f, 0.044f},
                    {r - 0.01f, 0.10f, 0.098f, 0.044f},
            };
            for (float[] p : points) {
                float px = p[0], pz = p[1], ph = p[2], pw = p[3];
                float baseY = -bandH - 0.01f;
                // Gerçek sivrilen 4 yüzlü piramit uç
                taperBox(vc, entry, px - pw, baseY - ph, pz - 0.016f, pw * 2, ph, 0.032f,
                        0.12f, 0.30f, 0f, 0f, goldBright, gold, 255, light);
                // Ucunda parlayan minik elmas topuz
                octahedron(vc, entry, px, baseY - ph - 0.014f, pz, 0.022f, 0.022f, 0.022f, 0xFFFFF8DC, goldBright, 255, light);
            }
            // Ön orta küçük haç/taç süsü
            box(vc, entry, -0.012f, -bandH - 0.195f, -r - 0.002f, 0.024f, 0.055f, 0.018f, goldBright, 255, light);
            box(vc, entry, -0.028f, -bandH - 0.178f, -r - 0.002f, 0.056f, 0.018f, 0.018f, goldBright, 255, light);
        });

        // Çok yüzeyli parlayan mücevherler
        queue.submitCustom(matrices, glow, (entry, vc) -> {
            float r = 0.270f;
            float gy = -0.048f;
            // Merkez safir/tema elması
            octahedron(vc, entry, 0f, gy, -r, 0.030f, 0.038f, 0.022f, 0xFFE0F2FE, accent, 255, FULLBRIGHT);
            // Yan yakut & zümrüt kesme taşlar
            octahedron(vc, entry, -0.15f, gy, -r + 0.004f, 0.022f, 0.026f, 0.018f, 0xFFFFB4C2, 0xFFE11D48, 250, FULLBRIGHT);
            octahedron(vc, entry, 0.15f, gy, -r + 0.004f, 0.022f, 0.026f, 0.018f, 0xFFA7F3D0, 0xFF10B981, 250, FULLBRIGHT);
            // Arka ve yan mücevherler
            octahedron(vc, entry, 0f, gy, r, 0.026f, 0.030f, 0.018f, 0xFFE0F2FE, accent, 240, FULLBRIGHT);
            octahedron(vc, entry, -r, gy, 0f, 0.018f, 0.028f, 0.024f, 0xFFDDD6FE, 0xFF8B5CF6, 240, FULLBRIGHT);
            octahedron(vc, entry, r, gy, 0f, 0.018f, 0.028f, 0.024f, 0xFFDDD6FE, 0xFF8B5CF6, 240, FULLBRIGHT);
        });
        matrices.pop();
    }

    /** 9 segmentli geriye doğru kıvrılan, dokulu ve uçları kor gibi parlayan şeytan boynuzları. */
    private static void renderHorns(MatrixStack matrices, OrderedRenderCommandQueue queue,
                                    RenderLayer solid, RenderLayer glow, int light, int accent) {
        int rootCol = 0xFF1E141C;
        int midCol = 0xFF4A1828;
        int ember = mixColor(0xFFDC2626, accent, 0.25f);
        int tipGlow = mixColor(0xFFFFA84D, accent, 0.35f);

        for (int side = -1; side <= 1; side += 2) {
            matrices.push();
            matrices.translate(side * 0.155f, -0.465f, -0.155f);
            float segLen = 0.056f;
            float baseR = 0.044f;
            for (int i = 0; i < 8; i++) {
                float t0 = i / 8f;
                float t1 = (i + 1) / 8f;
                float r0 = baseR * (1f - t0 * 0.80f);
                float r1 = baseR * (1f - t1 * 0.80f);
                // Hafif kaburga dokusu
                float rib = (i % 2 == 0) ? 1.07f : 0.96f;
                int c0 = mixColor(rootCol, midCol, Math.min(1f, t0 * 1.4f));
                int c1 = t1 > 0.6f ? mixColor(midCol, ember, (t1 - 0.6f) / 0.4f) : mixColor(rootCol, midCol, Math.min(1f, t1 * 1.4f));
                final float fr0 = r0 * rib, fr1 = r1, flen = segLen;
                final int fc0 = c0, fc1 = c1;
                final boolean glowing = i >= 6;

                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * (i < 4 ? 14f : -7f)));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(i < 3 ? -24f : 14f));
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * 5f));

                if (!glowing) {
                    queue.submitCustom(matrices, solid, (entry, vc) ->
                            taperBox(vc, entry, -fr0, -flen, -fr0, fr0 * 2, flen, fr0 * 2,
                                    fr1 / fr0, fr1 / fr0, 0f, 0f, fc1, fc0, 255, light));
                } else {
                    final int gc0 = i == 6 ? ember : tipGlow;
                    final int gc1 = i == 6 ? tipGlow : 0xFFFFF3C4;
                    final float tipScale = i == 7 ? 0.15f : fr1 / fr0;
                    queue.submitCustom(matrices, glow, (entry, vc) ->
                            taperBox(vc, entry, -fr0, -flen, -fr0, fr0 * 2, flen, fr0 * 2,
                                    tipScale, tipScale, 0f, 0f,
                                    gc1, gc0, 248, FULLBRIGHT));
                }
                matrices.translate(0f, -segLen * 0.90f, 0f);
            }
            matrices.pop();
        }
    }

    /** İnce kıvrımlı, tüylü iç kulaklı ve arada hafif kıpırdayan sevimli kedi kulakları. */
    private static void renderCatEars(MatrixStack matrices, OrderedRenderCommandQueue queue,
                                      RenderLayer solid, int light, float time, int accent) {
        int furDark = 0xFF1A1B27;
        int furTip = 0xFF2C2F42;
        int earPink = 0xFFFF8EC4;
        int earDeep = 0xFFD95B96;
        int tuft = 0xFFF8F4F9;

        // Arada bir tatlı kulak seğirmesi
        float pulse = (float) Math.pow(Math.max(0.0, Math.sin(time * 0.9)), 24.0);
        for (int side = -1; side <= 1; side += 2) {
            float twitch = (side == 1 ? pulse * 10f : 0f);
            matrices.push();
            matrices.translate(side * 0.165f, -0.49f, -0.015f);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * (16f + twitch)));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-6f));
            queue.submitCustom(matrices, solid, (entry, vc) -> {
                // Dış yumuşak sivrilen kulak gövdesi (2 kademeli)
                taperBox(vc, entry, -0.072f, -0.088f, -0.032f, 0.144f, 0.095f, 0.064f,
                        0.68f, 0.72f, 0f, 0f, furTip, furDark, 255, light);
                taperBox(vc, entry, -0.050f, -0.172f, -0.023f, 0.100f, 0.090f, 0.046f,
                        0.18f, 0.35f, 0f, 0f, furTip, furTip, 255, light);
                // Pembe iç kulak oyuğu
                taperBox(vc, entry, -0.046f, -0.084f, -0.034f, 0.092f, 0.082f, 0.014f,
                        0.60f, 0.85f, 0f, 0f, earPink, earDeep, 255, light);
                taperBox(vc, entry, -0.028f, -0.144f, -0.028f, 0.056f, 0.062f, 0.012f,
                        0.18f, 0.70f, 0f, 0f, earPink, earPink, 255, light);
                // Küçük beyaz tüy tutamları
                taperBox(vc, entry, -0.038f, -0.030f, -0.038f, 0.042f, 0.032f, 0.012f,
                        0.30f, 0.65f, 0.01f, 0f, tuft, tuft, 255, light);
                taperBox(vc, entry, 0.002f, -0.025f, -0.038f, 0.038f, 0.028f, 0.012f,
                        0.30f, 0.65f, -0.01f, 0f, tuft, tuft, 255, light);
            });
            matrices.pop();
        }
    }

    /** İnce metal çerçeveli, parlama yansımalı şık siber/havacı gözlük. */
    private static void renderGlasses(MatrixStack matrices, OrderedRenderCommandQueue queue,
                                      RenderLayer solid, RenderLayer glow, int light, int accent) {
        matrices.push();
        matrices.translate(0f, -0.252f, -0.262f);
        int metal = 0xFF1A1D2B;
        int metalRim = 0xFF383E56;
        int lensTop = mixColor(0xFF0EA5E9, accent, 0.4f);
        int lensBot = mixColor(0xFF312E81, accent, 0.3f);

        queue.submitCustom(matrices, solid, (entry, vc) -> {
            // İnce üst kaş barı
            box(vc, entry, -0.255f, -0.052f, -0.010f, 0.51f, 0.013f, 0.018f, metalRim, 255, light);
            // İnce alt çerçeveler (hafif açılı aviator hissi)
            box(vc, entry, -0.238f, 0.026f, -0.010f, 0.168f, 0.010f, 0.016f, metal, 255, light);
            box(vc, entry, 0.070f, 0.026f, -0.010f, 0.168f, 0.010f, 0.016f, metal, 255, light);
            // Yan çerçeve uçları
            box(vc, entry, -0.252f, -0.044f, -0.010f, 0.012f, 0.074f, 0.016f, metal, 255, light);
            box(vc, entry, 0.240f, -0.044f, -0.010f, 0.012f, 0.074f, 0.016f, metal, 255, light);
            // İç burun çerçevesi
            box(vc, entry, -0.072f, -0.042f, -0.010f, 0.012f, 0.070f, 0.016f, metal, 255, light);
            box(vc, entry, 0.060f, -0.042f, -0.010f, 0.012f, 0.070f, 0.016f, metal, 255, light);
            box(vc, entry, -0.060f, -0.022f, -0.010f, 0.120f, 0.011f, 0.014f, metalRim, 255, light);
            // İnce saplar
            box(vc, entry, -0.264f, -0.044f, 0.002f, 0.012f, 0.015f, 0.255f, metal, 255, light);
            box(vc, entry, 0.252f, -0.044f, 0.002f, 0.012f, 0.015f, 0.255f, metal, 255, light);
        });
        queue.submitCustom(matrices, glow, (entry, vc) -> {
            // Degrade camlar
            doubleGradQuad(vc, entry,
                    -0.240f, -0.039f, -0.004f, -0.072f, -0.039f, -0.004f,
                    -0.072f, 0.026f, -0.004f, -0.236f, 0.026f, -0.004f,
                    0, 0, -1, lensTop, lensTop, lensBot, lensBot, 165, FULLBRIGHT);
            doubleGradQuad(vc, entry,
                    0.072f, -0.039f, -0.004f, 0.240f, -0.039f, -0.004f,
                    0.236f, 0.026f, -0.004f, 0.072f, 0.026f, -0.004f,
                    0, 0, -1, lensTop, lensTop, lensBot, lensBot, 165, FULLBRIGHT);
            // Çapraz cam yansıması
            doubleQuad(vc, entry,
                    -0.215f, -0.035f, -0.009f, -0.175f, -0.035f, -0.009f,
                    -0.125f, 0.022f, -0.009f, -0.155f, 0.022f, -0.009f,
                    0, 0, -1, 0xFFFFFFFF, 145, FULLBRIGHT);
            doubleQuad(vc, entry,
                    0.095f, -0.035f, -0.009f, 0.135f, -0.035f, -0.009f,
                    0.185f, 0.022f, -0.009f, 0.155f, 0.022f, -0.009f,
                    0, 0, -1, 0xFFFFFFFF, 145, FULLBRIGHT);
        });
        matrices.pop();
    }

    // ==================== SIRT VE KANAT KOZMETİKLERİ ====================

    /** Kıvrımlı 2 katmanlı, ince uçlara sivrilen tüylü melek kanatları. */
    private static void renderAngelWings(MatrixStack matrices, OrderedRenderCommandQueue queue,
                                         RenderLayer solid, RenderLayer glow, int light,
                                         float time, float speedFactor, int accent) {
        float flap = 20f + (float) Math.sin(time * (2.4f + speedFactor * 3.8f)) * (9f + speedFactor * 15f);
        int pureWhite = 0xFFFCFDFF;
        int silver = 0xFFD9E4F5;
        int shade = 0xFFAEBFD9;
        int tipGlow = mixColor(0xFFFFFFFF, accent, 0.35f);

        for (int side = -1; side <= 1; side += 2) {
            matrices.push();
            matrices.translate(side * 0.075f, 0.14f, 0.148f);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * -flap));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * -8f));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(7f));
            final int s = side;

            queue.submitCustom(matrices, solid, (entry, vc) -> {
                // Omuz kökü ve kavisli kanat kolu (3 kademe)
                taperBox(vc, entry, s > 0 ? -0.02f : -0.18f, -0.055f, -0.024f, 0.20f, 0.095f, 0.052f,
                        0.85f, 0.78f, s * 0.02f, 0f, pureWhite, silver, 255, light);
                taperBox(vc, entry, s > 0 ? 0.14f : -0.40f, -0.165f, -0.020f, 0.26f, 0.092f, 0.044f,
                        0.82f, 0.74f, s * 0.04f, 0f, pureWhite, silver, 255, light);
                taperBox(vc, entry, s > 0 ? 0.36f : -0.68f, -0.255f, -0.017f, 0.32f, 0.080f, 0.036f,
                        0.68f, 0.60f, s * 0.05f, 0f, pureWhite, shade, 255, light);

                // Alt uzun uçuş tüyleri (kavisli yelpaze + gerçek sivrilen uçlar)
                int primaryCount = 9;
                for (int i = 0; i < primaryCount; i++) {
                    float t = i / (float) (primaryCount - 1);
                    float dist = 0.08f + t * 0.74f;
                    float rootY = -0.02f - (float) Math.sin(t * Math.PI * 0.78) * 0.22f;
                    float len = 0.34f + (float) Math.sin(t * Math.PI * 0.92) * 0.38f;
                    float width = 0.095f - t * 0.018f;
                    float angleOut = s * (0.08f + t * 0.22f);
                    float zOff = 0.004f * i;
                    float xBase = s > 0 ? dist : -(dist + width);
                    int colTop = i % 2 == 0 ? pureWhite : silver;
                    int colBot = i % 2 == 0 ? silver : shade;
                    taperBox(vc, entry, xBase, rootY, -0.012f + zOff, width, len, 0.024f,
                            0.28f, 0.45f, angleOut, 0f, colTop, colBot, 255, light);
                }

                // Üst katman kısa örtü tüyleri (derinlik ve hacim katar)
                int covertCount = 6;
                for (int i = 0; i < covertCount; i++) {
                    float t = i / (float) (covertCount - 1);
                    float dist = 0.05f + t * 0.46f;
                    float rootY = -0.04f - (float) Math.sin(t * Math.PI * 0.7) * 0.16f;
                    float len = 0.22f + (float) Math.sin(t * Math.PI * 0.85) * 0.16f;
                    float width = 0.092f;
                    float xBase = s > 0 ? dist : -(dist + width);
                    taperBox(vc, entry, xBase, rootY, 0.014f, width, len, 0.022f,
                            0.38f, 0.50f, s * 0.06f, 0f, pureWhite, pureWhite, 255, light);
                }
            });

            // Yumuşak ışıltılı dış tüy uçları
            queue.submitCustom(matrices, glow, (entry, vc) -> {
                for (int i = 4; i < 9; i++) {
                    float t = i / 8f;
                    float dist = 0.08f + t * 0.74f;
                    float rootY = -0.02f - (float) Math.sin(t * Math.PI * 0.78) * 0.22f;
                    float len = 0.34f + (float) Math.sin(t * Math.PI * 0.92) * 0.38f;
                    float width = 0.095f - t * 0.018f;
                    float tipX = s * (dist + width * 0.5f + 0.08f + t * 0.22f);
                    doubleGradQuadAlpha(vc, entry,
                            s * (dist + 0.01f), rootY + len * 0.52f, 0.008f + 0.004f * i,
                            s * (dist + width), rootY + len * 0.52f, 0.008f + 0.004f * i,
                            tipX, rootY + len + 0.04f, 0.008f + 0.004f * i,
                            tipX - s * 0.018f, rootY + len + 0.04f, 0.008f + 0.004f * i,
                            0, 0, 1, tipGlow, tipGlow, tipGlow, tipGlow, 0, 0, 155, 155, FULLBRIGHT);
                }
            });
            matrices.pop();
        }
    }

    /** Kavisli obsidyen kemik iskelet, tırnaklı dirsek ve kademeli parlayan zarlı ejderha kanatları. */
    private static void renderDragonWings(MatrixStack matrices, OrderedRenderCommandQueue queue,
                                          RenderLayer solid, RenderLayer glow, int light,
                                          float time, float speedFactor, int accent) {
        float flap = 20f + (float) Math.sin(time * (2.2f + speedFactor * 3.5f)) * (13f + speedFactor * 14f);
        int boneDark = 0xFF12121B;
        int boneEdge = 0xFF2B2F45;
        int memCore = 0xFF1C1028;
        int memMid = mixColor(0xFF3B154A, accent, 0.42f);
        int memGlow = mixColor(accent, 0xFF7DD3FC, 0.25f);

        for (int side = -1; side <= 1; side += 2) {
            matrices.push();
            matrices.translate(side * 0.075f, 0.14f, 0.155f);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * -flap));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * -6f));
            final int s = side;

            // Eklem koordinatları
            float x0 = 0f, y0 = 0f;
            float x1 = s * 0.28f, y1 = -0.15f; // dirsek
            float x2 = s * 0.62f, y2 = -0.34f; // bilek
            float x3 = s * 1.04f, y3 = -0.14f; // en dış uç

            queue.submitCustom(matrices, solid, (entry, vc) -> {
                // Kalın omuz → dirsek → bilek → dış uç kemikleri
                boneSegment(vc, entry, x0, y0, x1, y1, 0.036f, 0.028f, boneEdge, boneDark, light);
                boneSegment(vc, entry, x1, y1, x2, y2, 0.030f, 0.024f, boneEdge, boneDark, light);
                boneSegment(vc, entry, x2, y2, x3, y3, 0.024f, 0.008f, boneEdge, boneDark, light);
                // Başparmak tırnağı (bilekte yukarı doğru sivri)
                boneSegment(vc, entry, x2, y2, x2 + s * 0.04f, y2 - 0.13f, 0.022f, 0.004f, memGlow, boneDark, light);
                // Parmak ışınları (yarasa/ejderha yelpazesi)
                boneSegment(vc, entry, x2, y2, s * 0.22f, 0.34f, 0.018f, 0.006f, boneEdge, boneDark, light);
                boneSegment(vc, entry, x2, y2, s * 0.50f, 0.44f, 0.018f, 0.006f, boneEdge, boneDark, light);
                boneSegment(vc, entry, x2, y2, s * 0.78f, 0.36f, 0.016f, 0.006f, boneEdge, boneDark, light);
            });

            // Kademeli yarı saydam oyuk (scalloped) ejderha zarları
            queue.submitCustom(matrices, glow, (entry, vc) -> {
                // 1. İç zar
                doubleGradQuad(vc, entry,
                        x0, y0 + 0.01f, 0f, x2, y2 + 0.02f, 0f,
                        s * 0.22f, 0.32f, 0f, s * 0.04f, 0.22f, 0f,
                        0, 0, 1, memCore, memMid, memGlow, memCore, 185, FULLBRIGHT);
                // 2. Orta zar
                doubleGradQuad(vc, entry,
                        x2, y2 + 0.02f, 0f, s * 0.50f, 0.42f, 0f,
                        s * 0.36f, 0.26f, 0f, s * 0.22f, 0.32f, 0f,
                        0, 0, 1, memMid, memGlow, memCore, memGlow, 178, FULLBRIGHT);
                // 3. Orta-dış zar
                doubleGradQuad(vc, entry,
                        x2, y2 + 0.02f, 0f, s * 0.78f, 0.34f, 0f,
                        s * 0.64f, 0.23f, 0f, s * 0.50f, 0.42f, 0f,
                        0, 0, 1, memMid, memGlow, memCore, memGlow, 172, FULLBRIGHT);
                // 4. Dış uç zar
                doubleGradQuad(vc, entry,
                        x2, y2 + 0.02f, 0f, x3, y3 + 0.01f, 0f,
                        s * 0.88f, 0.14f, 0f, s * 0.78f, 0.34f, 0f,
                        0, 0, 1, memMid, memGlow, memCore, memGlow, 165, FULLBRIGHT);
            });
            matrices.pop();
        }
    }

    /** İnce koyu damar çerçeveli, parlak renk geçişli ve inci benekli kelebek kanatları. */
    private static void renderButterflyWings(MatrixStack matrices, OrderedRenderCommandQueue queue,
                                             RenderLayer solid, RenderLayer glow, float time,
                                             float speedFactor, int accent) {
        float flap = 24f + (float) Math.sin(time * (4.2f + speedFactor * 5.0f)) * 23f;
        int frame = 0xFF141320;
        int innerCol = mixColor(0xFF38BDF8, accent, 0.4f);
        int outerCol = mixColor(0xFFC084FC, accent, 0.25f);
        int lowCol = mixColor(0xFFF472B6, accent, 0.35f);

        for (int side = -1; side <= 1; side += 2) {
            matrices.push();
            matrices.translate(side * 0.045f, 0.16f, 0.155f);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * -flap));
            final int s = side;

            queue.submitCustom(matrices, solid, (entry, vc) -> {
                // Zarif koyu çerçeve damarları
                boneSegment(vc, entry, 0f, 0.02f, s * 0.66f, -0.34f, 0.014f, 0.008f, frame, frame, FULLBRIGHT);
                boneSegment(vc, entry, s * 0.66f, -0.34f, s * 0.62f, 0.06f, 0.012f, 0.010f, frame, frame, FULLBRIGHT);
                boneSegment(vc, entry, s * 0.62f, 0.06f, s * 0.38f, 0.16f, 0.010f, 0.008f, frame, frame, FULLBRIGHT);
                boneSegment(vc, entry, 0f, 0.08f, s * 0.58f, -0.08f, 0.008f, 0.006f, frame, frame, FULLBRIGHT);
                boneSegment(vc, entry, 0f, 0.16f, s * 0.44f, 0.22f, 0.010f, 0.007f, frame, frame, FULLBRIGHT);
                boneSegment(vc, entry, s * 0.44f, 0.22f, s * 0.30f, 0.52f, 0.010f, 0.006f, frame, frame, FULLBRIGHT);
            });

            queue.submitCustom(matrices, glow, (entry, vc) -> {
                // Üst büyük kavisli kanat (2 panelli renk geçişi)
                doubleGradQuad(vc, entry,
                        0f, 0.02f, 0f, s * 0.40f, -0.26f, 0.015f,
                        s * 0.64f, -0.32f, 0.020f, s * 0.56f, -0.06f, 0.016f,
                        0, 0, 1, 0xFFE0F2FE, innerCol, outerCol, innerCol, 200, FULLBRIGHT);
                doubleGradQuad(vc, entry,
                        0f, 0.02f, 0f, s * 0.56f, -0.06f, 0.016f,
                        s * 0.58f, 0.07f, 0.015f, 0f, 0.14f, 0f,
                        0, 0, 1, 0xFFE0F2FE, innerCol, lowCol, outerCol, 195, FULLBRIGHT);
                // Alt kanat
                doubleGradQuad(vc, entry,
                        0f, 0.14f, 0f, s * 0.42f, 0.18f, 0.012f,
                        s * 0.34f, 0.46f, 0.012f, s * 0.10f, 0.48f, 0.008f,
                        0, 0, 1, innerCol, outerCol, lowCol, 0xFFFFE4F3, 190, FULLBRIGHT);
                // Parlak inci benekler
                octahedron(vc, entry, s * 0.48f, -0.20f, 0.018f, 0.028f, 0.028f, 0.010f, 0xFFFFFFFF, innerCol, 235, FULLBRIGHT);
                octahedron(vc, entry, s * 0.38f, -0.04f, 0.016f, 0.020f, 0.020f, 0.010f, 0xFFFFFFFF, outerCol, 225, FULLBRIGHT);
                octahedron(vc, entry, s * 0.24f, 0.32f, 0.014f, 0.024f, 0.024f, 0.010f, 0xFFFFFFFF, lowCol, 225, FULLBRIGHT);
            });
            matrices.pop();
        }
    }

    /** İnce, lake kınlı, altın tsubalı ve elmas sargılı samuray katanası. */
    private static void renderKatana(MatrixStack matrices, OrderedRenderCommandQueue queue,
                                     RenderLayer solid, RenderLayer glow, int light, int accent, boolean sneaking) {
        matrices.push();
        matrices.translate(0.01f, sneaking ? 0.22f : 0.31f, 0.168f);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(sneaking ? -54f : -43f));

        int saya = 0xFF141520;
        int sayaHighlight = 0xFF282B3E;
        int gold = 0xFFE8BF4A;
        int goldDark = 0xFFB0821A;
        int wrap = 0xFF1E1F2E;
        int crimson = 0xFFB91C1C;
        int silver = 0xFFE5EAF2;

        queue.submitCustom(matrices, solid, (entry, vc) -> {
            // Hafif kavisli ince kın (3 parça — gerçek katana kavisi)
            boneSegment(vc, entry, 0f, -0.11f, -0.004f, 0.16f, 0.022f, 0.021f, sayaHighlight, saya, light);
            boneSegment(vc, entry, -0.004f, 0.16f, -0.018f, 0.42f, 0.021f, 0.019f, sayaHighlight, saya, light);
            boneSegment(vc, entry, -0.018f, 0.42f, -0.044f, 0.62f, 0.019f, 0.016f, sayaHighlight, saya, light);
            // Altın uç başlık (kojiri)
            boneSegment(vc, entry, -0.040f, 0.58f, -0.048f, 0.65f, 0.022f, 0.020f, gold, goldDark, light);
            // Gümüş yaka (habaki)
            box(vc, entry, -0.024f, -0.135f, -0.020f, 0.048f, 0.032f, 0.040f, silver, 255, light);
            // Sekizgen altın koruyucu (tsuba)
            box(vc, entry, -0.068f, -0.155f, -0.048f, 0.136f, 0.020f, 0.096f, gold, 255, light);
            box(vc, entry, -0.048f, -0.158f, -0.062f, 0.096f, 0.026f, 0.124f, goldDark, 255, light);
            // İnce hafif kavisli sap (tsuka)
            boneSegment(vc, entry, 0f, -0.155f, 0.014f, -0.405f, 0.021f, 0.019f, wrap, saya, light);
            // Sap başlığı (kashira)
            box(vc, entry, -0.010f, -0.428f, -0.024f, 0.048f, 0.028f, 0.048f, gold, 255, light);
            // Kırmızı sageo kuşak ve sarkan uç
            box(vc, entry, -0.032f, 0.08f, -0.026f, 0.060f, 0.040f, 0.052f, crimson, 255, light);
            boneSegment(vc, entry, -0.028f, 0.11f, -0.065f, 0.25f, 0.011f, 0.008f, crimson, 0xFF7F1D1D, light);
        });
        queue.submitCustom(matrices, glow, (entry, vc) -> {
            // Sap elmas sargı düğümleri (tsuka-ito)
            for (int i = 0; i < 5; i++) {
                float y = -0.19f - i * 0.042f;
                float x = i * 0.0024f;
                octahedron(vc, entry, x, y, 0.022f, 0.012f, 0.014f, 0.006f, 0xFFFFFFFF, accent, 215, FULLBRIGHT);
                octahedron(vc, entry, x, y, -0.022f, 0.012f, 0.014f, 0.006f, 0xFFFFFFFF, accent, 215, FULLBRIGHT);
            }
            // Kın boyunca ince parlak hat
            boneSegment(vc, entry, -0.004f, -0.06f, -0.038f, 0.54f, 0.005f, 0.004f, accent, 0xFFE0F2FE, FULLBRIGHT);
        });
        matrices.pop();
    }

    /** Katmanlı, düğümlü ve 3 segmentte yumuşak dalgalanan püsküllü atkı. */
    private static void renderScarf(MatrixStack matrices, OrderedRenderCommandQueue queue,
                                    RenderLayer solid, int light, float time, float speedFactor, int accent) {
        int main = mixColor(0xFFDC2626, accent, 0.35f);
        int shade = darken(main, 0.72f);
        int stripe = 0xFFF8FAFC;

        queue.submitCustom(matrices, solid, (entry, vc) -> {
            // Katmanlı boyun sargısı (kalın tuğla yerine 2 ince zarif kat)
            taperBox(vc, entry, -0.275f, -0.028f, -0.158f, 0.55f, 0.068f, 0.316f,
                    0.96f, 0.96f, 0f, 0f, main, shade, 255, light);
            taperBox(vc, entry, -0.268f, 0.034f, -0.152f, 0.536f, 0.056f, 0.304f,
                    1.03f, 1.03f, 0f, 0f, shade, main, 255, light);
            // Beyaz dokuma şerit
            box(vc, entry, -0.276f, 0.026f, -0.159f, 0.552f, 0.018f, 0.318f, stripe, 255, light);
            // Arkada küçük düğüm
            box(vc, entry, 0.04f, 0.01f, 0.138f, 0.12f, 0.075f, 0.055f, main, 255, light);
        });

        // 3 eklemli yumuşak dalgalanan kuyruk + püsküller
        matrices.push();
        matrices.translate(0.10f, 0.065f, 0.165f);
        for (int i = 0; i < 3; i++) {
            float wave = (float) Math.sin(time * (3.0f + speedFactor * 4.5f) - i * 0.9f) * (6f + speedFactor * 12f);
            float lift = 8f + speedFactor * (14f + i * 7f) + Math.abs(wave) * 0.35f;
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(i == 0 ? lift : wave * 0.7f));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(wave * 0.45f));
            final int seg = i;
            queue.submitCustom(matrices, solid, (entry, vc) -> {
                float len = 0.145f;
                int c = seg == 1 ? stripe : (seg == 0 ? main : shade);
                box(vc, entry, -0.062f, 0f, -0.014f, 0.124f, len, 0.028f, c, 255, light);
                if (seg == 2) {
                    // İnce püskül uçları
                    for (int f = 0; f < 4; f++) {
                        float fx = -0.058f + f * 0.034f;
                        box(vc, entry, fx, len, -0.010f, 0.016f, 0.055f, 0.020f, main, 255, light);
                    }
                }
            });
            matrices.translate(0f, 0.140f, 0f);
        }
        matrices.pop();
    }

    // ==================== YÖRÜNGE & AURA KOZMETİKLERİ ====================

    /** 3 adet gerçek 8 yüzlü parlayan yörünge kristali ve çevrelerinde ince halkalar. */
    private static void renderOrbs(MatrixStack matrices, OrderedRenderCommandQueue queue,
                                   RenderLayer solid, RenderLayer glow, float time, int accent,
                                   boolean sneaking, boolean lowPose) {
        int col2 = mixColor(0xFF38BDF8, accent, 0.35f);
        float baseY = lowPose ? 0.20f : (sneaking ? 0.36f : 0.48f);
        for (int i = 0; i < 3; i++) {
            double angle = time * 1.45 + (Math.PI * 2 * i / 3.0);
            float ox = (float) Math.cos(angle) * 0.72f;
            float oz = (float) Math.sin(angle) * 0.72f;
            float oy = baseY + (float) Math.sin(time * 2.5 + i * 2.1) * 0.11f;
            matrices.push();
            matrices.translate(ox, oy, oz);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(time * 110f + i * 120f));
            final int col = i == 1 ? 0xFFFFFFFF : col2;
            queue.submitCustom(matrices, glow, (entry, vc) -> {
                // Gerçek 8 yüzlü keskin kristal
                octahedron(vc, entry, 0f, 0f, 0f, 0.068f, 0.105f, 0.068f, 0xFFE0F2FE, col, 240, FULLBRIGHT);
                // İnce dönen dış yörünge halkası
                flatRing(vc, entry, 0.095f, 0.110f, 0f, 16, col, 0xFFFFFFFF, 145);
            });
            matrices.pop();
        }
    }

    /** İnce çok katmanlı dönen büyülü yıldız halkası ve yükselen ışık zerreleri. */
    private static void renderAura(MatrixStack matrices, OrderedRenderCommandQueue queue,
                                   RenderLayer glow, float time, int accent, boolean sneaking) {
        matrices.push();
        float floorY = sneaking ? 1.32f : 1.46f;
        matrices.translate(0f, floorY, 0f);
        int bright = mixColor(0xFFFFFFFF, accent, 0.4f);

        queue.submitCustom(matrices, glow, (entry, vc) -> {
            // Dış yumuşak ışık diski (içten dışa şeffaflaşarak sönümlenir)
            flatRingFade(vc, entry, 0.54f, 0.79f, 0f, 36, accent, accent, 85, 0);
            // Keskin dış ince çember
            flatRing(vc, entry, 0.71f, 0.735f, -0.002f, 36, bright, accent, 200);
            // Keskin iç ince çember
            flatRing(vc, entry, 0.49f, 0.51f, -0.002f, 28, bright, accent, 170);

            // Dönen 6 köşeli zarif yıldız çizgileri
            float spin = time * 0.75f;
            for (int t = 0; t < 2; t++) {
                float off = spin + t * (float) (Math.PI / 3.0);
                for (int i = 0; i < 3; i++) {
                    float a0 = off + (float) (Math.PI * 2 * i / 3.0);
                    float a1 = off + (float) (Math.PI * 2 * ((i + 1) % 3) / 3.0);
                    flatLine(vc, entry,
                            (float) Math.cos(a0) * 0.71f, -0.004f, (float) Math.sin(a0) * 0.71f,
                            (float) Math.cos(a1) * 0.71f, -0.004f, (float) Math.sin(a1) * 0.71f,
                            0.011f, bright, 155);
                }
            }

            // Yavaşça yukarı süzülen küçük ışık kristalleri
            for (int i = 0; i < 6; i++) {
                float phase = ((time * 0.45f) + i / 6f) % 1f;
                float a = i * (float) (Math.PI / 3.0) + time * 0.6f;
                float px = (float) Math.cos(a) * 0.64f;
                float pz = (float) Math.sin(a) * 0.64f;
                float py = -phase * 0.52f;
                int alpha = Math.round((1f - phase) * 180f);
                octahedron(vc, entry, px, py, pz, 0.016f, 0.024f, 0.016f, 0xFFFFFFFF, accent, alpha, FULLBRIGHT);
            }
        });
        matrices.pop();
    }

    // ==================== GELİŞMİŞ 3D GEOMETRİ YARDIMCILARI ====================

    /** 6 yüzeyli dikdörtgen prizma. */
    private static void box(VertexConsumer vc, MatrixStack.Entry entry,
                            float x, float y, float z, float w, float h, float d,
                            int rgb, int a, int light) {
        taperBox(vc, entry, x, y, z, w, h, d, 1f, 1f, 0f, 0f, rgb, rgb, a, light);
    }

    /** Üst yüzü daraltılmış/kaydırılmış prizma — kanat tüyü, boynuz, taç ucu ve kulak için. */
    private static void taperBox(VertexConsumer vc, MatrixStack.Entry entry,
                                 float x, float y, float z, float w, float h, float d,
                                 float topScaleX, float topScaleZ, float topShiftX, float topShiftZ,
                                 int topRgb, int botRgb, int a, int light) {
        float cx = x + w * 0.5f, cz = z + d * 0.5f;
        float bx0 = x, bx1 = x + w, bz0 = z, bz1 = z + d;
        float tw = w * topScaleX * 0.5f, td = d * topScaleZ * 0.5f;
        float tx0 = cx + topShiftX - tw, tx1 = cx + topShiftX + tw;
        float tz0 = cz + topShiftZ - td, tz1 = cz + topShiftZ + td;
        float yTop = y, yBot = y + h;

        // Ön (-Z) ve Arka (+Z)
        gradQuad(vc, entry, tx0, yTop, tz0, tx1, yTop, tz0, bx1, yBot, bz0, bx0, yBot, bz0, 0, 0, -1, topRgb, topRgb, botRgb, botRgb, a, light);
        gradQuad(vc, entry, tx1, yTop, tz1, tx0, yTop, tz1, bx0, yBot, bz1, bx1, yBot, bz1, 0, 0, 1, topRgb, topRgb, botRgb, botRgb, a, light);
        // Sol (-X) ve Sağ (+X)
        int sdTop = darken(topRgb, 0.87f), sdBot = darken(botRgb, 0.87f);
        gradQuad(vc, entry, tx0, yTop, tz1, tx0, yTop, tz0, bx0, yBot, bz0, bx0, yBot, bz1, -1, 0, 0, sdTop, sdTop, sdBot, sdBot, a, light);
        gradQuad(vc, entry, tx1, yTop, tz0, tx1, yTop, tz1, bx1, yBot, bz1, bx1, yBot, bz0, 1, 0, 0, sdTop, sdTop, sdBot, sdBot, a, light);
        // Üst (-Y) ve Alt (+Y)
        quad(vc, entry, tx0, yTop, tz1, tx1, yTop, tz1, tx1, yTop, tz0, tx0, yTop, tz0, 0, -1, 0, brighten(topRgb, 0.08f), a, light);
        quad(vc, entry, bx0, yBot, bz0, bx1, yBot, bz0, bx1, yBot, bz1, bx0, yBot, bz1, 0, 1, 0, darken(botRgb, 0.78f), a, light);
    }

    /** İki 3D nokta arasında kalınlıktan uca sivrilen kemik/şerit çubuğu. */
    private static void boneSegment(VertexConsumer vc, MatrixStack.Entry entry,
                                    float x0, float y0, float x1, float y1,
                                    float r0, float r1, int topCol, int botCol, int light) {
        float dx = x1 - x0, dy = y1 - y0;
        float len = (float) Math.hypot(dx, dy);
        if (len < 1e-4f) return;
        float px = -dy / len, py = dx / len;
        float ax0 = x0 + px * r0, ay0 = y0 + py * r0, bx0 = x0 - px * r0, by0 = y0 - py * r0;
        float ax1 = x1 + px * r1, ay1 = y1 + py * r1, bx1 = x1 - px * r1, by1 = y1 - py * r1;
        // Ön (+Z) ve Arka (-Z)
        gradQuad(vc, entry, ax0, ay0, r0, bx0, by0, r0, bx1, by1, r1, ax1, ay1, r1, 0, 0, 1, topCol, topCol, botCol, botCol, 255, light);
        gradQuad(vc, entry, bx0, by0, -r0, ax0, ay0, -r0, ax1, ay1, -r1, bx1, by1, -r1, 0, 0, -1, topCol, topCol, botCol, botCol, 255, light);
        // Üst/alt kenarlar
        gradQuad(vc, entry, ax0, ay0, -r0, ax0, ay0, r0, ax1, ay1, r1, ax1, ay1, -r1, px, py, 0, brighten(topCol, 0.08f), brighten(topCol, 0.08f), topCol, topCol, 255, light);
        gradQuad(vc, entry, bx0, by0, r0, bx0, by0, -r0, bx1, by1, -r1, bx1, by1, r1, -px, -py, 0, botCol, botCol, darken(botCol, 0.8f), darken(botCol, 0.8f), 255, light);
    }

    /** Gerçek 8 yüzlü (elmas biçimli) 3D oktahedron kristal. */
    private static void octahedron(VertexConsumer vc, MatrixStack.Entry entry,
                                   float cx, float cy, float cz, float rx, float ry, float rz,
                                   int topCol, int botCol, int a, int light) {
        float[][] eq = {
                {cx + rx, cy, cz},
                {cx, cy, cz + rz},
                {cx - rx, cy, cz},
                {cx, cy, cz - rz}
        };
        int mid = mixColor(topCol, botCol, 0.5f);
        for (int i = 0; i < 4; i++) {
            float[] p0 = eq[i], p1 = eq[(i + 1) % 4];
            float shade = (i == 0 || i == 3) ? 1.0f : 0.82f;
            int cTop = darken(topCol, shade);
            int cMid = darken(mid, shade);
            int cBot = darken(botCol, shade * 0.9f);
            // Üst üçgen (dejenere quad)
            gradQuad(vc, entry, cx, cy - ry, cz, cx, cy - ry, cz, p1[0], p1[1], p1[2], p0[0], p0[1], p0[2],
                    0, -0.7f, 0, cTop, cTop, cMid, cMid, a, light);
            // Alt üçgen
            gradQuad(vc, entry, p0[0], p0[1], p0[2], p1[0], p1[1], p1[2], cx, cy + ry, cz, cx, cy + ry, cz,
                    0, 0.7f, 0, cMid, cMid, cBot, cBot, a, light);
        }
    }

    /** İçi oyuk pürüzsüz dikdörtgen çerçeve bandı (taç için). */
    private static void ringBand(VertexConsumer vc, MatrixStack.Entry entry,
                                 float r, float t, float y0, float y1, int topCol, int botCol, int light) {
        float h = y1 - y0;
        taperBox(vc, entry, -r, y0, -r, r * 2, h, t, 1f, 1f, 0f, 0f, topCol, botCol, 255, light);
        taperBox(vc, entry, -r, y0, r - t, r * 2, h, t, 1f, 1f, 0f, 0f, topCol, botCol, 255, light);
        taperBox(vc, entry, -r, y0, -r, t, h, r * 2, 1f, 1f, 0f, 0f, darken(topCol, 0.9f), darken(botCol, 0.9f), 255, light);
        taperBox(vc, entry, r - t, y0, -r, t, h, r * 2, 1f, 1f, 0f, 0f, darken(topCol, 0.9f), darken(botCol, 0.9f), 255, light);
    }

    /** 32 segmentli yumuşak torus halka (hale için). */
    private static void torusRing(VertexConsumer vc, MatrixStack.Entry entry,
                                  float radius, float halfW, float halfH, int segs,
                                  int topCol, int botCol, int alpha) {
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2 * i / segs);
            float a1 = (float) (Math.PI * 2 * (i + 1) / segs);
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            float rIn = radius - halfW, rOut = radius + halfW;
            doubleGradQuad(vc, entry, c0 * rIn, -halfH, s0 * rIn, c0 * rOut, -halfH, s0 * rOut,
                    c1 * rOut, -halfH, s1 * rOut, c1 * rIn, -halfH, s1 * rIn,
                    0, -1, 0, topCol, topCol, topCol, topCol, alpha, FULLBRIGHT);
            doubleGradQuad(vc, entry, c0 * rIn, halfH, s0 * rIn, c0 * rOut, halfH, s0 * rOut,
                    c1 * rOut, halfH, s1 * rOut, c1 * rIn, halfH, s1 * rIn,
                    0, 1, 0, botCol, botCol, botCol, botCol, alpha, FULLBRIGHT);
            doubleGradQuad(vc, entry, c0 * rOut, -halfH, s0 * rOut, c0 * rOut, halfH, s0 * rOut,
                    c1 * rOut, halfH, s1 * rOut, c1 * rOut, -halfH, s1 * rOut,
                    c0, 0, s0, topCol, botCol, botCol, topCol, alpha, FULLBRIGHT);
            doubleGradQuad(vc, entry, c0 * rIn, -halfH, s0 * rIn, c0 * rIn, halfH, s0 * rIn,
                    c1 * rIn, halfH, s1 * rIn, c1 * rIn, -halfH, s1 * rIn,
                    -c0, 0, -s0, topCol, botCol, botCol, topCol, alpha, FULLBRIGHT);
        }
    }

    /** İç ve dış kenarı farklı alfa ile yumuşak sönümlenen yatay halka. */
    private static void flatRingFade(VertexConsumer vc, MatrixStack.Entry entry,
                                     float rIn, float rOut, float y, int segs,
                                     int inCol, int outCol, int inAlpha, int outAlpha) {
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2 * i / segs);
            float a1 = (float) (Math.PI * 2 * (i + 1) / segs);
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            doubleGradQuadAlpha(vc, entry,
                    c0 * rIn, y, s0 * rIn, c0 * rOut, y, s0 * rOut,
                    c1 * rOut, y, s1 * rOut, c1 * rIn, y, s1 * rIn,
                    0, -1, 0, inCol, outCol, outCol, inCol, inAlpha, outAlpha, outAlpha, inAlpha, FULLBRIGHT);
        }
    }

    /** İnce yatay halka. */
    private static void flatRing(VertexConsumer vc, MatrixStack.Entry entry,
                                 float rIn, float rOut, float y, int segs,
                                 int inCol, int outCol, int alpha) {
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2 * i / segs);
            float a1 = (float) (Math.PI * 2 * (i + 1) / segs);
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            doubleGradQuad(vc, entry,
                    c0 * rIn, y, s0 * rIn, c0 * rOut, y, s0 * rOut,
                    c1 * rOut, y, s1 * rOut, c1 * rIn, y, s1 * rIn,
                    0, -1, 0, inCol, outCol, outCol, inCol, alpha, FULLBRIGHT);
        }
    }

    /** Yatay düzlemde ince parlak çizgi şerit. */
    private static void flatLine(VertexConsumer vc, MatrixStack.Entry entry,
                                 float x0, float y, float z0, float x1, float y2, float z1,
                                 float halfW, int rgb, int alpha) {
        float dx = x1 - x0, dz = z1 - z0;
        float len = (float) Math.hypot(dx, dz);
        if (len < 1e-4f) return;
        float nx = -dz / len * halfW, nz = dx / len * halfW;
        doubleQuad(vc, entry,
                x0 - nx, y, z0 - nz, x0 + nx, y, z0 + nz,
                x1 + nx, y2, z1 + nz, x1 - nx, y2, z1 - nz,
                0, -1, 0, rgb, alpha, FULLBRIGHT);
    }

    private static void doubleQuad(VertexConsumer vc, MatrixStack.Entry entry,
                                   float x0, float y0, float z0, float x1, float y1, float z1,
                                   float x2, float y2, float z2, float x3, float y3, float z3,
                                   float nx, float ny, float nz, int rgb, int a, int light) {
        doubleGradQuad(vc, entry, x0, y0, z0, x1, y1, z1, x2, y2, z2, x3, y3, z3, nx, ny, nz, rgb, rgb, rgb, rgb, a, light);
    }

    private static void doubleGradQuadAlpha(VertexConsumer vc, MatrixStack.Entry entry,
                                            float x0, float y0, float z0, float x1, float y1, float z1,
                                            float x2, float y2, float z2, float x3, float y3, float z3,
                                            float nx, float ny, float nz,
                                            int c0, int c1, int c2, int c3,
                                            int a0, int a1, int a2, int a3, int light) {
        vtx(vc, entry, x0, y0, z0, c0, a0, light, nx, ny, nz);
        vtx(vc, entry, x1, y1, z1, c1, a1, light, nx, ny, nz);
        vtx(vc, entry, x2, y2, z2, c2, a2, light, nx, ny, nz);
        vtx(vc, entry, x3, y3, z3, c3, a3, light, nx, ny, nz);
        vtx(vc, entry, x3, y3, z3, c3, a3, light, -nx, -ny, -nz);
        vtx(vc, entry, x2, y2, z2, c2, a2, light, -nx, -ny, -nz);
        vtx(vc, entry, x1, y1, z1, c1, a1, light, -nx, -ny, -nz);
        vtx(vc, entry, x0, y0, z0, c0, a0, light, -nx, -ny, -nz);
    }

    private static void doubleGradQuad(VertexConsumer vc, MatrixStack.Entry entry,
                                       float x0, float y0, float z0, float x1, float y1, float z1,
                                       float x2, float y2, float z2, float x3, float y3, float z3,
                                       float nx, float ny, float nz,
                                       int c0, int c1, int c2, int c3, int a, int light) {
        gradQuad(vc, entry, x0, y0, z0, x1, y1, z1, x2, y2, z2, x3, y3, z3, nx, ny, nz, c0, c1, c2, c3, a, light);
        gradQuad(vc, entry, x3, y3, z3, x2, y2, z2, x1, y1, z1, x0, y0, z0, -nx, -ny, -nz, c3, c2, c1, c0, a, light);
    }

    private static void quad(VertexConsumer vc, MatrixStack.Entry entry,
                             float x0, float y0, float z0, float x1, float y1, float z1,
                             float x2, float y2, float z2, float x3, float y3, float z3,
                             float nx, float ny, float nz, int rgb, int a, int light) {
        gradQuad(vc, entry, x0, y0, z0, x1, y1, z1, x2, y2, z2, x3, y3, z3, nx, ny, nz, rgb, rgb, rgb, rgb, a, light);
    }

    private static void gradQuad(VertexConsumer vc, MatrixStack.Entry entry,
                                 float x0, float y0, float z0, float x1, float y1, float z1,
                                 float x2, float y2, float z2, float x3, float y3, float z3,
                                 float nx, float ny, float nz,
                                 int c0, int c1, int c2, int c3, int a, int light) {
        vtx(vc, entry, x0, y0, z0, c0, a, light, nx, ny, nz);
        vtx(vc, entry, x1, y1, z1, c1, a, light, nx, ny, nz);
        vtx(vc, entry, x2, y2, z2, c2, a, light, nx, ny, nz);
        vtx(vc, entry, x3, y3, z3, c3, a, light, nx, ny, nz);
    }

    private static void vtx(VertexConsumer vc, MatrixStack.Entry entry,
                            float x, float y, float z, int rgb, int a, int light,
                            float nx, float ny, float nz) {
        int r = (rgb >> 16) & 0xFF, g = (rgb >> 8) & 0xFF, b = rgb & 0xFF;
        vc.vertex(entry, x, y, z).color(r, g, b, a).texture(0.5f, 0.5f)
                .overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, nx, ny, nz);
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
