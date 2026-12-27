/*
 * Copyright (C) 2018 The Android Open Source Project
 * Copyright (C) 2023 The LineageOS Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License
 */

package com.android.dialer.main.impl.bottomnav;

import android.content.Context;
import android.content.res.ColorStateList;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.graphics.Typeface;
import android.view.View;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;
import androidx.annotation.Px;
import androidx.annotation.StringRes;

import com.android.dialer.R;
import com.android.dialer.common.Assert;
import com.android.dialer.util.DialerUtils;


/** Navigation item in a bottom nav. */
final class BottomNavItem extends LinearLayout {

  private ImageView image;
  private TextView text;
  private TextView notificationBadge;
  private @DrawableRes int drawableRes;
  private @DrawableRes int drawableResSelected;

  public BottomNavItem(Context context, @Nullable AttributeSet attrs) {
    super(context, attrs);
  }

  @Override
  protected void onFinishInflate() {
    super.onFinishInflate();
    image = findViewById(R.id.bottom_nav_item_image);
    text = findViewById(R.id.bottom_nav_item_text);
    notificationBadge = findViewById(R.id.notification_badge);
  }

  @Override
  public void setSelected(boolean selected) {
    boolean wasSelected = isSelected();
    super.setSelected(selected);
    int selectedColor = resolveThemeColor("colorOnPrimary",
        DialerUtils.resolveColor(getContext(), android.R.attr.textColorPrimary));
    int unselectedColor = resolveThemeColor("colorOnSurfaceVariant",
        DialerUtils.resolveColor(getContext(), android.R.attr.textColorSecondary));
    int colorId = selected ? selectedColor : unselectedColor;
    image.setImageResource(selected ? drawableResSelected : drawableRes);
    image.setImageTintList(ColorStateList.valueOf(colorId));
    text.setTextColor(colorId);
    text.setTypeface(Typeface.create("sans-serif",
        selected ? Typeface.BOLD : Typeface.NORMAL));

    text.animate().cancel();
    if (selected) {
      text.setVisibility(View.VISIBLE);
      if (!wasSelected) {
        float offset = 6f * getResources().getDisplayMetrics().density;
        text.setAlpha(0f);
        text.setTranslationX(offset);
        text.animate()
            .alpha(1f)
            .translationX(0f)
            .setDuration(240L)
            .setInterpolator(new PathInterpolator(0.2f, 0f, 0f, 1f))
            .start();
      } else {
        text.setAlpha(1f);
        text.setTranslationX(0f);
      }
    } else {
      text.setVisibility(View.GONE);
      text.setAlpha(1f);
      text.setTranslationX(0f);
    }
  }

  int getExpandedWidth() {
    float density = getResources().getDisplayMetrics().density;
    float textWidth = text == null || text.getText() == null ? 0f
        : text.getPaint().measureText(text.getText().toString());
    return (int) Math.ceil((24f + 8f + 16f * 2f) * density + textWidth);
  }

  private int resolveThemeColor(String name, int fallback) {
    int attr = getResources().getIdentifier(name, "attr", getContext().getPackageName());
    if (attr == 0) attr = getResources().getIdentifier(name, "attr", "com.android.dialer");
    if (attr != 0) {
      TypedValue value = new TypedValue();
      if (getContext().getTheme().resolveAttribute(attr, value, true)) {
        if (value.type >= TypedValue.TYPE_FIRST_COLOR_INT
            && value.type <= TypedValue.TYPE_LAST_COLOR_INT) {
          return value.data;
        }
        if (value.resourceId != 0) return getContext().getColor(value.resourceId);
      }
    }
    return fallback;
  }

  void setup(@StringRes int stringRes, @DrawableRes int drawableRes,
             @DrawableRes int drawableResSelected) {
    this.drawableRes = drawableRes;
    this.drawableResSelected = drawableResSelected;
    text.setText(stringRes);
    setContentDescription(getContext().getString(stringRes));
    image.setImageResource(drawableRes);
  }

  void setNotificationCount(int count) {
    Assert.checkArgument(count >= 0, "Invalid count: " + count);
    if (count == 0) {
      notificationBadge.setVisibility(View.INVISIBLE);
    } else {
      String countString = String.format(Integer.toString(count));

      if (count > 9) {
        countString = getContext().getString(R.string.bottom_nav_count_9_plus);
      }
      notificationBadge.setVisibility(View.VISIBLE);
      notificationBadge.setText(countString);

      @Px int margin;
      if (countString.length() == 1) {
        margin = getContext().getResources().getDimensionPixelSize(R.dimen.badge_margin_length_1);
      } else if (countString.length() == 2) {
        margin = getContext().getResources().getDimensionPixelSize(R.dimen.badge_margin_length_2);
      } else {
        margin = getContext().getResources().getDimensionPixelSize(R.dimen.badge_margin_length_3);
      }

      FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) image.getLayoutParams();
      params.setMarginStart(margin);
      params.setMarginEnd(margin);
      image.setLayoutParams(params);
    }
  }

}
