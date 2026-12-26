package com.krisbelgv.consultorio.usuario;

public interface UsuarioApi {
    Usuario buscarUsuario(Long id);
    Usuario obtenerUsuarioAutenticado();
}
