package org.astemir.api.common.commands.build;

import com.mojang.brigadier.builder.ArgumentBuilder;
import net.minecraft.commands.Commands;

public class CommandPart {
   private String argumentName;

   public CommandPart(String argumentName) {
      this.argumentName = argumentName;
   }

   public ArgumentBuilder build() {
      return Commands.m_82127_(this.getArgumentName());
   }

   public String getArgumentName() {
      return this.argumentName;
   }

   public static CommandPart create(String name) {
      return new CommandPart(name);
   }
}
