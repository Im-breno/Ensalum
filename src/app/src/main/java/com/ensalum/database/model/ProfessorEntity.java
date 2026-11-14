package com.ensalum.database.model;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.Set;

@Data
@Entity
@Table(name = "usuario")
@EqualsAndHashCode(callSuper = false)
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class ProfessorEntity extends UsuarioEntity {
    @Column(nullable = false)
    private boolean isAtivo;

    @OneToMany(mappedBy = "professor")
    private Set<ReservaEntity> reservas;
}