package com.proyecto.gestorcine.entity;

import jakarta.persistence.*;
import lombok.NoArgsConstructor;


@Entity
@Table(name = "administradores")
@DiscriminatorValue("ADMIN")  //indica que valor exacto guardar en esa columna para ident esta clase en particular.
@PrimaryKeyJoinColumn(name = "usuario")
@NoArgsConstructor
public class Administrador extends Usuario {
}
