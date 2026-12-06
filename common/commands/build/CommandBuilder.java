package org.astemir.api.common.commands.build;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.LinkedList;
import java.util.function.Predicate;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public class CommandBuilder {
   private String command;
   private Predicate<CommandSourceStack> permission = (p) -> true;
   private LinkedList<CommandVariant> branches = new LinkedList();

   public CommandBuilder(String command) {
      this.command = command;
   }

   public CommandBuilder variants(CommandVariant... branches) {
      for(CommandVariant branch : branches) {
         this.branches.add(branch);
      }

      return this;
   }

   public CommandBuilder permission(Predicate<CommandSourceStack> permission) {
      this.permission = permission;
      return this;
   }

   public LiteralArgumentBuilder build() {
      ArgumentBuilder res = Commands.m_82127_(this.command).requires(this.permission);

      for(CommandVariant branch : this.branches) {
         res = res.then(branch.build());
      }

      return (LiteralArgumentBuilder)res;
   }

   public void addVariant(CommandVariant branch) {
      this.branches.add(branch);
   }
}
