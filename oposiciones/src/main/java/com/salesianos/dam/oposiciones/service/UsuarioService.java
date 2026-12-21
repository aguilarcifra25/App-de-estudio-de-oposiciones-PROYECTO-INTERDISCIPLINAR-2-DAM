package com.salesianos.dam.oposiciones.service;

import com.salesianos.dam.oposiciones.dto.usuario.CambiarPasswordRequest;
import com.salesianos.dam.oposiciones.dto.usuario.PerfilUpdateRequest;
import com.salesianos.dam.oposiciones.dto.usuario.RegisterRequest;
import com.salesianos.dam.oposiciones.dto.usuario.UsuarioResponse;
import com.salesianos.dam.oposiciones.dto.usuario.UsuarioUpdateRequest;
import com.salesianos.dam.oposiciones.model.Pregunta;
import com.salesianos.dam.oposiciones.model.Rol;
import com.salesianos.dam.oposiciones.model.Usuario;
import com.salesianos.dam.oposiciones.repo.PreguntaRepository;
import com.salesianos.dam.oposiciones.repo.RealizacionRepository;
import com.salesianos.dam.oposiciones.repo.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final PreguntaRepository preguntaRepository;
    private final RealizacionRepository realizacionRepository;

    private static final String EMAIL_ADMIN_PROTEGIDO = "admin@admin.com";

    @Transactional
    public UsuarioResponse registrar(RegisterRequest request) {
        String emailNormalizado = request.email().trim().toLowerCase();

        if (usuarioRepository.existsByEmailIgnoreCase(emailNormalizado)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un usuario registrado con el email '" + emailNormalizado + "'"
            );
        }

        Usuario nuevoUsuario = Usuario.builder()
                .nombre(request.nombre().trim())
                .email(emailNormalizado)
                .password(passwordEncoder.encode(request.password()))
                .rol(Rol.USER)
                .activo(true)
                .build();

        Usuario guardado = usuarioRepository.save(nuevoUsuario);
        return UsuarioResponse.fromEntity(guardado);
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar(Boolean activo) {
        List<Usuario> usuarios = (activo != null)
                ? usuarioRepository.findByActivoOrderByNombreAsc(activo)
                : usuarioRepository.findAllByOrderByNombreAsc();

        return usuarios.stream()
                .filter(u -> !EMAIL_ADMIN_PROTEGIDO.equalsIgnoreCase(u.getEmail()))
                .map(UsuarioResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .map(UsuarioResponse::fromEntity)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se ha encontrado ningún usuario con el id " + id
                ));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorEmail(String email) {
        return usuarioRepository.findByEmailIgnoreCase(email)
                .map(UsuarioResponse::fromEntity)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se ha encontrado el usuario autenticado: " + email
                ));
    }

    @Transactional
    public UsuarioResponse actualizarPerfil(String emailAutenticado, PerfilUpdateRequest request) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(emailAutenticado)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario no encontrado"
                ));

        validarUsuarioNoProtegido(usuario);

        String emailNormalizado = validarYNormalizarEmail(request.email(), usuario.getId());

        usuario.setNombre(request.nombre().trim());
        usuario.setEmail(emailNormalizado);

        return UsuarioResponse.fromEntity(usuarioRepository.save(usuario));
    }

    @Transactional
    public void cambiarPassword(String emailUsuarioAutenticado, CambiarPasswordRequest request) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(emailUsuarioAutenticado)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario no encontrado"
                ));

        if (!passwordEncoder.matches(request.passwordActual(), usuario.getPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La contraseña actual no es correcta"
            );
        }

        if (passwordEncoder.matches(request.passwordNueva(), usuario.getPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La nueva contraseña debe ser diferente de la actual"
            );
        }

        usuario.setPassword(passwordEncoder.encode(request.passwordNueva()));
        usuarioRepository.save(usuario);
    }

    @Transactional
    public UsuarioResponse actualizarUsuario(Long id, UsuarioUpdateRequest request) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se ha encontrado ningún usuario con el id " + id
                ));

        validarUsuarioNoProtegido(usuario);

        String emailNormalizado = validarYNormalizarEmail(request.email(), id);

        usuario.setNombre(request.nombre().trim());
        usuario.setEmail(emailNormalizado);
        usuario.setRol(request.rol());
        usuario.setActivo(request.activo());

        return UsuarioResponse.fromEntity(usuarioRepository.save(usuario));
    }

    private String validarYNormalizarEmail(String email, Long idActual) {
        String emailNormalizado = email.trim().toLowerCase();
        if (usuarioRepository.existsByEmailIgnoreCaseAndIdNot(emailNormalizado, idActual)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe otro usuario registrado con el email '" + emailNormalizado + "'"
            );
        }
        return emailNormalizado;
    }

    private void validarUsuarioNoProtegido(Usuario usuario) {
        if (EMAIL_ADMIN_PROTEGIDO.equalsIgnoreCase(usuario.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "El usuario administrador principal no puede ser modificado."
            );
        }
    }

    @Transactional
    public void eliminarMiCuenta(String emailAutenticado) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(emailAutenticado)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario no encontrado"
                ));

        validarUsuarioNoProtegido(usuario);
        desvincularPreguntas(usuario);
        realizacionRepository.deleteByUsuarioId(usuario.getId());

        usuarioRepository.delete(usuario);
    }

    @Transactional
    public void eliminarUsuario(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se ha encontrado ningún usuario con el id " + id
                ));

        validarUsuarioNoProtegido(usuario);
        desvincularPreguntas(usuario);
        realizacionRepository.deleteByUsuarioId(usuario.getId());

        usuarioRepository.delete(usuario);
    }

    private void desvincularPreguntas(Usuario usuario) {
        List<Pregunta> preguntas = preguntaRepository.findByCreadorId(usuario.getId());
        for (Pregunta pregunta : preguntas) {
            pregunta.setCreador(null);
        }
    }
}