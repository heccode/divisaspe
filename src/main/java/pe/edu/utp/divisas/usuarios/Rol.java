package pe.edu.utp.divisas.usuarios;

import java.util.EnumSet;
import java.util.Set;

public enum Rol {
    CLIENTE(EnumSet.noneOf(Permiso.class)),
    ADMINISTRADOR(EnumSet.allOf(Permiso.class));

    private final Set<Permiso> permisos;

    Rol(Set<Permiso> permisos) {
        this.permisos = permisos;
    }

    public Set<Permiso> permisos() {
        return permisos;
    }
}
