package org.astemir.api.common.gfx;

import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.server.level.ServerPlayer;
import org.astemir.api.network.messages.ClientMessagePlayerEffect;
import org.astemir.api.utils.NetworkUtils;

public class PlayerGFXEffectManager {
   public static final PlayerGFXEffectManager INSTANCE = new PlayerGFXEffectManager();
   private CopyOnWriteArrayList<GFXEffect> effects = new CopyOnWriteArrayList();

   public static void addGFXEffect(ServerPlayer player, GFXEffect effect, boolean replace) {
      NetworkUtils.sendToPlayer(player, new ClientMessagePlayerEffect(effect, replace));
   }

   public void update() {
      for(GFXEffect effect : this.effects) {
         if (effect.isRemoved()) {
            this.effects.remove(effect);
         } else {
            effect.update();
         }
      }

   }

   public void addGFXEffect(GFXEffect effect, boolean replace) {
      if (replace) {
         for(GFXEffect gfxEffect : this.effects) {
            if (gfxEffect.getEffectType() == effect.getEffectType()) {
               this.effects.remove(gfxEffect);
            }
         }
      }

      this.effects.add(effect);
   }

   public static PlayerGFXEffectManager getInstance() {
      return INSTANCE;
   }

   public CopyOnWriteArrayList<GFXEffect> getEffects() {
      return this.effects;
   }
}
