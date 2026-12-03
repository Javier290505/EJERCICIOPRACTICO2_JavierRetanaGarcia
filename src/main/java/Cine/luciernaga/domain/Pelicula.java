/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


package Cine.luciernaga.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import lombok.Data;

@Data
@Entity
@Table(name = "pelicula")
public class Pelicula implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false, length = 80)
    private String genero;

    @Column(name = "duracion_min", nullable = false,
            columnDefinition = "SMALLINT UNSIGNED")
    private Integer duracionMin;

    @Column(nullable = false, length = 1000)
    private String sinopsis;

    @Column(nullable = false)
    private boolean activa = true;
}

