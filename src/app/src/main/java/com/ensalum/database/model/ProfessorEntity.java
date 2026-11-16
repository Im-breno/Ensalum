package com.ensalum.database.model;
import jakarta.persistence.*;
import lombok.*;

import java.util.Set;


@Entity
//@EqualsAndHashCode(callSuper = false)
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
public class ProfessorEntity { //extends UsuarioModel
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String senha;

    @Column(nullable = false)
    private boolean isAtivo = true;

    @OneToMany(
            mappedBy = "professor",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private Set<ReservaEntity> reservas;
}