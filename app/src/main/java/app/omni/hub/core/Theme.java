package app.omni.hub.core;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.widget.TextView;

public final class Theme {
    private Theme() {}
    public static final int BG = 0xff0b101b, SURFACE = 0xff141e30, BORDER = 0xff27364b,
        TEXT = 0xfff0f5ff, MUTED = 0xff96a9c5, BLUE = 0xff78b9ff, DARK_BLUE = 0xff183456;
    public static int dp(Context c, float n) {
        return Math.round(n * c.getResources().getDisplayMetrics().density);
    }
    public static GradientDrawable bg(Context c, int color, float radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(c,radius)); return d;
    }
    public static GradientDrawable card(Context c, int color, float radius) {
        GradientDrawable d = bg(c,color,radius);
        d.setStroke(dp(c,1),BORDER); return d;
    }
    public static GradientDrawable gradient(Context c, int start, int end, float radius) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{start,end});
        d.setCornerRadius(dp(c,radius)); d.setStroke(dp(c,1),BORDER); return d;
    }
    public static RippleDrawable ripple(Context c, GradientDrawable drawable) {
        return new RippleDrawable(ColorStateList.valueOf(0x3378b9ff), drawable, null);
    }
    public static TextView text(Context c, String s, float size, int color, boolean bold) {
        TextView t = new TextView(c); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setFontFeatureSettings("kern");
        t.setTypeface(Typeface.create(bold ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
        t.setIncludeFontPadding(false); return t;
    }
}
