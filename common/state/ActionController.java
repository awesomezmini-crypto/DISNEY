package org.astemir.api.common.state;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.astemir.api.common.animation.HolderKey;
import org.astemir.api.common.animation.IAnimated;
import org.astemir.api.network.messages.ClientMessageActionController;
import org.astemir.api.utils.NetworkUtils;

public class ActionController<T extends IActionListener> {
   public static final Action NO_ACTION = new Action(-1, "noAction", -1);
   private Action[] actions;
   private Action currentAction;
   private T owner;
   private String name;
   private int actionTick;
   private int delay;

   public ActionController(T owner, String name, Action... actions) {
      this(owner, name, 0, actions);
   }

   public ActionController(T owner, String name, int delay, Action... actions) {
      this.currentAction = NO_ACTION;
      this.actionTick = 0;
      this.delay = 0;
      this.owner = owner;
      this.delay = delay;
      this.name = name;
      this.actions = actions;
      owner.getActionStateMachine().addController(this);
   }

   public void playAction(Action action) {
      this.playAction(action, 0);
   }

   public void playAction(Action action, int ownDelay) {
      if (!this.getLevel().f_46443_ && (!this.is(action) || action.isCanOverrideSelf())) {
         if (action.getLength() > 0) {
            this.setActionWithoutSync(action, action.getLength() + this.delay + ownDelay);
         } else {
            this.setActionWithoutSync(action, -1);
         }

         this.sendUpdatePacket();
         if (action.getAnimation() != null) {
            IActionListener var4 = this.owner;
            if (var4 instanceof IAnimated) {
               IAnimated animated = (IAnimated)var4;
               animated.getAnimationFactory().play(action.getAnimation());
            }
         }

         this.owner.onActionBegin(this, action);
      }

   }

   /** @deprecated */
   @Deprecated
   public void setAction(Action action, int ticks) {
      if (!this.getLevel().f_46443_ && (!this.is(this.currentAction) || this.currentAction.isCanOverrideSelf())) {
         if (ticks > 0) {
            this.setActionWithoutSync(action, ticks + this.delay);
         } else {
            this.setActionWithoutSync(action, -1);
         }

         this.sendUpdatePacket();
         this.owner.onActionBegin(this, action);
      }

   }

   public void setActionWithoutSync(Action action, int ticks) {
      this.currentAction = action;
      this.actionTick = ticks;
   }

   public String getName() {
      return this.name;
   }

   public int getTicks() {
      return this.actionTick;
   }

   public void setTick(int ticks) {
      this.actionTick = ticks;
   }

   public void setNoState() {
      this.playAction(NO_ACTION);
   }

   public boolean isNoAction() {
      return this.getActionState() == NO_ACTION;
   }

   public boolean is(Action state) {
      return this.getActionState() == state;
   }

   public boolean is(Action... states) {
      for(Action state : states) {
         if (this.is(state)) {
            return true;
         }
      }

      return false;
   }

   public void update() {
      if (!this.getLevel().f_46443_) {
         Action previous = this.currentAction;
         if (!this.isNoAction()) {
            if (this.actionTick > 0) {
               this.owner.onActionTick(this, this.currentAction, this.actionTick);
               this.sendUpdatePacket();
               --this.actionTick;
            } else if (this.actionTick != -1) {
               this.owner.onActionEnd(this, this.currentAction);
               if (this.is(previous) && this.actionTick != -1) {
                  this.playAction(NO_ACTION);
               }
            }
         }
      }

   }

   public Level getLevel() {
      if (this.owner instanceof Entity) {
         return ((Entity)this.owner).f_19853_;
      } else {
         return this.owner instanceof BlockEntity ? ((BlockEntity)this.owner).m_58904_() : null;
      }
   }

   public void sendUpdatePacket() {
      if (this.owner instanceof Entity) {
         Entity entity = (Entity)this.owner;
         NetworkUtils.sendToAllPlayers(new ClientMessageActionController(new HolderKey(entity.m_19879_()), this.owner.getActionStateMachine().getIdByName(this.getName()), this.currentAction.getId(), this.actionTick));
      }

      if (this.owner instanceof BlockEntity) {
         BlockEntity blockEntity = (BlockEntity)this.owner;
         BlockPos pos = blockEntity.m_58899_();
         NetworkUtils.sendToAllPlayers(new ClientMessageActionController(new HolderKey(pos), this.owner.getActionStateMachine().getIdByName(this.getName()), this.currentAction.getId(), this.actionTick));
      }

   }

   public void sendUpdatePacket(ServerPlayer player) {
      if (this.owner instanceof Entity) {
         Entity entity = (Entity)this.owner;
         NetworkUtils.sendToPlayer(player, new ClientMessageActionController(new HolderKey(entity.m_19879_()), this.owner.getActionStateMachine().getIdByName(this.getName()), this.currentAction.getId(), this.actionTick));
      }

      if (this.owner instanceof BlockEntity) {
         BlockEntity blockEntity = (BlockEntity)this.owner;
         BlockPos pos = blockEntity.m_58899_();
         NetworkUtils.sendToPlayer(player, new ClientMessageActionController(new HolderKey(pos), this.owner.getActionStateMachine().getIdByName(this.getName()), this.currentAction.getId(), this.actionTick));
      }

   }

   public Action[] getActions() {
      return this.actions;
   }

   public Action getActionByName(String name) {
      for(Action action : this.actions) {
         if (action.getName().equals(name)) {
            return action;
         }
      }

      return NO_ACTION;
   }

   public Action getActionById(int id) {
      if (id == -1) {
         return NO_ACTION;
      } else {
         for(Action action : this.actions) {
            if (action.getId() == id) {
               return action;
            }
         }

         return NO_ACTION;
      }
   }

   public int getDelay() {
      return this.delay;
   }

   public T getOwner() {
      return this.owner;
   }

   public Action getActionState() {
      return this.currentAction;
   }
}
