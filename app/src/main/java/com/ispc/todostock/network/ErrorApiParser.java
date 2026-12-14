package com.ispc.todostock.network;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Iterator;
import java.util.Locale;

/**
 * Utilidad en Java puro para extraer errores de validación (HTTP 400/403)
 * envueltos en "detalle" o "detalles", con fallback a claves en la raíz.
 */
public final class ErrorApiParser {

    private ErrorApiParser() {
        // Clase utilitaria: no se instancia.
    }

    /** Convierte el cuerpo JSON de error en JSONObject, o null si está vacío o es inválido. */
    public static JSONObject parsear(String cuerpo) {
        if (cuerpo == null || cuerpo.trim().isEmpty()) {
            return null;
        }
        try {
            return new JSONObject(cuerpo);
        } catch (Exception e) {
            return null;
        }
    }

    /** Devuelve el objeto de campos ("detalle" o "detalles") o la propia raíz como fallback. */
    public static JSONObject extraerCampos(JSONObject json) {
        if (json == null) {
            return null;
        }
        JSONObject detalle = json.optJSONObject("detalle");
        if (detalle != null) {
            return detalle;
        }
        JSONObject detalles = json.optJSONObject("detalles");
        return detalles != null ? detalles : json;
    }

    /** Lee el primer mensaje de un campo (JSONArray o String); null si no hay texto válido. */
    public static String primerMensaje(JSONObject campos, String clave) {
        if (campos == null || clave == null || !campos.has(clave) || campos.isNull(clave)) {
            return null;
        }
        JSONArray arreglo = campos.optJSONArray(clave);
        if (arreglo != null) {
            for (int i = 0; i < arreglo.length(); i++) {
                String item = arreglo.optString(i, "").trim();
                if (!item.isEmpty()) {
                    return item;
                }
            }
            return null;
        }
        if (campos.optJSONObject(clave) != null) {
            return null;
        }
        String texto = campos.optString(clave, "").trim();
        return texto.isEmpty() ? null : texto;
    }

    /**
     * Obtiene el mensaje más específico disponible para mostrar en Toast o diálogo:
     * prioriza errores dentro de "detalle"/"detalles" sobre el genérico "Datos inválidos".
     */
    public static String mensajeGeneral(JSONObject json, String fallback) {
        if (json == null) {
            return fallback;
        }
        JSONObject detalle = json.optJSONObject("detalle");
        if (detalle == null) {
            detalle = json.optJSONObject("detalles");
        }
        if (detalle != null) {
            String especifico = primerMensaje(detalle, "rol_id");
            if (especifico != null) return especifico;
            especifico = primerMensaje(detalle, "non_field_errors");
            if (especifico != null) return especifico;

            Iterator<String> claves = detalle.keys();
            while (claves.hasNext()) {
                String msg = primerMensaje(detalle, claves.next());
                if (msg != null) return msg;
            }
        }
        String rolRaiz = primerMensaje(json, "rol_id");
        if (rolRaiz != null) return rolRaiz;
        String detail = primerMensaje(json, "detail");
        if (detail != null) return detail;
        String error = primerMensaje(json, "error");
        return error != null ? error : fallback;
    }

    /** Reemplaza el texto genérico de Django ("Ya existe un/a ...") por uno propio si corresponde. */
    public static String normalizarDuplicado(String mensaje, String textoDuplicado) {
        if (mensaje != null && textoDuplicado != null
                && mensaje.toLowerCase(Locale.ROOT).contains("ya existe")) {
            return textoDuplicado;
        }
        return mensaje;
    }
}
