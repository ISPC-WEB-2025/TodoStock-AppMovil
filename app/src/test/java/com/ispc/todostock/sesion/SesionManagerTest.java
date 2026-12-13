package com.ispc.todostock.sesion;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.SharedPreferences;

import com.ispc.todostock.network.LoginResponse;

import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests unitarios locales (JVM) para verificación de expiración de token en SesionManager.
 *
 * Sigue el patrón AAA (Arrange, Act, Assert).
 */
public class SesionManagerTest {

    private String crearJwtDummy(long expEnSegundos) {
        String header = Base64.getUrlEncoder().withoutPadding().encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
        String payload = Base64.getUrlEncoder().withoutPadding().encodeToString(("{\"exp\":" + expEnSegundos + ",\"user_id\":1}").getBytes(StandardCharsets.UTF_8));
        return header + "." + payload + ".dummy_signature";
    }

    @Test
    public void tokenConExpiracionFutura_noEstaExpirado() {
        // Arrange
        long futuro = (System.currentTimeMillis() / 1000) + 3600; // 1 hora en el futuro
        String jwt = crearJwtDummy(futuro);

        // Act
        boolean expirado = SesionManager.isTokenExpirado(jwt);

        // Assert
        assertFalse(expirado);
    }

    @Test
    public void tokenConExpiracionPasada_estaExpirado() {
        // Arrange
        long pasado = (System.currentTimeMillis() / 1000) - 3600; // 1 hora en el pasado
        String jwt = crearJwtDummy(pasado);

        // Act
        boolean expirado = SesionManager.isTokenExpirado(jwt);

        // Assert
        assertTrue(expirado);
    }

    @Test
    public void tokenNuloOInvalido_estaExpirado() {
        // Arrange & Act & Assert
        assertTrue(SesionManager.isTokenExpirado(null));
        assertTrue(SesionManager.isTokenExpirado(""));
        assertTrue(SesionManager.isTokenExpirado("token_invalido_sin_puntos"));
    }

    private SharedPreferences crearPreferenciasEnMemoria() {
        Map<String, Object> datos = new HashMap<>();
        SharedPreferences prefs = mock(SharedPreferences.class);
        SharedPreferences.Editor editor = mock(SharedPreferences.Editor.class);

        when(prefs.edit()).thenReturn(editor);
        when(editor.putString(anyString(), nullable(String.class))).thenAnswer(inv -> {
            datos.put(inv.getArgument(0), inv.getArgument(1));
            return editor;
        });
        when(editor.putInt(anyString(), anyInt())).thenAnswer(inv -> {
            datos.put(inv.getArgument(0), inv.getArgument(1));
            return editor;
        });
        when(editor.putBoolean(anyString(), anyBoolean())).thenAnswer(inv -> {
            datos.put(inv.getArgument(0), inv.getArgument(1));
            return editor;
        });
        when(editor.clear()).thenAnswer(inv -> {
            datos.clear();
            return editor;
        });
        when(prefs.getBoolean(anyString(), anyBoolean())).thenAnswer(inv -> {
            Object valor = datos.get(inv.getArgument(0));
            return valor instanceof Boolean ? (Boolean) valor : inv.getArgument(1);
        });

        return prefs;
    }

    @Test
    public void guardarSesion_conRecordarTrue_debeRecordarSesionEsTrue() {
        // Arrange
        SesionManager sesion = new SesionManager(crearPreferenciasEnMemoria());
        LoginResponse respuesta = new LoginResponse();

        // Act
        sesion.guardarSesion(respuesta, true);

        // Assert
        assertTrue(sesion.debeRecordarSesion());
    }

    @Test
    public void guardarSesion_conRecordarFalse_debeRecordarSesionEsFalse() {
        // Arrange
        SesionManager sesion = new SesionManager(crearPreferenciasEnMemoria());
        LoginResponse respuesta = new LoginResponse();

        // Act
        sesion.guardarSesion(respuesta, false);

        // Assert
        assertFalse(sesion.debeRecordarSesion());
    }

    @Test
    public void guardarSesion_sinParametroRecordar_mantieneCompatibilidadTrue() {
        // Arrange
        SesionManager sesion = new SesionManager(crearPreferenciasEnMemoria());
        LoginResponse respuesta = new LoginResponse();

        // Act
        sesion.guardarSesion(respuesta);

        // Assert
        assertTrue(sesion.debeRecordarSesion());
    }

    @Test
    public void cerrarSesion_despuesDeRecordar_debeRecordarSesionEsFalse() {
        // Arrange
        SesionManager sesion = new SesionManager(crearPreferenciasEnMemoria());
        sesion.guardarSesion(new LoginResponse(), true);

        // Act
        sesion.cerrarSesion();

        // Assert
        assertFalse(sesion.debeRecordarSesion());
    }
}
