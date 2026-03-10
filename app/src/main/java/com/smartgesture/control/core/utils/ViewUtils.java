package com.smartgesture.control.core.utils;

import android.content.Context;
import android.util.TypedValue;

/**
 * Reusable view/layout utilities.
 */
public final class ViewUtils {

    private ViewUtils() {
    }

    public static float dpToPx(Context context, float dp) {
        if (context == null) return dp;
        return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp,
                context.getResources().getDisplayMetrics()
        );
    }
}
