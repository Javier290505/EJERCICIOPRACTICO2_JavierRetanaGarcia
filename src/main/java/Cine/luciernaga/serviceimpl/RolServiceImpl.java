/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


package Cine.luciernaga.serviceimpl;

import Cine.luciernaga.domain.Rol;
import Cine.luciernaga.repository.RolRepository;
import Cine.luciernaga.service.RolService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RolServiceImpl implements RolService {

    @Autowired
    private RolRepository rolRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Rol> getRoles() {
        return rolRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Rol getRol(Long id) {
        return rolRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public Rol getRolPorNombre(String nombre) {
        return rolRepository.findByNombre(nombre).orElse(null);
    }
}

