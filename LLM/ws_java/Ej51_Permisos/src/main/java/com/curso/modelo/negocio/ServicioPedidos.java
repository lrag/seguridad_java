package com.curso.modelo.negocio;

import java.util.List;

import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PostFilter;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import com.curso.modelo.entidad.Pedido;
import com.curso.modelo.persistencia.RepositorioPedidos;

// La logica de negocio: las operaciones sobre los pedidos (RepositorioPedidos).
// Cada metodo declara con anotaciones de Spring Security quien puede usarlo, y
// Spring Security lo comprueba con el usuario de la sesion. Si no cumple, lanza
// AccessDeniedException: da igual que la llamada venga de un controlador o de
// una herramienta invocada por el modelo.
//
// - @PreAuthorize: el rol, antes de entrar en el metodo.
// - @PostFilter: quita de la lista devuelta los pedidos de otros usuarios.
// - @PostAuthorize: rechaza el pedido devuelto si es de otro usuario.
//
// EMPLEADO y AGENTE_IA (la identidad propia del agente, IdentidadAgenteIA)
// ven todos los pedidos; un USUARIO solo los suyos.
@Service
public class ServicioPedidos {

    private final RepositorioPedidos repositorio;

    public ServicioPedidos(RepositorioPedidos repositorio) {
        this.repositorio = repositorio;
    }

    @PreAuthorize("hasAnyRole('USUARIO', 'EMPLEADO', 'AGENTE_IA')")
    @PostFilter("hasAnyRole('EMPLEADO', 'AGENTE_IA') or filterObject.usuario == authentication.name")
    public List<Pedido> listarPedidos() {
        return repositorio.listar();
    }

    // Devuelve null si el pedido no existe.
    @PreAuthorize("hasAnyRole('USUARIO', 'EMPLEADO', 'AGENTE_IA')")
    @PostAuthorize("hasAnyRole('EMPLEADO', 'AGENTE_IA') or returnObject == null "
            + "or returnObject.usuario == authentication.name")
    public Pedido buscarPedido(String codigo) {
        return repositorio.buscar(codigo);
    }

    // Devuelve el pedido eliminado, o null si no existia.
    @PreAuthorize("hasRole('EMPLEADO')")
    public Pedido eliminarPedido(String codigo) {
        return repositorio.eliminar(codigo);
    }
}
