package org.astemir.api.common.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;
import org.astemir.api.common.animation.IAnimated;
import org.astemir.api.common.animation.ISARendered;
import org.astemir.api.common.state.ActionController;
import org.astemir.api.common.state.ActionStateMachine;
import org.astemir.api.common.state.IActionListener;

public abstract class SAEntityHorse extends AbstractHorse implements IAnimated, IActionListener, IEventEntity, ISARendered {
   private ActionStateMachine actionStateMachine = new ActionStateMachine();

   protected SAEntityHorse(EntityType<? extends AbstractHorse> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public void m_7380_(CompoundTag p_21484_) {
      super.m_7380_(p_21484_);
      this.actionStateMachine.write(p_21484_);
   }

   public void m_7378_(CompoundTag p_21450_) {
      super.m_7378_(p_21450_);
      this.actionStateMachine.read(p_21450_);
   }

   public void m_8107_() {
      super.m_8107_();

      for(ActionController controller : this.actionStateMachine.getControllers()) {
         controller.update();
      }

   }

   public long getTicks() {
      return (long)this.f_19797_;
   }

   public Packet<?> m_5654_() {
      return NetworkHooks.getEntitySpawningPacket(this);
   }

   public ActionStateMachine getActionStateMachine() {
      return this.actionStateMachine;
   }
}
