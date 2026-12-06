package com.dzleague.app.util;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.dzleague.app.R;
import com.dzleague.app.model.Team;

public final class UiUtils {

    private UiUtils() {}

    public static int dp(Context context, float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    /** Fait clignoter doucement une vue (point "en direct"). Une seule animation par vue. */
    public static void pulse(View view) {
        if (view == null || view.getTag(R.id.tag_pulse) != null) return;
        ObjectAnimator animator = ObjectAnimator.ofFloat(view, "alpha", 1f, 0.2f);
        animator.setDuration(900);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setRepeatMode(ValueAnimator.REVERSE);
        view.setTag(R.id.tag_pulse, animator);
        view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) { animator.start(); }
            @Override public void onViewDetachedFromWindow(View v) { animator.cancel(); }
        });
        if (view.isAttachedToWindow()) animator.start();
    }

    /** Écusson : cercle aux couleurs de l'équipe + initiales. */
    public static void applyCrest(TextView view, Team team) {
        if (team == null) {
            applyCrest(view, "?", ContextCompat.getColor(view.getContext(), R.color.on_surface_variant));
            return;
        }
        applyCrest(view, team.shortName, team.color == 0 ? Color.WHITE : team.color);
    }

    public static void applyCrest(TextView view, String text, int color) {
        Context context = view.getContext();
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(ContextCompat.getColor(context, R.color.surface_container_highest));
        circle.setStroke(dp(context, 1.5f), (color & 0x00FFFFFF) | 0x80000000);
        view.setBackground(circle);
        view.setText(text);
        view.setTextColor(color);
    }

    /** Affiche une image locale (logo / photo) si possible ; renvoie false sinon. */
    public static boolean showImage(ImageView view, String uri) {
        if (uri == null || uri.isEmpty()) {
            view.setVisibility(View.GONE);
            return false;
        }
        try {
            view.setImageURI(Uri.parse(uri));
            boolean ok = view.getDrawable() != null;
            if (ok && view.getClipToOutline() == false) {
                GradientDrawable oval = new GradientDrawable();
                oval.setShape(GradientDrawable.OVAL);
                view.setBackground(oval);
                view.setClipToOutline(true);
            }
            view.setVisibility(ok ? View.VISIBLE : View.GONE);
            return ok;
        } catch (Exception e) {
            view.setVisibility(View.GONE);
            return false;
        }
    }
}
