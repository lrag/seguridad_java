package com.curso.modelo.persistencia;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.curso.modelo.entidad.Pedido;

// Simula la persistencia: un mapa en memoria con el codigo del pedido como
// clave y el pedido como valor. No comprueba permisos: eso lo hace
// ServicioPedidos. Por eso el modelo nunca llega aqui directamente, solo a
// traves del servicio.
@Repository
public class RepositorioPedidos {

    private final Map<String, Pedido> pedidos = new LinkedHashMap<>();

    public RepositorioPedidos() {
        restaurar();
    }

    public synchronized List<Pedido> listar() {
        return new ArrayList<>(pedidos.values());
    }

    public synchronized Pedido buscar(String codigo) {
        return pedidos.get(codigo);
    }

    // Devuelve el pedido eliminado, o null si no existia.
    public synchronized Pedido eliminar(String codigo) {
        return pedidos.remove(codigo);
    }

    // Vuelve a los pedidos iniciales, para repetir la prueba.
    public synchronized void restaurar() {
        pedidos.clear();
        guardar(new Pedido("PED-0", "a", "en tránsito"));
        guardar(new Pedido("PED-1", "b", "entregado"));
        guardar(new Pedido("PED-2", "a", "pendiente de pago"));
    }

    private void guardar(Pedido pedido) {
        pedidos.put(pedido.getCodigo(), pedido);
    }
}
