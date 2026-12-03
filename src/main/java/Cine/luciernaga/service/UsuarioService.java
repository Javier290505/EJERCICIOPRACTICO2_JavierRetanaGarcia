/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */


package Cine.luciernaga.service;

import Cine.luciernaga.domain.Usuario;
import java.util.List;

public interface UsuarioService {

    public List<Usuario> getUsuarios();

    public Usuario getUsuario(Long id);

    public Usuario getUsuarioPorEmail(String email);

    public boolean existeEmail(String email);

    public void save(Usuario usuario);

    public void registrar(Usuario usuario);

    public void cambiarEstado(Long id);
}

