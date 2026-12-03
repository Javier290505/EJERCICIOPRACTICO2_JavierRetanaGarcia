/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */


package Cine.luciernaga.service;

import Cine.luciernaga.domain.Rol;
import java.util.List;

public interface RolService {

    public List<Rol> getRoles();

    public Rol getRol(Long id);

    public Rol getRolPorNombre(String nombre);
}


