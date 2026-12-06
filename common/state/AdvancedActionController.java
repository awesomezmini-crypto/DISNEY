package org.astemir.api.common.state;

public class AdvancedActionController<T extends IActionListener> extends ActionController<T> {
   public AdvancedActionController(T owner, String name, Action... actions) {
      this(owner, name, 0, actions);
   }

   public AdvancedActionController(T owner, String name, int delay, Action... actions) {
      super(owner, name, delay, actions);
   }

   public void playAction(Action action) {
      this.playAction(action, 0);
   }

   public void playAction(Action action, int ownDelay) {
      if (!this.is(action) || action.isCanOverrideSelf()) {
         if (!this.getLevel().f_46443_) {
            if (action.getLength() > 0) {
               this.setActionWithoutSync(action, action.getLength() + this.getDelay() + ownDelay);
            } else {
               this.setActionWithoutSync(action, -1);
            }

            this.sendUpdatePacket();
         }

         this.getOwner().onActionBegin(this, action);
      }

   }

   /** @deprecated */
   @Deprecated
   public void setAction(Action action, int ticks) {
      if (!this.is(this.getActionState()) || this.getActionState().isCanOverrideSelf()) {
         if (!this.getLevel().f_46443_) {
            if (ticks > 0) {
               this.setActionWithoutSync(action, ticks + this.getDelay());
            } else {
               this.setActionWithoutSync(action, -1);
            }

            this.sendUpdatePacket();
         }

         this.getOwner().onActionBegin(this, action);
      }

   }

   public void update() {
      Action previous = this.getActionState();
      if (!this.isNoAction()) {
         if (this.getTicks() > 0) {
            this.getOwner().onActionTick(this, this.getActionState(), this.getTicks());
            if (!this.getLevel().f_46443_) {
               this.sendUpdatePacket();
               this.setTick(this.getTicks() - 1);
            }
         } else if (this.getTicks() != -1) {
            this.getOwner().onActionEnd(this, this.getActionState());
            if (!this.getLevel().f_46443_ && this.is(previous) && this.getTicks() != -1) {
               this.playAction(NO_ACTION);
            }
         }
      }

   }
}
