package dev.hypen;

import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWImage;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

public final class WindowIcon {
    public static void apply(MinecraftClient c) {
        // macOS pencere simgesini desteklemiyor
        if (GLFW.glfwGetPlatform() == GLFW.GLFW_PLATFORM_COCOA) return;
        int[] sizes = {16, 32, 48, 128, 256};
        List<ByteBuffer> pixelsToFree = new ArrayList<>();
        try (MemoryStack stack = MemoryStack.stackPush(); GLFWImage.Buffer icons = GLFWImage.malloc(sizes.length)) {
            for (int i = 0; i < sizes.length; i++) {
                try (InputStream in = WindowIcon.class.getResourceAsStream("/assets/hypen/icon_" + sizes[i] + ".png")) {
                    byte[] png = in.readAllBytes();
                    ByteBuffer data = MemoryUtil.memAlloc(png.length).put(png).flip();
                    IntBuffer w = stack.mallocInt(1), h = stack.mallocInt(1), ch = stack.mallocInt(1);
                    ByteBuffer pixels = STBImage.stbi_load_from_memory(data, w, h, ch, 4);
                    MemoryUtil.memFree(data);
                    if (pixels == null) throw new IllegalStateException(STBImage.stbi_failure_reason());
                    pixelsToFree.add(pixels);
                    icons.position(i).width(w.get(0)).height(h.get(0)).pixels(pixels);
                }
            }
            GLFW.glfwSetWindowIcon(c.getWindow().getHandle(), icons.position(0));
        } catch (Exception e) {
            System.err.println("[Hypen] Simge yüklenemedi: " + e);
        } finally {
            pixelsToFree.forEach(STBImage::stbi_image_free);
        }
    }
}
