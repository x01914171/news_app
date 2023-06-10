package com.hhxplaying.neteasedemo.netease.wuxiaobin.view.indicator.transition;


import android.content.Context;
import android.content.res.Resources;
import android.view.View;
import android.widget.TextView;


public class OnTransitionListener implements Indicator.OnTransitionListener {
    private float selectSize = -1.0F;
    private float unSelectSize = -1.0F;
    private ColorGradient gradient;
    private float dFontFize = -1.0F;
    private boolean isPxSize = false;

    public OnTransitionListener() {
    }

    public OnTransitionListener(float selectSize, float unSelectSize, int selectColor, int unSelectColor) {
        this.setColor(selectColor, unSelectColor);
        this.setSize(selectSize, unSelectSize);
    }

    public final com.shizhefei.view.indicator.transition.OnTransitionTextListener setSize(float selectSize, float unSelectSize) {
        this.isPxSize = false;
        this.selectSize = selectSize;
        this.unSelectSize = unSelectSize;
        this.dFontFize = selectSize - unSelectSize;
        return this;
    }

    public final com.shizhefei.view.indicator.transition.OnTransitionTextListener setValueFromRes(Context context, int selectColorId, int unSelectColorId, int selectSizeId, int unSelectSizeId) {
        this.setColorId(context, selectColorId, unSelectColorId);
        this.setSizeId(context, selectSizeId, unSelectSizeId);
        return this;
    }

    public final com.shizhefei.view.indicator.transition.OnTransitionTextListener setColorId(Context context, int selectColorId, int unSelectColorId) {
        Resources res = context.getResources();
        this.setColor(res.getColor(selectColorId), res.getColor(unSelectColorId));
        return this;
    }

    public final com.shizhefei.view.indicator.transition.OnTransitionTextListener setSizeId(Context context, int selectSizeId, int unSelectSizeId) {
        Resources res = context.getResources();
        this.setSize((float)res.getDimensionPixelSize(selectSizeId), (float)res.getDimensionPixelSize(unSelectSizeId));
        this.isPxSize = true;
        return this;
    }

    public final com.shizhefei.view.indicator.transition.OnTransitionTextListener setColor(int selectColor, int unSelectColor) {
        this.gradient = new ColorGradient(unSelectColor, selectColor, 100);
        return this;
    }

    public TextView getTextView(View tabItemView, int position) {
        return (TextView)tabItemView;
    }

    public void onTransition(View view, int position, float selectPercent) {
        TextView selectTextView = this.getTextView(view, position);
        if (this.gradient != null) {
            selectTextView.setTextColor(this.gradient.getColor((int)(selectPercent * 100.0F)));
        }

        if (this.unSelectSize > 0.0F && this.selectSize > 0.0F) {
            if (this.isPxSize) {
                selectTextView.setTextSize(0, this.unSelectSize + this.dFontFize * selectPercent);
            } else {
                selectTextView.setTextSize(this.unSelectSize + this.dFontFize * selectPercent);
            }
        }

    }
}
