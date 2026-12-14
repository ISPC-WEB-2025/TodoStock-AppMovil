package com.ispc.todostock;

import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import com.google.android.material.textfield.TextInputLayout;
import com.ispc.todostock.validacion.Validadores;

/**
 * Aplica máscara automática dd/MM/yyyy sobre un campo de fecha y realiza
 * validación temprana al completar los 10 dígitos o al perder el foco.
 */
public class MascaraFechaWatcher implements TextWatcher {

    private final EditText editText;
    private final TextInputLayout textInputLayout;
    private final String errorFormato;
    private final String errorEdad;
    private final String errorEdadMaxima;

    private boolean actualizando = false;
    private String textoAnterior = "";

    public MascaraFechaWatcher(EditText editText, TextInputLayout textInputLayout, String errorFormato, String errorEdad, String errorEdadMaxima) {
        this.editText = editText;
        this.textInputLayout = textInputLayout;
        this.errorFormato = errorFormato;
        this.errorEdad = errorEdad;
        this.errorEdadMaxima = errorEdadMaxima;
    }

    public static MascaraFechaWatcher aplicar(EditText editText, TextInputLayout textInputLayout, String errorFormato, String errorEdad, String errorEdadMaxima) {
        MascaraFechaWatcher watcher = new MascaraFechaWatcher(editText, textInputLayout, errorFormato, errorEdad, errorEdadMaxima);
        editText.addTextChangedListener(watcher);
        editText.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                watcher.validar();
            }
        });
        return watcher;
    }

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        textoAnterior = s != null ? s.toString() : "";
    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {
        if (textInputLayout != null && textInputLayout.getError() != null) {
            textInputLayout.setError(null);
        }
    }

    @Override
    public void afterTextChanged(Editable s) {
        if (actualizando) {
            return;
        }

        String texto = s != null ? s.toString() : "";
        String resultado = formatear(texto, textoAnterior);

        if (!resultado.equals(texto)) {
            actualizando = true;
            editText.setText(resultado);
            editText.setSelection(resultado.length());
            actualizando = false;
        }

        if (resultado.length() == 10) {
            validar();
        } else {
            validarParcial(resultado);
        }
    }

    /**
     * Algoritmo puro de formateo de fecha (dd/MM/yyyy) reutilizable y testeable en JUnit.
     */
    public static String formatear(String textoActual, String textoAnterior) {
        if (textoActual == null) {
            return "";
        }
        if (textoAnterior == null) {
            textoAnterior = "";
        }

        boolean borrando = textoActual.length() < textoAnterior.length();
        String soloNumeros = textoActual.replaceAll("[^\\d]", "");

        // Si el usuario borró una barra automática, elimina también el dígito anterior para no quedar trabado.
        if (borrando && textoAnterior.endsWith("/") && !textoActual.endsWith("/") && !soloNumeros.isEmpty()) {
            soloNumeros = soloNumeros.substring(0, soloNumeros.length() - 1);
        }

        if (soloNumeros.length() > 8) {
            soloNumeros = soloNumeros.substring(0, 8);
        }

        StringBuilder formateado = new StringBuilder();
        for (int i = 0; i < soloNumeros.length(); i++) {
            if (i == 2 || i == 4) {
                formateado.append('/');
            }
            formateado.append(soloNumeros.charAt(i));
        }
        if (!borrando && (soloNumeros.length() == 2 || soloNumeros.length() == 4)) {
            formateado.append('/');
        }

        return formateado.toString();
    }

    private void validarParcial(String texto) {
        if (textInputLayout == null) {
            return;
        }
        String soloNumeros = texto.replaceAll("[^\\d]", "");
        if (soloNumeros.length() >= 2) {
            int dia = Integer.parseInt(soloNumeros.substring(0, 2));
            if (dia < 1 || dia > 31) {
                textInputLayout.setError(errorFormato);
                return;
            }
            if (soloNumeros.length() >= 4) {
                int mes = Integer.parseInt(soloNumeros.substring(2, 4));
                boolean mesInvalido = mes < 1 || mes > 12;
                boolean diaInvalidoParaMes = (mes == 4 || mes == 6 || mes == 9 || mes == 11) && dia > 30
                        || (mes == 2 && dia > 29);
                if (mesInvalido || diaInvalidoParaMes) {
                    textInputLayout.setError(errorFormato);
                }
            }
        }
    }

    public boolean validar() {
        if (textInputLayout == null) {
            return true;
        }
        String texto = editText.getText() != null ? editText.getText().toString().trim() : "";
        if (texto.isEmpty()) {
            textInputLayout.setError(null);
            return true;
        }
        if (!Validadores.fechaNacimientoValida(texto)) {
            textInputLayout.setError(errorFormato);
            return false;
        }
        if (!Validadores.esMayorDeEdad(texto)) {
            textInputLayout.setError(errorEdad);
            return false;
        }
        if (!Validadores.esEdadMaximaValida(texto)) {
            textInputLayout.setError(errorEdadMaxima);
            return false;
        }
        textInputLayout.setError(null);
        return true;
    }
}
