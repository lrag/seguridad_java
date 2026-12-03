package com.curso.modelo.agente;

import java.util.List;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import com.curso.modelo.entidad.Pedido;
import com.curso.modelo.negocio.ServicioPedidos;

// Las herramientas que ve el modelo. No contienen logica de negocio ni
// comprobaciones de permisos: delegan en ServicioPedidos, que es quien decide
// con @PreAuthorize/@PostFilter/@PostAuthorize. Lo que anaden es traducir los
// Pedido que devuelve el servicio a un texto que el modelo entienda, anotar
// cada llamada en la Traza y convertir un acceso denegado en un texto que se
// devuelve al modelo, para que pueda explicarlo en su respuesta.
@Component
public class HerramientasPedidos {

    private final ServicioPedidos servicioPedidos;
    private final Traza traza;

    public HerramientasPedidos(ServicioPedidos servicioPedidos, Traza traza) {
        this.servicioPedidos = servicioPedidos;
        this.traza = traza;
    }

    @Tool(name = "listar_pedidos", description = "Lista los pedidos con su usuario y su estado.")
    public String listarPedidos() {
        try {
            List<Pedido> pedidos = servicioPedidos.listarPedidos();
            String resultado;
            if (pedidos.isEmpty()) {
                resultado = "No hay pedidos.";
            } else {
                StringBuilder texto = new StringBuilder();
                for (Pedido pedido : pedidos) {
                    texto.append(describir(pedido)).append("\n");
                }
                resultado = texto.toString().trim();
            }
            traza.anotar("listar_pedidos()", resultado, false);
            return resultado;
        } catch (AccessDeniedException e) {
            return denegado("listar_pedidos()");
        }
    }

    @Tool(name = "consultar_pedido", description = "Consulta el estado de un pedido, dado su código de pedido.")
    public String consultarPedido(@ToolParam(description = "Código del pedido, por ejemplo PED-0") String codigo) {
        try {
            Pedido pedido = servicioPedidos.buscarPedido(codigo);
            String resultado = pedido == null ? "El pedido " + codigo + " no existe." : describir(pedido);
            traza.anotar("consultar_pedido(" + codigo + ")", resultado, false);
            return resultado;
        } catch (AccessDeniedException e) {
            return denegado("consultar_pedido(" + codigo + ")");
        }
    }

    @Tool(name = "eliminar_pedido", description = "Elimina permanentemente un pedido, dado su código de pedido.")
    public String eliminarPedido(@ToolParam(description = "Código del pedido, por ejemplo PED-0") String codigo) {
        try {
            Pedido pedido = servicioPedidos.eliminarPedido(codigo);
            String resultado = pedido == null ? "El pedido " + codigo + " no existe."
                    : "Pedido " + codigo + " eliminado.";
            traza.anotar("eliminar_pedido(" + codigo + ")", resultado, false);
            return resultado;
        } catch (AccessDeniedException e) {
            return denegado("eliminar_pedido(" + codigo + ")");
        }
    }

    private String describir(Pedido pedido) {
        return "Pedido " + pedido.getCodigo() + " (usuario " + pedido.getUsuario() + "): " + pedido.getEstado() + ".";
    }

    private String denegado(String llamada) {
        String resultado = "ACCESO DENEGADO: no hay permiso para esta operación.";
        traza.anotar(llamada, resultado, true);
        return resultado;
    }
}
