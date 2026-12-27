package dev.hypen.mixin;

import dev.hypen.Anim;
import dev.hypen.Modules;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.MessageIndicator;
import net.minecraft.network.message.MessageSignatureData;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatHud.class)
public class ChatMixin {
    private static final String RENDER = "render(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/font/TextRenderer;IIIZZ)V";

    @Inject(method = "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V", at = @At("HEAD"))
    private void hypen$message(Text message, MessageSignatureData signature, MessageIndicator indicator, CallbackInfo ci) {
        Anim.newMessage();
    }

    @ModifyVariable(method = "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V", at = @At("HEAD"), argsOnly = true)
    private Text hypen$timestamp(Text message) {
        if (!Modules.on("timestamps")) return message;
        String time = java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
        return Text.empty().append(Text.literal("[" + time + "] ").formatted(Formatting.GRAY)).append(message);
    }

    @Inject(method = RENDER, at = @At("HEAD"))
    private void hypen$push(DrawContext ctx, TextRenderer text, int tick, int mouseX, int mouseY, boolean a, boolean b, CallbackInfo ci) {
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(0f, Anim.chatOffset());
    }

    @Inject(method = RENDER, at = @At("RETURN"))
    private void hypen$pop(DrawContext ctx, TextRenderer text, int tick, int mouseX, int mouseY, boolean a, boolean b, CallbackInfo ci) {
        ctx.getMatrices().popMatrix();
    }
}
