package com.catalogo.backend.service;

import com.catalogo.backend.dto.UsuarioDto;
import com.catalogo.backend.entity.Usuario;
import com.catalogo.backend.mapper.UsuarioMapper;
import com.catalogo.backend.repository.CatalogoRepository;
import com.catalogo.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServicePasswordTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private CatalogoRepository catalogoRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private UsuarioServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new UsuarioServiceImpl(
                usuarioRepository,
                catalogoRepository,
                new UsuarioMapper(),
                passwordEncoder);
    }

    @Test
    void saveEncodesPasswordAndDoesNotReturnIt() {
        UsuarioDto dto = new UsuarioDto();
        dto.setNombreUsuario("admin");
        dto.setContrasena("raw-password");
        dto.setActivo(true);
        when(passwordEncoder.encode("raw-password")).thenReturn("encoded-password");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> {
            Usuario user = invocation.getArgument(0);
            user.setId(1L);
            return user;
        });

        UsuarioDto result = service.save(dto);

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());
        assertEquals("encoded-password", captor.getValue().getContrasena());
        assertNull(result.getContrasena());
    }

    @Test
    void updateEncodesReplacementPassword() {
        Usuario existing = new Usuario();
        existing.setId(1L);
        existing.setNombreUsuario("admin");
        existing.setContrasena("old-encoded-password");
        existing.setActivo(true);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(passwordEncoder.encode("new-password")).thenReturn("new-encoded-password");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UsuarioDto dto = new UsuarioDto();
        dto.setNombreUsuario("admin");
        dto.setContrasena("new-password");
        dto.setActivo(true);

        UsuarioDto result = service.update(1L, dto);

        assertEquals("new-encoded-password", existing.getContrasena());
        assertNull(result.getContrasena());
    }
}
