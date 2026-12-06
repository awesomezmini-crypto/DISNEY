package org.astemir.example.client.render.sharkboat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.astemir.api.client.model.AnimatedAdvancedModel;
import org.astemir.api.client.render.RenderCall;
import org.astemir.api.utils.ResourceUtils;
import org.astemir.example.common.entity.EntityExampleSharkBoat;

public class ModelExampleSharkBoat extends AnimatedAdvancedModel<EntityExampleSharkBoat> {
   public static ResourceLocation TEXTURE = ResourceUtils.loadTexture("skillsapi", "entity/shark_boat.png");
   public static ResourceLocation MODEL = ResourceUtils.loadModel("skillsapi", "entity/shark_boat.geo.json");
   public static ResourceLocation ANIMATIONS = ResourceUtils.loadAnimation("skillsapi", "entity/shark_boat.animation.json");

   public ModelExampleSharkBoat() {
      super(MODEL, ANIMATIONS);
   }

   public void renderModel(PoseStack stack, VertexConsumer vertexConsumer, int packedLightIn, int packedOverlayIn, float red, float green, float blue, float alpha, RenderCall renderCall, boolean resetBuffer) {
      stack.m_85837_((double)0.0F, (double)(-((EntityExampleSharkBoat)this.getModelWrapper().getRenderTarget()).boatInWaterOffset.value(Minecraft.m_91087_().getPartialTick())), (double)0.0F);
      super.renderModel(stack, vertexConsumer, packedLightIn, packedOverlayIn, red, green, blue, alpha, renderCall, resetBuffer);
   }

   public ResourceLocation getTexture(EntityExampleSharkBoat sharkBoat) {
      return TEXTURE;
   }
}
