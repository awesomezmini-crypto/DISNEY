package org.astemir.pussinboots.common.effects;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import org.astemir.api.math.Color;

public class MobEffectPanickAttack extends MobEffect {
   protected MobEffectPanickAttack() {
      super(MobEffectCategory.HARMFUL, Color.RED.toRGB());
      this.m_19472_(Attributes.f_22279_, "1107D55E-7CE8-4130-240E-414C1F160890", (double)-0.1F, Operation.MULTIPLY_TOTAL);
   }
}
