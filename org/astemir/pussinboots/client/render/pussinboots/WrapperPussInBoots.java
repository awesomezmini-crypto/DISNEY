package org.astemir.pussinboots.client.render.pussinboots;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.astemir.api.client.model.AdvancedModel;
import org.astemir.api.client.wrapper.AbstractModelWrapperEntity;
import org.astemir.pussinboots.common.entity.EntityPussInBoots;

public class WrapperPussInBoots extends AbstractModelWrapperEntity<EntityPussInBoots> {
   private final ModelPussInBoots MODEL = new ModelPussInBoots();

   public void m_7695_(PoseStack p_103111_, VertexConsumer p_103112_, int p_103113_, int p_103114_, float p_103115_, float p_103116_, float p_103117_, float p_103118_) {
      super.m_7695_(p_103111_, p_103112_, p_103113_, p_103114_, p_103115_, p_103116_, p_103117_, p_103118_);
   }

   public AdvancedModel<EntityPussInBoots> getModel(EntityPussInBoots death) {
      return this.MODEL;
   }
}
