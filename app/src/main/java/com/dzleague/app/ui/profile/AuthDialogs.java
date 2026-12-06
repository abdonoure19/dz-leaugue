package com.dzleague.app.ui.profile;

import android.content.Context;

import com.dzleague.app.AppContainer;
import com.dzleague.app.R;
import com.dzleague.app.model.Role;
import com.dzleague.app.ui.common.FormDialog;

/** Connexion, inscription et mot de passe (comptes locaux). */
public final class AuthDialogs {

    private AuthDialogs() {}

    public static void login(Context context) {
        AppContainer app = AppContainer.get(context);
        FormDialog form = new FormDialog(context, context.getString(R.string.login))
                .username("username", context.getString(R.string.field_username), null)
                .password("password", context.getString(R.string.field_password));
        form.note(context.getString(R.string.local_auth_note));
        if (app.settings.demoDataLoaded()) form.note(context.getString(R.string.demo_accounts));
        form.show(context.getString(R.string.login), f ->
                app.session.login(f.text("username"), f.text("password"), f::finish));
    }

    public static void register(Context context) {
        AppContainer app = AppContainer.get(context);
        String[] roles = {context.getString(R.string.role_supporter), context.getString(R.string.role_manager)};
        new FormDialog(context, context.getString(R.string.register))
                .username("username", context.getString(R.string.field_username), null)
                .text("name", context.getString(R.string.field_display_name), null, false)
                .password("password", context.getString(R.string.field_password))
                .password("confirm", context.getString(R.string.field_password_confirm))
                .choice("role", context.getString(R.string.field_role), roles, 0)
                .note(context.getString(R.string.register_note))
                .show(context.getString(R.string.register), f -> {
                    if (!f.text("password").equals(f.text("confirm"))) {
                        f.finish(context.getString(R.string.err_password_mismatch));
                        return;
                    }
                    Role role = f.choice("role") == 1 ? Role.TEAM_MANAGER : Role.SUPPORTER;
                    app.session.register(f.text("username"), f.text("name"), f.text("password"), role, f::finish);
                });
    }

    public static void changePassword(Context context) {
        AppContainer app = AppContainer.get(context);
        new FormDialog(context, context.getString(R.string.password_change))
                .password("old", context.getString(R.string.field_password_old))
                .password("new", context.getString(R.string.field_password_new))
                .password("confirm", context.getString(R.string.field_password_confirm))
                .show(context.getString(R.string.save), f -> {
                    if (!f.text("new").equals(f.text("confirm"))) {
                        f.finish(context.getString(R.string.err_password_mismatch));
                        return;
                    }
                    app.session.changePassword(f.text("old"), f.text("new"), f::finish);
                });
    }

    public static void editName(Context context, String current) {
        AppContainer app = AppContainer.get(context);
        new FormDialog(context, context.getString(R.string.profile_edit))
                .text("name", context.getString(R.string.field_display_name), current, true)
                .show(context.getString(R.string.save), f -> app.session.updateProfile(f.text("name"), f::finish));
    }
}
