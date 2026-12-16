package com.dzleague.app.ui.common;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.graphics.Rect;
import android.text.InputType;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.dzleague.app.R;
import com.dzleague.app.util.UiUtils;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Formulaire générique en boîte de dialogue (champs texte, nombre, liste, date/heure, case à cocher).
 * Évite de dupliquer un layout XML par formulaire ; les erreurs sont affichées dans la boîte.
 */
public class FormDialog {

    /** Soumission : appeler {@code dialog.finish(error)} à la fin du traitement asynchrone. */
    public interface OnSubmit {
        void submit(FormDialog form);
    }

    public interface OnPick {
        void pick(int index);
    }

    private final Context context;
    private final String title;
    private final LinearLayout container;
    private final Map<String, TextInputLayout> fields = new LinkedHashMap<>();
    private final Map<String, Boolean> required = new LinkedHashMap<>();
    private final Map<String, Integer> choices = new LinkedHashMap<>();
    private final Map<String, Long> times = new LinkedHashMap<>();
    private final Map<String, MaterialCheckBox> checks = new LinkedHashMap<>();
    private TextView errorView;
    private AlertDialog dialog;

    public FormDialog(Context context, String title) {
        this.context = context;
        this.title = title;
        container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        int pad = UiUtils.dp(context, 20);
        container.setPadding(pad, UiUtils.dp(context, 8), pad, 0);
    }

    private TextInputLayout addField(String key, String label, boolean isRequired) {
        TextInputLayout layout = new TextInputLayout(context);
        layout.setHint(isRequired ? label + " *" : label);
        TextInputEditText edit = new TextInputEditText(layout.getContext());
        layout.addView(edit);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = UiUtils.dp(context, 8);
        container.addView(layout, lp);
        fields.put(key, layout);
        required.put(key, isRequired);
        return layout;
    }

    public FormDialog text(String key, String label, @Nullable String value, boolean isRequired) {
        TextInputLayout l = addField(key, label, isRequired);
        l.getEditText().setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        l.getEditText().setText(value);
        return this;
    }

    public FormDialog multiline(String key, String label, @Nullable String value) {
        TextInputLayout l = addField(key, label, false);
        l.getEditText().setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        l.getEditText().setMinLines(3);
        l.getEditText().setText(value);
        return this;
    }

    public FormDialog password(String key, String label) {
        TextInputLayout l = addField(key, label, true);
        l.getEditText().setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        l.setEndIconMode(TextInputLayout.END_ICON_PASSWORD_TOGGLE);
        return this;
    }

    public FormDialog username(String key, String label, @Nullable String value) {
        TextInputLayout l = addField(key, label, true);
        l.getEditText().setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
        l.getEditText().setText(value);
        return this;
    }

    public FormDialog number(String key, String label, @Nullable Integer value, boolean isRequired) {
        TextInputLayout l = addField(key, label, isRequired);
        l.getEditText().setInputType(InputType.TYPE_CLASS_NUMBER);
        if (value != null) l.getEditText().setText(String.valueOf(value));
        return this;
    }

    /** Liste de choix : ouvre une sélection simple au toucher. */
    public FormDialog choice(String key, String label, String[] options, int selected) {
        TextInputLayout l = addField(key, label, true);
        TextInputEditText edit = (TextInputEditText) l.getEditText();
        edit.setFocusable(false);
        edit.setCursorVisible(false);
        l.setEndIconMode(TextInputLayout.END_ICON_CUSTOM);
        l.setEndIconDrawable(R.drawable.ic_chevron_right);
        choices.put(key, selected);
        if (selected >= 0 && selected < options.length) edit.setText(options[selected]);
        View.OnClickListener open = v -> new MaterialAlertDialogBuilder(context)
                .setTitle(label)
                .setSingleChoiceItems(options, choices.get(key), (d, which) -> {
                    choices.put(key, which);
                    edit.setText(options[which]);
                    d.dismiss();
                })
                .show();
        edit.setOnClickListener(open);
        l.setEndIconOnClickListener(open);
        return this;
    }

    public FormDialog dateTime(String key, String label, long value) {
        return dateField(key, label, value, true);
    }

    public FormDialog date(String key, String label, long value) {
        return dateField(key, label, value, false);
    }

