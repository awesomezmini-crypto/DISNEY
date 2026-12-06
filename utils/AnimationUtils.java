package org.astemir.api.utils;

import java.util.List;
import net.minecraft.util.Mth;
import org.astemir.api.client.animation.AnimationFrame;
import org.astemir.api.math.Vector3;

public class AnimationUtils {
   public static float length(AnimationFrame[] points) {
      return points != null && points.length > 0 ? points[points.length - 1].getPosition() : 0.0F;
   }

   public static float length(List<AnimationFrame> points) {
      return points != null && points.size() > 0 ? ((AnimationFrame)points.get(points.size() - 1)).getPosition() : 0.0F;
   }

   public static float flip(float x) {
      return 1.0F - x;
   }

   public static float easingIn(float f) {
      return f * f;
   }

   public static float easingOut(float f) {
      float square = flip(f) * flip(f);
      return flip(square);
   }

   public static float easingInOut(float f) {
      return MathUtils.lerp(easingIn(f), easingOut(f), f);
   }

   public static float spike(float f) {
      return (double)f < (double)0.5F ? easingIn(f / 0.5F) : easingIn(flip(f) / 0.5F);
   }

   public static int getCurrentIndex(AnimationFrame[] frames, float time) {
      for(int i = 0; i < frames.length; ++i) {
         AnimationFrame frame = frames[i];
         if (time <= frame.getPosition()) {
            return i;
         }
      }

      return frames.length - 1;
   }

   public static int getNextIndex(AnimationFrame[] frames, float time) {
      int cur = getCurrentIndex(frames, time);
      return cur + 1 > frames.length - 1 ? 0 : cur + 1;
   }

   public static Vector3 interpolatePointsCatmullRom(AnimationFrame[] frames, float position) {
      if (frames.length == 1 && position == 0.0F) {
         return interpolatePoints(frames, position);
      } else {
         float value = 1.0F;
         int i = Math.max(0, Mth.m_14049_(0, frames.length, (p_232315_) -> position <= frames[p_232315_].getPosition()) - 1);
         int j = Math.min(frames.length - 1, i + 1);
         AnimationFrame keyframe = frames[i];
         AnimationFrame keyframe1 = frames[j];
         float f1 = position - keyframe.getPosition();
         float f2 = Mth.m_14036_(f1 / (keyframe1.getPosition() - keyframe.getPosition()), 0.0F, 1.0F);
         Vector3 previousValue = frames[Math.max(0, i - 1)].getValue();
         Vector3 currentValue = frames[i].getValue();
         Vector3 nextValue = frames[j].getValue();
         Vector3 nextNextValue = frames[Math.min(frames.length - 1, j + 1)].getValue();
         return new Vector3(MathUtils.catmullrom(previousValue.x, currentValue.x, nextValue.x, nextNextValue.x, f2) * value, MathUtils.catmullrom(previousValue.y, currentValue.y, nextValue.y, nextNextValue.y, f2) * value, MathUtils.catmullrom(previousValue.z, currentValue.z, nextValue.z, nextNextValue.z, f2) * value);
      }
   }

   public static Vector3 interpolatePoints(AnimationFrame[] points, float position) {
      float delta = 0.0F;
      if (points.length == 0) {
         return Vector3.zero();
      } else if (points.length == 1) {
         return points[0].getValue();
      } else {
         double firstPos = (double)points[0].getPosition();
         double secondPos = (double)points[points.length - 1].getPosition();
         Vector3 firstValue = points[0].getValue();
         Vector3 secondValue = points[points.length - 1].getValue();
         if ((double)position < firstPos) {
            float c = (float)((double)delta * (firstPos - (double)position));
            return firstValue.add((new Vector3(c, c, c)).mul(-1.0F));
         } else if ((double)position > secondPos) {
            float c = (float)((double)delta * ((double)position - secondPos));
            return secondValue.add(new Vector3(c, c, c));
         } else {
            for(int i = 1; i < points.length; ++i) {
               AnimationFrame point = points[i];
               if (point.getPosition() >= position) {
                  float num1 = (float)(((double)position - firstPos) / ((double)point.getPosition() - firstPos));
                  float num2 = num1 * num1;
                  float num3 = num2 * num1;
                  Vector3 num4 = firstValue.mul(2.0F * num3 - 3.0F * num2 + 1.0F);
                  float num5 = (float)((double)num3 - (double)2.0F * (double)num2 + (double)num1) * delta;
                  Vector3 num6 = point.getValue().mul(3.0F * num2 - 2.0F * num3);
                  Vector3 num7 = num4.add(new Vector3(num5, num5, num5));
                  Vector3 num8 = num7.add(num6);
                  float num9 = (num3 - num2) * delta;
                  return num8.add(new Vector3(num9, num9, num9));
               }

               firstPos = (double)point.getPosition();
               firstValue = point.getValue();
            }

            return Vector3.zero();
         }
      }
   }
}
