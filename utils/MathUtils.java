package org.astemir.api.utils;

import org.astemir.api.math.Vector2;
import org.astemir.api.math.Vector3;

public class MathUtils {
   public static float PI = (float)Math.PI;

   public static float abs(float value) {
      return Math.abs(value);
   }

   public static float rad(float angle) {
      return angle * PI / 180.0F;
   }

   public static float deg(float angle) {
      return angle * 180.0F / PI;
   }

   public static float sqrt(float value) {
      return (float)Math.sqrt((double)value);
   }

   public static float cos(float value) {
      return (float)Math.cos((double)value);
   }

   public static float sin(float value) {
      return (float)Math.sin((double)value);
   }

   public static float atan2(float y, float x) {
      return (float)Math.atan2((double)y, (double)x);
   }

   public static float asin(float a) {
      return (float)Math.asin((double)a);
   }

   public static float lerp(float a, float b, float t) {
      return (1.0F - t) * a + t * b;
   }

   public static float lerpRot(float a, float b, float t) {
      float wrap = rad(wrapDegrees(deg(b) - deg(a)));
      return a + t * wrap;
   }

   public static float floatSafe(float f) {
      return Float.isNaN(f) ? 0.0F : f;
   }

   public static float shortestAngle(float a, float b) {
      return (b - a + 180.0F) % 360.0F - 180.0F;
   }

   public static float wrapRadians(float radians) {
      return rad(wrapDegrees(deg(radians)));
   }

   public static float wrapDegrees(float angle) {
      float f = angle % 360.0F;
      if (f >= 180.0F) {
         f -= 360.0F;
      }

      if (f < -180.0F) {
         f += 360.0F;
      }

      return f;
   }

   public static float clamp(float val, float min, float max) {
      return Math.max(min, Math.min(max, val));
   }

   public static boolean equalsApprox(float a, float b) {
      float diff = Math.abs(b - a);
      float tolerance = 0.001F * b;
      return diff < tolerance;
   }

   public static float catmullrom(float previous, float current, float next, float nextNext, float f) {
      return 0.5F * (2.0F * current + (next - previous) * f + (2.0F * previous - 5.0F * current + 4.0F * next - nextNext) * f * f + (3.0F * current - previous - 3.0F * next + nextNext) * f * f * f);
   }

   public static Vector2 catmullrom(Vector2 previous, Vector2 current, Vector2 next, Vector2 nextNext, float f) {
      return new Vector2(catmullrom(previous.x, current.x, next.x, nextNext.x, f), catmullrom(previous.y, current.y, next.y, nextNext.y, f));
   }

   public static Vector3 catmullrom(Vector3 previous, Vector3 current, Vector3 next, Vector3 nextNext, float f) {
      return new Vector3(catmullrom(previous.x, current.x, next.x, nextNext.x, f), catmullrom(previous.y, current.y, next.y, nextNext.y, f), catmullrom(previous.z, current.z, next.z, nextNext.z, f));
   }

   public static float progressOfTime(float ticks, float value) {
      return ticks % value / value;
   }

   public static float arrange(float oldMin, float oldMax, float newMin, float newMax, float value) {
      float oldRange = oldMax - oldMin;
      float newValue;
      if (oldRange == 0.0F) {
         newValue = newMin;
      } else {
         float newRange = newMax - newMin;
         newValue = (value - oldMin) * newRange / oldRange + newMin;
      }

      return newValue;
   }

   public static double eval(final String str) {
      return ((<undefinedtype>)(new Object() {
         int pos = -1;
         int ch;

         void nextChar() {
            this.ch = ++this.pos < str.length() ? str.charAt(this.pos) : -1;
         }

         boolean eat(int charToEat) {
            while(this.ch == 32) {
               this.nextChar();
            }

            if (this.ch == charToEat) {
               this.nextChar();
               return true;
            } else {
               return false;
            }
         }

         double parse() {
            this.nextChar();
            double x = this.parseExpression();
            return this.pos < str.length() ? (double)0.0F : x;
         }

         double parseExpression() {
            double x = this.parseTerm();

            while(true) {
               while(!this.eat(43)) {
                  if (!this.eat(45)) {
                     return x;
                  }

                  x -= this.parseTerm();
               }

               x += this.parseTerm();
            }
         }

         double parseTerm() {
            double x = this.parseFactor();

            while(true) {
               while(!this.eat(42)) {
                  if (!this.eat(47)) {
                     return x;
                  }

                  x /= this.parseFactor();
               }

               x *= this.parseFactor();
            }
         }

         double parseFactor() {
            if (this.eat(43)) {
               return this.parseFactor();
            } else if (this.eat(45)) {
               return -this.parseFactor();
            } else {
               int startPos = this.pos;
               double x;
               if (this.eat(40)) {
                  x = this.parseExpression();
                  if (!this.eat(41)) {
                     return (double)0.0F;
                  }
               } else {
                  if ((this.ch < 48 || this.ch > 57) && this.ch != 46) {
                     if (this.ch >= 97 && this.ch <= 122) {
                        while(this.ch >= 97 && this.ch <= 122) {
                           this.nextChar();
                        }

                        String func = str.substring(startPos, this.pos);
                        if (this.eat(40)) {
                           x = this.parseExpression();
                           if (!this.eat(41)) {
                              return (double)0.0F;
                           }
                        } else {
                           x = this.parseFactor();
                        }

                        if (func.equals("sqrt")) {
                           x = Math.sqrt(x);
                        } else if (func.equals("sin")) {
                           x = Math.sin(Math.toRadians(x));
                        } else if (func.equals("cos")) {
                           x = Math.cos(Math.toRadians(x));
                        } else if (func.equals("tan")) {
                           x = Math.tan(Math.toRadians(x));
                        }

                        return (double)0.0F;
                     }

                     return (double)0.0F;
                  }

                  while(this.ch >= 48 && this.ch <= 57 || this.ch == 46) {
                     this.nextChar();
                  }

                  x = Double.parseDouble(str.substring(startPos, this.pos));
               }

               if (this.eat(94)) {
                  x = Math.pow(x, this.parseFactor());
               }

               return x;
            }
         }
      })).parse();
   }
}
