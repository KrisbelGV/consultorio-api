package com.krisbelgv.consultorio.usuario.internal.service;

import com.krisbelgv.consultorio.usuario.Usuario;
import com.krisbelgv.consultorio.usuario.UsuarioApi;
import com.krisbelgv.consultorio.usuario.commands.ActualizarUsuarioCommand;
import com.krisbelgv.consultorio.usuario.commands.CambiarPasswordCommand;
import com.krisbelgv.consultorio.usuario.commands.CrearUsuarioCommand;
import com.krisbelgv.consultorio.usuario.commands.FiltrarUsuariosCommand;
import com.krisbelgv.consultorio.usuario.internal.exception.CredencialesInvalidasException;
import com.krisbelgv.consultorio.usuario.internal.exception.UsuarioNoEncontradoException;
import com.krisbelgv.consultorio.usuario.internal.repository.UsuarioRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService implements UsuarioApi {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Usuario crearUsuario(CrearUsuarioCommand comando) {
        Usuario nuevo = new Usuario(
                comando.nombre(),
                comando.correo(),
                comando.telefono(),
                comando.ci(),
                passwordEncoder.encode(comando.password())
        );
        return usuarioRepository.save(nuevo);
    }

    @Transactional(readOnly = true)
    public Page<Usuario> paginarUsuarios(FiltrarUsuariosCommand filtro, Pageable pageable) {
        return usuarioRepository.buscarConFiltros(filtro.nombre(), filtro.correo(), pageable);
    }

    @Transactional
    public Usuario actualizarUsuario(Long id, ActualizarUsuarioCommand comando) {
        Usuario usuarioExistente = buscarUsuario(id);
        usuarioExistente.actualizarDatos(
                comando.nombre(),
                comando.correo(),
                comando.telefono(),
                comando.ci()
        );
        return usuarioRepository.save(usuarioExistente);
    }

    @Transactional
    public Usuario cambiarPassword(Long usuarioId, CambiarPasswordCommand comando) {
        Usuario usuarioExistente = buscarUsuario(usuarioId);
        if(!passwordEncoder.matches(comando.passwordActual(), usuarioExistente.getPassword())) {
            throw new CredencialesInvalidasException();
        }
        usuarioExistente.setPassword(passwordEncoder.encode(comando.passwordNueva()));
        return usuarioRepository.save(usuarioExistente);
    }

    @Transactional
    public void eliminarUsuario(Long id) {
        Usuario usuarioExistente = buscarUsuario(id);
        usuarioRepository.delete(usuarioExistente);
    }

    @Override
    @Transactional(readOnly = true)
    public Usuario buscarUsuario(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNoEncontradoException(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Usuario obtenerUsuarioAutenticado() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String correo = authentication.getName();
        return usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new UsuarioNoEncontradoException(correo));
    }
}
