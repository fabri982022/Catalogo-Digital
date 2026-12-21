package com.catalogo.backend;

import com.catalogo.backend.entity.Usuario;
import com.catalogo.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "app.seed.admin-username=admin-flow-test",
        "app.seed.admin-password=test-only-password",
        "app.seed.enabled=true"
})
@AutoConfigureMockMvc
class AdminAuthenticationFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void bootstrapCreatesAdminWithEncodedPasswordAndAdminRole() {
        Usuario admin = usuarioRepository.findByNombreUsuarioAndActivoTrue("admin-flow-test").orElseThrow();

        org.junit.jupiter.api.Assertions.assertNotEquals("test-only-password", admin.getContrasena());
        org.junit.jupiter.api.Assertions.assertTrue(passwordEncoder.matches("test-only-password", admin.getContrasena()));
        org.junit.jupiter.api.Assertions.assertTrue(admin.getRoles().stream()
                .anyMatch(link -> "ADMIN".equals(link.getRol().getNombre())));
    }

    @Test
    void adminCanOpenSessionWithoutExposingPassword() throws Exception {
        mockMvc.perform(get("/api/auth/session")
                .with(httpBasic("admin-flow-test", "test-only-password"))
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreUsuario").value("admin-flow-test"))
                .andExpect(jsonPath("$.contrasena").doesNotExist());
    }

    @Test
    void invalidAdminPasswordIsRejected() throws Exception {
        mockMvc.perform(get("/api/auth/session")
                .with(httpBasic("admin-flow-test", "wrong-password")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void userWithoutAdminRoleCannotOpenAdminSession() throws Exception {
        Usuario user = new Usuario();
        user.setNombreUsuario("non-admin-flow-test");
        user.setContrasena(passwordEncoder.encode("test-only-password"));
        user.setActivo(true);
        usuarioRepository.saveAndFlush(user);

        mockMvc.perform(get("/api/auth/session")
                .with(httpBasic("non-admin-flow-test", "test-only-password")))
                .andExpect(status().isForbidden());
    }

    @Test
    void userApiDoesNotSerializePasswords() throws Exception {
        mockMvc.perform(get("/api/usuarios")
                .with(httpBasic("admin-flow-test", "test-only-password")))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("\"contrasena\""))));
    }
}
