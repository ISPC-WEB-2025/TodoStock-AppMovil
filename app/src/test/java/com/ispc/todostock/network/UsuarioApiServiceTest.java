package com.ispc.todostock.network;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Tests de integración de red contra MockWebServer para UsuarioApiService.
 * Verifica la construcción de URLs con filtro ?estado= y el parseo de campos
 * del ciclo de vida en UsuarioDto.
 */
public class UsuarioApiServiceTest {

    private MockWebServer servidor;
    private UsuarioApiService api;

    @Before
    public void setUp() throws Exception {
        servidor = new MockWebServer();
        servidor.start();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(servidor.url("/"))
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        api = retrofit.create(UsuarioApiService.class);
    }

    @After
    public void tearDown() throws Exception {
        servidor.shutdown();
    }

    @Test
    public void listarUsuarios_filtroActivos_enviaQueryYParseaCamposDeCicloDeVida() throws Exception {
        // Arrange
        JSONObject rol = new JSONObject()
                .put("id", 2)
                .put("nombre", "EMPLEADO")
                .put("descripcion", "Rol operativo");
        JSONObject item = new JSONObject()
                .put("id", 10)
                .put("email", "empleado@test.com")
                .put("nombre", "Juan Perez")
                .put("dni", "35123456")
                .put("fecha_nacimiento", "1990-05-20")
                .put("rol", rol)
                .put("is_active", true)
                .put("es_empleado", true)
                .put("anonimizado", false)
                .put("fecha_baja", JSONObject.NULL)
                .put("estado", "activo");
        String json = new JSONArray().put(item).toString();
        servidor.enqueue(new MockResponse().setResponseCode(200).setBody(json));

        // Act
        Response<List<UsuarioDto>> respuesta = api.listarUsuarios("activos").execute();
        RecordedRequest pedido = servidor.takeRequest();

        // Assert
        assertEquals("/api/usuarios/?estado=activos", pedido.getPath());
        assertTrue(respuesta.isSuccessful());
        List<UsuarioDto> usuarios = respuesta.body();
        assertNotNull(usuarios);
        assertEquals(1, usuarios.size());

        UsuarioDto usuario = usuarios.get(0);
        assertEquals("activo", usuario.estado);
        assertFalse(usuario.anonimizado);
        assertNull(usuario.fechaBaja);
        assertTrue(usuario.esActivo());
    }

    @Test
    public void listarUsuarios_filtroPendientesConCamposNulos_enviaQueryYParseaSinError() throws Exception {
        // Arrange
        JSONObject item = new JSONObject()
                .put("id", 11)
                .put("email", "nuevo@test.com")
                .put("nombre", "Maria Gomez")
                .put("dni", JSONObject.NULL)
                .put("fecha_nacimiento", JSONObject.NULL)
                .put("rol", JSONObject.NULL)
                .put("is_active", false)
                .put("anonimizado", false)
                .put("fecha_baja", JSONObject.NULL)
                .put("estado", "pendiente");
        String json = new JSONArray().put(item).toString();
        servidor.enqueue(new MockResponse().setResponseCode(200).setBody(json));

        // Act
        Response<List<UsuarioDto>> respuesta = api.listarUsuarios("pendientes").execute();
        RecordedRequest pedido = servidor.takeRequest();

        // Assert
        assertEquals("/api/usuarios/?estado=pendientes", pedido.getPath());
        assertTrue(respuesta.isSuccessful());
        List<UsuarioDto> usuarios = respuesta.body();
        assertNotNull(usuarios);
        assertEquals(1, usuarios.size());

        UsuarioDto usuario = usuarios.get(0);
        assertNull(usuario.dni);
        assertNull(usuario.fechaNacimiento);
        assertTrue(usuario.esPendiente());
    }

    @Test
    public void listarUsuarios_sinFiltro_omiteParametroEstado() throws Exception {
        // Arrange
        servidor.enqueue(new MockResponse().setResponseCode(200).setBody("[]"));

        // Act
        Response<List<UsuarioDto>> respuesta = api.listarUsuarios(null).execute();
        RecordedRequest pedido = servidor.takeRequest();

        // Assert
        assertEquals("/api/usuarios/", pedido.getPath());
        assertTrue(respuesta.isSuccessful());
        assertNotNull(respuesta.body());
        assertTrue(respuesta.body().isEmpty());
    }
}
