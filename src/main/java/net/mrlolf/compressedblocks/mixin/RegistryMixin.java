package net.mrlolf.compressedblocks.mixin;

import net.mrlolf.compressedblocks.block.compressedblocks;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Registry.class)
public class RegistryMixin {
    @Inject(method = "register", at = @At("RETURN"))
    private static <T> void onRegisterString(Registry<T> registry, String id, T value, CallbackInfoReturnable<T> cir) {
        compressedblocks.onRegistryRegister(registry, new Identifier(id), value);
    }

    @Inject(method = "register(Lnet/minecraft/util/registry/Registry;Lnet/minecraft/util/Identifier;Ljava/lang/Object;)Ljava/lang/Object;", at = @At("RETURN"))
    private static <T> void onRegisterIdentifier(Registry<T> registry, Identifier id, T value, CallbackInfoReturnable<T> cir) {
        compressedblocks.onRegistryRegister(registry, id, value);
    }
}
