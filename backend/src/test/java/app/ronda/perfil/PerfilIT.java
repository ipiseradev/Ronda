package app.ronda.perfil;

import app.ronda.IntegracionBase;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PerfilIT extends IntegracionBase {

    @Test
    void editarCambiaSoloLoEnviado() throws Exception {
        Cuenta ana = registrar("ana");
        patch("/me", ana, "{\"bio\":\"Amargo siempre\",\"fotoUrl\":\"https://fotos.test/a.jpg\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreVisible").value("ana"));
        patch("/me", ana, "{\"nombreVisible\":\" Anita \",\"fotoUrl\":\"\"}").andExpect(status().isOk());
        get("/me", ana)
                .andExpect(jsonPath("$.nombreVisible").value("Anita"))
                .andExpect(jsonPath("$.bio").value("Amargo siempre"))
                .andExpect(jsonPath("$.fotoUrl").isEmpty());
        esError(patch("/me", ana, "{\"nombreVisible\":\"  \"}"), 400, "VALIDACION");
        esError(patch("/me", ana, "{\"fotoUrl\":\"javascript:alert(1)\"}"), 400, "VALIDACION");
    }

    @Test
    void perfilPublicoNoExponeDatosPrivados() throws Exception {
        Cuenta ana = registrar("ana");
        Cuenta beto = registrar("beto");
        get("/usuarios/" + beto.id(), ana).andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreVisible").value("beto"))
                .andExpect(jsonPath("$.email").doesNotExist())
                .andExpect(jsonPath("$.fechaNacimiento").doesNotExist());
        esError(get("/usuarios/" + UUID.randomUUID(), ana), 404, "NO_ENCONTRADO");
    }
}
