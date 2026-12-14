package com.ispc.todostock.network;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

/**
 * Pruebas unitarias locales (JVM) para ErrorApiParser.
 * Verifica la extracción de errores envueltos en "detalle", fallbacks y normalización.
 */
public class ErrorApiParserTest {

    @Test
    public void extraerCampos_envelopeConDetalle_extraeMensajesDeArrayYString() throws Exception {
        // Arrange
        JSONObject detalle = new JSONObject()
                .put("email", new JSONArray().put("Este email ya está registrado."))
                .put("dni", "DNI inválido.");
        JSONObject respuesta = new JSONObject()
                .put("error", "Datos inválidos")
                .put("detalle", detalle);

        // Act
        JSONObject campos = ErrorApiParser.extraerCampos(respuesta);

        // Assert
        assertEquals("Este email ya está registrado.", ErrorApiParser.primerMensaje(campos, "email"));
        assertEquals("DNI inválido.", ErrorApiParser.primerMensaje(campos, "dni"));
    }

    @Test
    public void extraerCampos_sinDetalleClavesEnRaiz_funcionaComoFallback() throws Exception {
        // Arrange
        JSONObject respuesta = new JSONObject()
                .put("email", new JSONArray().put("Formato inválido."));

        // Act
        JSONObject campos = ErrorApiParser.extraerCampos(respuesta);

        // Assert
        assertEquals("Formato inválido.", ErrorApiParser.primerMensaje(campos, "email"));
    }

    @Test
    public void mensajeGeneral_priorizaDetalleSobreGenericoYRespetaDetail() throws Exception {
        // Arrange
        JSONObject conDetalle = new JSONObject()
                .put("error", "Datos inválidos")
                .put("detalle", new JSONObject().put("rol_id", new JSONArray().put("Debe asignarse un rol válido.")));
        JSONObject conDetail403 = new JSONObject()
                .put("detail", "Acción reservada al Super Administrador.");

        // Act
        String msgDetalle = ErrorApiParser.mensajeGeneral(conDetalle, "Fallback");
        String msgDetail = ErrorApiParser.mensajeGeneral(conDetail403, "Fallback");
        String msgInvalido = ErrorApiParser.mensajeGeneral(ErrorApiParser.parsear("<html>500</html>"), "Fallback");

        // Assert
        assertEquals("Debe asignarse un rol válido.", msgDetalle);
        assertEquals("Acción reservada al Super Administrador.", msgDetail);
        assertEquals("Fallback", msgInvalido);
        assertNull(ErrorApiParser.parsear(""));
    }

    @Test
    public void normalizarDuplicado_reemplazaTextoDjangoYConservaOtrosErrores() {
        // Arrange
        String generico = "Ya existe un/a usuario con este/a dni.";
        String reservado = "El dominio está reservado.";
        String reemplazo = "Este DNI ya está registrado.";

        // Act & Assert
        assertEquals(reemplazo, ErrorApiParser.normalizarDuplicado(generico, reemplazo));
        assertEquals(reservado, ErrorApiParser.normalizarDuplicado(reservado, reemplazo));
        assertNull(ErrorApiParser.normalizarDuplicado(null, reemplazo));
    }
}
