package app.ronda.auth;

import app.ronda.IntegracionBase;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.time.LocalDate;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthIT extends IntegracionBase {

    private ResultActions registro(String email, String password, LocalDate nacimiento) throws Exception {
        return post("/auth/registro", null, """
                {"email":"%s","password":"%s","nombreVisible":"Ana","fechaNacimiento":"%s"}
                """.formatted(email, password, nacimiento));
    }

    private ResultActions refresh(String token) throws Exception {
        return post("/auth/refresh", null, "{\"refreshToken\":\"" + token + "\"}");
    }

    @Test
    void registroDevuelveTokensQueFuncionan() throws Exception {
        Cuenta ana = registrar("ana");
        get("/me", ana).andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ana@test.com"))
                .andExpect(jsonPath("$.rol").value("USUARIO"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void laEdadMinimaSeCumpleElDiaDelCumpleanios() throws Exception {
        LocalDate hoy = LocalDate.now(ZoneId.of("America/Argentina/Buenos_Aires"));
        registro("justo@test.com", PASSWORD, hoy.minusYears(18)).andExpect(status().isCreated());
        esError(registro("menor@test.com", PASSWORD, hoy.minusYears(18).plusDays(1)), 400, "MENOR_DE_EDAD");
        esError(registro("futuro@test.com", PASSWORD, hoy.plusDays(1)), 400, "VALIDACION");
    }

    @Test
    void emailRepetidoSinImportarMayusculas() throws Exception {
        registrar("ana");
        esError(registro("ANA@test.com", PASSWORD, LocalDate.of(1990, 1, 1)), 409, "EMAIL_EN_USO");
    }

    @Test
    void datosInvalidosIndicanElCampo() throws Exception {
        esError(registro("no-es-email", "corta", LocalDate.of(1990, 1, 1))
                .andExpect(jsonPath("$.errores.email").exists())
                .andExpect(jsonPath("$.errores.password").exists()), 400, "VALIDACION");
        // 40 caracteres pero 80 bytes: BCrypt no lo soporta.
        esError(registro("a@test.com", "ñ".repeat(40), LocalDate.of(1990, 1, 1)), 400, "VALIDACION");
        esError(post("/auth/registro", null, "{esto no es json"), 400, "VALIDACION");
    }

    @Test
    void loginNoDistingueEmailInexistenteDeClaveIncorrecta() throws Exception {
        registrar("ana");
        login("Ana@Test.com", PASSWORD).andExpect(status().isOk());
        esError(login("ana@test.com", "incorrecta"), 401, "CREDENCIALES_INVALIDAS");
        esError(login("nadie@test.com", "incorrecta"), 401, "CREDENCIALES_INVALIDAS");
    }

    @Test
    void refreshRotaYReusarUnoViejoCierraTodasLasSesiones() throws Exception {
        Cuenta ana = registrar("ana");
        String nuevo = leer(refresh(ana.refresh()).andExpect(status().isOk()), "$.refreshToken");
        assertThat(nuevo).isNotEqualTo(ana.refresh());

        esError(refresh(ana.refresh()), 401, "NO_AUTENTICADO");
        esError(refresh(nuevo), 401, "NO_AUTENTICADO");
    }

    @Test
    void refreshVencidoOInventadoNoSirve() throws Exception {
        Cuenta ana = registrar("ana");
        jdbc.update("UPDATE refresh_token SET expira_en = now() - interval '1 second'");
        esError(refresh(ana.refresh()), 401, "NO_AUTENTICADO");
        esError(refresh("inventado"), 401, "NO_AUTENTICADO");
    }

    @Test
    void logoutRevocaElRefresh() throws Exception {
        Cuenta ana = registrar("ana");
        post("/auth/logout", null, "{\"refreshToken\":\"" + ana.refresh() + "\"}").andExpect(status().isNoContent());
        esError(refresh(ana.refresh()), 401, "NO_AUTENTICADO");
    }

    @Test
    void elRefreshTokenSeGuardaSoloComoHash() throws Exception {
        Cuenta ana = registrar("ana");
        assertThat(jdbc.queryForObject("SELECT token_hash FROM refresh_token", String.class))
                .isNotEqualTo(ana.refresh()).hasSize(64);
    }

    @Test
    void sinTokenOConTokenInvalidoRespondeProblemJson() throws Exception {
        esError(get("/me", null)
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(header().exists(HttpHeaders.WWW_AUTHENTICATE)), 401, "NO_AUTENTICADO");
        esError(get("/me", new Cuenta(null, null, "a.b.c", null)), 401, "NO_AUTENTICADO");
    }

    @Test
    void unAccessVencidoEnElHeaderNoImpideRenovar() throws Exception {
        Cuenta ana = registrar("ana");
        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/auth/refresh")
                        .header("Authorization", "Bearer vencido.o.roto")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + ana.refresh() + "\"}"))
                .andExpect(status().isOk());
    }
}
