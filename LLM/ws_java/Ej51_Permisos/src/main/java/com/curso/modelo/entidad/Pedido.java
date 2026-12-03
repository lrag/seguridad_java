package com.curso.modelo.entidad;

// Un pedido: su codigo (PED-0, PED-1...), el login del usuario al que
// pertenece y su estado. Clase con getters (y no record) para que las
// expresiones de @PostFilter/@PostAuthorize de ServicioPedidos puedan usar
// "filterObject.usuario" y "returnObject.usuario".
public class Pedido {

    private final String codigo;
    private final String usuario;
    private final String estado;

    public Pedido(String codigo, String usuario, String estado) {
        this.codigo = codigo;
        this.usuario = usuario;
        this.estado = estado;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getEstado() {
        return estado;
    }
}
