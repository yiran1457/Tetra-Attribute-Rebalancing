package net.yiran.rebalancing;

import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.util.Collection;

public class MyAttributeHelper {
    public static MyAttributeHelper INSTANCE = new MyAttributeHelper();

    public double getAdditionAmount(Collection<AttributeModifier> modifiers) {
        return modifiers.stream()
                .filter(modifier -> modifier.getOperation().equals(AttributeModifier.Operation.ADDITION))
                .mapToDouble(AttributeModifier::getAmount)
                .sum();
    }

    public double getMultiplyBaseAmount(Collection<AttributeModifier> modifiers) {
        return modifiers.stream()
                .filter(modifier -> modifier.getOperation().equals(AttributeModifier.Operation.MULTIPLY_BASE))
                .mapToDouble(AttributeModifier::getAmount)
                .sum();
    }

    public double getMultiplyTotalAmount(Collection<AttributeModifier> modifiers) {
        return modifiers.stream()
                .filter(modifier -> modifier.getOperation().equals(AttributeModifier.Operation.MULTIPLY_TOTAL))
                .mapToDouble(AttributeModifier::getAmount)
                .map((amount) -> amount + 1)
                .reduce(1.0F, (a, b) -> a * b);
    }
}
