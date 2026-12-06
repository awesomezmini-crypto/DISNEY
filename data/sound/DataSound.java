package org.astemir.api.data.sound;

public class DataSound {
   private String path;
   private String subtitle = "";
   private boolean preload = false;

   public DataSound(String path) {
      this.path = path;
   }

   public DataSound subtitle(String subtitle) {
      this.subtitle = subtitle;
      return this;
   }

   public DataSound preload() {
      this.preload = this.preload;
      return this;
   }

   public String getPath() {
      return this.path;
   }

   public String getSubtitle() {
      return this.subtitle;
   }

   public boolean isPreload() {
      return this.preload;
   }
}
