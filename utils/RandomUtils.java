package org.astemir.api.utils;

import java.util.List;
import java.util.Random;
import java.util.stream.Stream;
import net.minecraft.util.RandomSource;

public class RandomUtils {
   private static Random RANDOM = new Random();

   public static boolean doWithChance(float chance) {
      return doWithChance(RANDOM, chance);
   }

   public static double random() {
      return Math.random();
   }

   public static int randomInt(int border) {
      return randomInt(RANDOM, border);
   }

   public static int randomInt(int min, int max) {
      return randomInt(RANDOM, min, max);
   }

   public static float randomFloat(float min, float max) {
      return randomFloat(RANDOM, min, max);
   }

   public static boolean doWithChance(Random random, float chance) {
      double num = random.nextDouble() * (double)100.0F;
      return num <= (double)chance;
   }

   public static int randomInt(Random random, int border) {
      return random.nextInt(border);
   }

   public static int randomInt(Random random, int min, int max) {
      return random.nextInt(max - min) + min;
   }

   public static float randomFloat(Random random, float min, float max) {
      return min + random.nextFloat() * (max - min);
   }

   public static boolean doWithChance(RandomSource random, float chance) {
      double num = random.m_188500_() * (double)100.0F;
      return num <= (double)chance;
   }

   public static int randomInt(RandomSource random, int border) {
      return random.m_188503_(border);
   }

   public static int randomInt(RandomSource random, int min, int max) {
      return random.m_188503_(max - min) + min;
   }

   public static float randomFloat(RandomSource random, float min, float max) {
      return min + random.m_188501_() * (max - min);
   }

   public static <T> T randomElement(RandomSource random, T[] array) {
      return (T)array[randomInt(random, array.length)];
   }

   public static <T> T randomElement(RandomSource random, List<T> list) {
      return (T)list.get(randomInt(random, list.size()));
   }

   public static <T> T randomElement(RandomSource random, Stream<T> stream) {
      return (T)randomElement(random, stream.toList());
   }

   public static <T> T randomElement(Random random, T[] array) {
      return (T)array[randomInt(random, array.length)];
   }

   public static <T> T randomElement(Random random, List<T> list) {
      return (T)list.get(randomInt(random, list.size()));
   }

   public static <T> T randomElement(Random random, Stream<T> stream) {
      return (T)randomElement(random, stream.toList());
   }

   public static <T> T randomElement(T[] array) {
      return (T)array[randomInt(RANDOM, array.length)];
   }

   public static <T> T randomElement(List<T> list) {
      return (T)list.get(randomInt(RANDOM, list.size()));
   }

   public static <T> T randomElement(Stream<T> stream) {
      return (T)randomElement(RANDOM, stream.toList());
   }
}
