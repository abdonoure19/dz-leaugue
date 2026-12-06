package com.dzleague.app.data.repository;

import androidx.annotation.Nullable;

/** Résultat d'une opération d'écriture : error == null en cas de succès. Appelé sur le thread principal. */
public interface Callback {
    void onComplete(@Nullable String error);

    Callback NONE = error -> { };
}
