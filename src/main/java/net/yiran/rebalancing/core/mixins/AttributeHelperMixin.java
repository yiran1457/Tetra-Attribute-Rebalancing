package net.yiran.rebalancing.core.mixins;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import se.mickelus.tetra.properties.AttributeHelper;

import java.util.Collection;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static net.yiran.rebalancing.MyAttributeHelper.INSTANCE;


@Mixin(AttributeHelper.class)
public class AttributeHelperMixin {
    @Inject(method = "collapse", at = @At("HEAD"), cancellable = true)
    private static void reCollapse(Collection<AttributeModifier> modifiers, CallbackInfoReturnable<Collection<AttributeModifier>> cir) {
        cir.setReturnValue(Stream.of(
                        Optional.of(INSTANCE.getAdditionAmount(modifiers))
                                .filter(amount -> amount != 0)
                                .map(amount -> new AttributeModifier(ResourceLocation.fromNamespaceAndPath("tetra", "stats/addition"), amount, AttributeModifier.Operation.ADD_VALUE)),
                        Optional.of(INSTANCE.getMultiplyBaseAmount(modifiers))
                                .filter(amount -> amount != 0)
                                .map(amount -> new AttributeModifier(ResourceLocation.fromNamespaceAndPath("tetra", "stats/multiply/base"), amount, AttributeModifier.Operation.ADD_MULTIPLIED_BASE)),
                        Optional.of(INSTANCE.getMultiplyTotalAmount(modifiers))
                                .map(amount -> amount - 1)
                                .filter(amount -> amount != 0)
                                .map(amount -> new AttributeModifier(ResourceLocation.fromNamespaceAndPath("tetra", "stats/multiply/total"), amount, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList())
        );
    }


    @Inject(method = "getAdditionAmount", at = @At("HEAD"), cancellable = true)
    private static void reGetAdditionAmount(Collection<AttributeModifier> modifiers, CallbackInfoReturnable<Double> cir) {
        cir.setReturnValue(INSTANCE.getAdditionAmount(modifiers));
    }

    @Inject(method = "getMultiplyAmount", at = @At("HEAD"), cancellable = true)
    private static void reGetMultiplyAmount(Collection<AttributeModifier> modifiers, CallbackInfoReturnable<Double> cir) {
        cir.setReturnValue((1 + INSTANCE.getMultiplyBaseAmount(modifiers)) * INSTANCE.getMultiplyTotalAmount(modifiers));
    }

    @Inject(method = "round(Lnet/minecraft/core/Holder;Lnet/minecraft/world/entity/ai/attributes/AttributeModifier;)Lnet/minecraft/world/entity/ai/attributes/AttributeModifier;", at = @At("HEAD"), cancellable = true)
    private static void multiplier(Holder<Attribute> attribute, AttributeModifier mod, CallbackInfoReturnable<AttributeModifier> cir) {
        cir.setReturnValue(new AttributeModifier(mod.id(), Math.round(mod.amount() * 1000) / 1000.0, mod.operation()));
    }

}
