package dev.hypen.mixin;

import net.minecraft.client.option.SimpleOption;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SimpleOption.class)
public interface OptionAccessor<T> {
    @Accessor("value")
    void hypen$setRaw(T value);
}
