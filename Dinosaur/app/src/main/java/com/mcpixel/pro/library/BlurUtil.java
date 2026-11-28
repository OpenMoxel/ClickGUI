package com.mcpixel.pro.library;

import android.content.Context;
import android.renderscript.Allocation;
import android.renderscript.Element;
import android.renderscript.RenderScript;
import android.renderscript.ScriptIntrinsicBlur;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.view.View;
/*
By:SuMuCheng
 */
public final class BlurUtil {

  private BlurUtil() {
  }

  public static BitmapDrawable Blur(Context context,View view1,int radius) {
      if (context == null || view1 == null) {
          return null;
      }
      try {
          final View view = (View)view1;
          final RenderScript renderScript = RenderScript.create(context);
          view.setDrawingCacheEnabled(true);
          view.buildDrawingCache();
          final Bitmap origin = view.getDrawingCache();
          if (origin == null) {
              view.setDrawingCacheEnabled(false);
              return null;
          }
          Allocation input = Allocation.createFromBitmap(renderScript, origin);
          Allocation output = Allocation.createTyped(renderScript, input.getType());
          ScriptIntrinsicBlur blur = ScriptIntrinsicBlur.create(renderScript, Element.U8_4(renderScript));
          blur.setRadius(radius);
          blur.setInput(input);
          blur.forEach(output);
          output.copyTo(origin);
          Bitmap bitmap = Bitmap.createBitmap(origin);
          view.setDrawingCacheEnabled(false);
          return new BitmapDrawable(context.getResources(), bitmap);
      } catch (Exception e) {
          // RenderScript API31+ deprecated, safe fallback
          return null;
      }
  }

}
