package com.ispc.todostock.sesion;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKeys;

import com.ispc.todostock.network.LoginResponse;
import com.ispc.todostock.network.ProveedorToken;

import java.io.IOException;
import java.security.GeneralSecurityException;

/**
 * TK05 - Guarda y lee la sesión del usuario: el token y sus datos básicos.
 *
 * Usa EncryptedSharedPreferences (librería security-crypto): los datos quedan
 * cifrados en el teléfono con una clave guardada en el Android Keystore.
 *
 * Hay una sola sesión por app, así que se usa siempre con:
 *     SesionManager sesion = SesionManager.getInstance(context);
 */
public final class SesionManager implements ProveedorToken {

    private static final String ARCHIVO = "sesion_todostock";

    private static final String CLAVE_ACCESS = "access_token";
    private static final String CLAVE_REFRESH = "refresh_token";
    private static final String CLAVE_ID = "usuario_id";
    private static final String CLAVE_NOMBRE = "usuario_nombre";
    private static final String CLAVE_EMAIL = "usuario_email";
    private static final String CLAVE_ES_ADMIN = "es_admin";
    private static final String CLAVE_ES_EMPLEADO = "es_empleado";
    private static final String CLAVE_IS_SUPERUSER = "is_superuser";
    private static final String CLAVE_RECORDAR_SESION = "recordar_sesion";

    private static SesionManager instancia;

    private final SharedPreferences preferencias;

    private SesionManager(Context context) {
        this.preferencias = crearPreferenciasCifradas(context.getApplicationContext());
    }

    SesionManager(SharedPreferences preferencias) {
        this.preferencias = preferencias;
    }

    public static synchronized SesionManager getInstance(Context context) {
        if (instancia == null) {
            instancia = new SesionManager(context);
        }
        return instancia;
    }

    private static SharedPreferences crearPreferenciasCifradas(Context context) {
        try {
            String claveMaestra = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC);
            return EncryptedSharedPreferences.create(
                    ARCHIVO,
                    claveMaestra,
                    context,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM);
        } catch (GeneralSecurityException | IOException e) {
            // Nunca se guarda el token sin cifrar: si el cifrado no está disponible,
            // es preferible que falle a dejar el token en texto plano.
            throw new IllegalStateException("No se pudo abrir el almacenamiento cifrado de la sesión", e);
        }
    }

    /** Guarda el token y los datos del usuario después de un login exitoso. */
    public void guardarSesion(LoginResponse datos) {
        guardarSesion(datos, true);
    }

    /** Guarda el token, los datos del usuario y si la sesión debe persistir entre aperturas. */
    public void guardarSesion(LoginResponse datos, boolean recordar) {
        preferencias.edit()
                .putString(CLAVE_ACCESS, datos.getAccess())
                .putString(CLAVE_REFRESH, datos.getRefresh())
                .putInt(CLAVE_ID, datos.getId())
                .putString(CLAVE_NOMBRE, datos.getNombre())
                .putString(CLAVE_EMAIL, datos.getEmail())
                .putBoolean(CLAVE_ES_ADMIN, datos.isEsAdmin())
                .putBoolean(CLAVE_ES_EMPLEADO, datos.isEsEmpleado())
                .putBoolean(CLAVE_IS_SUPERUSER, datos.isSuperuser())
                .putBoolean(CLAVE_RECORDAR_SESION, recordar)
                .apply();
    }

    /** true si hay un token guardado y aún no ha vencido. Si venció, se limpia la sesión. */
    public boolean haySesion() {
        String token = getAccessToken();
        if (token == null || token.trim().isEmpty()) {
            return false;
        }
        if (isTokenExpirado()) {
            cerrarSesion();
            return false;
        }
        return true;
    }

    /** Verifica si el token de acceso JWT actual ha expirado. */
    public boolean isTokenExpirado() {
        return isTokenExpirado(getAccessToken());
    }

    /**
     * Verifica si una cadena de token JWT está expirada leyendo el claim 'exp'.
     * Retorna true si el token es nulo, inválido o si su tiempo de expiración ya pasó.
     */
    public static boolean isTokenExpirado(String token) {
        if (token == null || token.trim().isEmpty()) {
            return true;
        }
        try {
            String[] partes = token.split("\\.");
            if (partes.length < 2) {
                return true;
            }
            byte[] bytes = decodificarBase64Url(partes[1]);
            if (bytes == null) {
                return true;
            }
            org.json.JSONObject payload = new org.json.JSONObject(new String(bytes, java.nio.charset.StandardCharsets.UTF_8));
            if (payload.has("exp")) {
                long exp = payload.getLong("exp");
                long ahoraSegundos = System.currentTimeMillis() / 1000;
                return ahoraSegundos >= exp;
            }
        } catch (Exception e) {
            return true;
        }
        return false;
    }

    private static byte[] decodificarBase64Url(String input) {
        try {
            return android.util.Base64.decode(input, android.util.Base64.URL_SAFE | android.util.Base64.NO_WRAP | android.util.Base64.NO_PADDING);
        } catch (Throwable t) {
            // Fallback para pruebas unitarias JVM
            try {
                int missingPadding = (4 - (input.length() % 4)) % 4;
                StringBuilder sb = new StringBuilder(input);
                for (int i = 0; i < missingPadding; i++) {
                    sb.append('=');
                }
                return java.util.Base64.getUrlDecoder().decode(sb.toString());
            } catch (Throwable t2) {
                return null;
            }
        }
    }

    /** Token de acceso, o null si no hay sesión. Lo usa el interceptor (TK06). */
    @Override
    public String getAccessToken() {
        return preferencias.getString(CLAVE_ACCESS, null);
    }

    public String getRefreshToken() {
        return preferencias.getString(CLAVE_REFRESH, null);
    }

    public int getUsuarioId() {
        return preferencias.getInt(CLAVE_ID, -1);
    }

    public String getNombre() {
        return preferencias.getString(CLAVE_NOMBRE, null);
    }

    public String getEmail() {
        return preferencias.getString(CLAVE_EMAIL, null);
    }

    public boolean esAdmin() {
        return preferencias.getBoolean(CLAVE_ES_ADMIN, false);
    }

    public boolean esEmpleado() {
        return preferencias.getBoolean(CLAVE_ES_EMPLEADO, false);
    }

    public boolean esSuperadmin() {
        return preferencias.getBoolean(CLAVE_IS_SUPERUSER, false);
    }

    public boolean debeRecordarSesion() {
        return preferencias.getBoolean(CLAVE_RECORDAR_SESION, false);
    }

    /** Borra todos los datos de la sesión. Lo usa Cerrar sesión (TK07). */
    public void cerrarSesion() {
        preferencias.edit().clear().apply();
    }
}