    private FormDialog dateField(String key, String label, long value, boolean withTime) {
        TextInputLayout l = addField(key, label, true);
        TextInputEditText edit = (TextInputEditText) l.getEditText();
        edit.setFocusable(false);
        times.put(key, value);
        if (value > 0) edit.setText(withTime ? Fmt.dateTimeInput(value) : Fmt.date(value));
        edit.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            if (times.get(key) > 0) cal.setTimeInMillis(times.get(key));
            new DatePickerDialog(context, (dp, y, m, d) -> {
                cal.set(y, m, d);
                if (!withTime) {
                    cal.set(Calendar.HOUR_OF_DAY, 12);
                    cal.set(Calendar.MINUTE, 0);
                    times.put(key, cal.getTimeInMillis());
                    edit.setText(Fmt.date(cal.getTimeInMillis()));
                    return;
                }
                new TimePickerDialog(context, (tp, h, min) -> {
                    cal.set(Calendar.HOUR_OF_DAY, h);
                    cal.set(Calendar.MINUTE, min);
                    cal.set(Calendar.SECOND, 0);
                    cal.set(Calendar.MILLISECOND, 0);
                    times.put(key, cal.getTimeInMillis());
                    edit.setText(Fmt.dateTimeInput(cal.getTimeInMillis()));
                }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show();
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });
        return this;
    }

    public FormDialog check(String key, String label, boolean checked) {
        MaterialCheckBox box = new MaterialCheckBox(context);
        box.setText(label);
        box.setChecked(checked);
        container.addView(box);
        checks.put(key, box);
        return this;
    }

    public FormDialog note(String text) {
        TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextAppearance(R.style.TextAppearance_DzLeague_Caption);
        tv.setPadding(0, UiUtils.dp(context, 10), 0, 0);
        container.addView(tv);
        return this;
    }

    // ------------------------------------------------------------------ valeurs

    public String text(String key) {
        TextInputLayout l = fields.get(key);
        CharSequence s = l == null || l.getEditText() == null ? null : l.getEditText().getText();
        return s == null ? "" : s.toString().trim();
    }

    /** Entier saisi, ou {@code fallback} si vide / invalide. */
    public int integer(String key, int fallback) {
        try {
            return Integer.parseInt(text(key));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    public int choice(String key) {
        Integer v = choices.get(key);
        return v == null ? -1 : v;
    }

    public long millis(String key) {
        Long v = times.get(key);
        return v == null ? 0 : v;
    }

    public boolean checked(String key) {
        MaterialCheckBox b = checks.get(key);
        return b != null && b.isChecked();
    }

    // ------------------------------------------------------------------ affichage

    public void show(String positive, OnSubmit onSubmit) {
        errorView = new TextView(context);
        errorView.setTextColor(context.getColor(R.color.error));
        errorView.setPadding(0, UiUtils.dp(context, 10), 0, 0);
        errorView.setVisibility(View.GONE);
        container.addView(errorView);
        ScrollView scroll = new ScrollView(context);
        scroll.addView(container);
        dialog = new MaterialAlertDialogBuilder(context)
                .setTitle(title)
                .setView(scroll)
                .setPositiveButton(positive, null)
                .setNegativeButton(R.string.cancel, null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            for (Map.Entry<String, TextInputLayout> e : fields.entrySet()) {
                boolean missing = Boolean.TRUE.equals(required.get(e.getKey())) && text(e.getKey()).isEmpty();
                e.getValue().setError(missing ? context.getString(R.string.err_required) : null);
                if (missing) return;
            }
            v.setEnabled(false);
            onSubmit.submit(this);
        }));
        // la boîte se réduit au-dessus du clavier : les boutons restent visibles
        if (dialog.getWindow() != null) {
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        dialog.show();
    }

    /** Fin de traitement : ferme la boîte en cas de succès, sinon affiche l'erreur. */
    public void finish(@Nullable String error) {
        if (dialog == null) return;
        if (error == null) {
            dialog.dismiss();
        } else {
            errorView.setText(error);
            errorView.setVisibility(View.VISIBLE);
            errorView.post(() -> errorView.requestRectangleOnScreen(
                    new Rect(0, 0, errorView.getWidth(), errorView.getHeight())));
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);
        }
    }

    // ------------------------------------------------------------------ boîtes simples

    public static void confirm(Context context, String title, String message, Runnable onYes) {
        new MaterialAlertDialogBuilder(context)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(R.string.confirm, (d, w) -> onYes.run())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    public static void pick(Context context, String title, String[] options, OnPick onPick) {
        new MaterialAlertDialogBuilder(context)
                .setTitle(title)
                .setItems(options, (d, which) -> onPick.pick(which))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
