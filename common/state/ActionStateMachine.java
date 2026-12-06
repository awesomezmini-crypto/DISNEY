package org.astemir.api.common.state;

import java.util.LinkedList;
import net.minecraft.nbt.CompoundTag;

public class ActionStateMachine {
   private LinkedList<ActionController> controllers = new LinkedList();

   public int getIdByName(String name) {
      for(int i = 0; i < this.controllers.size(); ++i) {
         if (name.equals(((ActionController)this.controllers.get(i)).getName())) {
            return i;
         }
      }

      return 0;
   }

   public void update() {
      for(ActionController controller : this.controllers) {
         controller.update();
      }

   }

   public void addController(ActionController controller) {
      this.controllers.add(controller);
   }

   public LinkedList<ActionController> getControllers() {
      return this.controllers;
   }

   public void read(CompoundTag tag) {
      CompoundTag actionMachineTag = tag.m_128469_("ActionMachine");

      for(ActionController controller : this.controllers) {
         if (actionMachineTag.m_128441_(controller.getName())) {
            CompoundTag controllerTag = actionMachineTag.m_128469_(controller.getName());
            if (!controllerTag.m_128456_()) {
               Action action = controller.getActionByName(controllerTag.m_128461_("Action"));
               int ticks = controllerTag.m_128451_("Ticks");
               controller.playAction(action, ticks);
            }
         }
      }

   }

   public void write(CompoundTag tag) {
      CompoundTag actionMachineTag = new CompoundTag();

      for(ActionController controller : this.controllers) {
         if (!controller.isNoAction()) {
            CompoundTag controllerTag = new CompoundTag();
            controllerTag.m_128359_("Action", controller.getActionState().getName());
            controllerTag.m_128405_("Ticks", controller.getTicks());
            actionMachineTag.m_128365_(controller.getName(), controllerTag);
         }
      }

      tag.m_128365_("ActionMachine", actionMachineTag);
   }
}
