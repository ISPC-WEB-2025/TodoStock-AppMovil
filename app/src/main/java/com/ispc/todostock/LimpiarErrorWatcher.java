package com.ispc.todostock;

import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import com.google.android.material.textfield.TextInputLayout;

/**
 * Limpia el error mostrado en un TextInputLayout apenas el usuario modifica el texto del campo.
 */
public class LimpiarErrorWatcher implements TextWatcher {

    private final TextInputLayout til;

    private LimpiarErrorWatcher(TextInputLayout til) {
        this.til = til;
    }

    /** Registra el listener sobre el campo para limpiar su error al escribir. */
    public static void aplicar(EditText editText, TextInputLayout til) {
        if (editText == null || til == null) {
            return;
        }
        editText.addTextChangedListener(new LimpiarErrorWatcher(til));
    }

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {
        if (til.getError() != null) {
            til.setError(null);
        }
    }

    @Override
    public void afterTextChanged(Editable s) {}
}
