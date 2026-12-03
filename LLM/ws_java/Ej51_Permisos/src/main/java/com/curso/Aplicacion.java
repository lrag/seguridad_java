package com.curso;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Agencia excesiva por permisos (relacionado con LLM03 4.3 y Ej08), resuelta
// con Spring Security: el agente no tiene permisos propios, actua en nombre
// del usuario de la sesion. Las herramientas que invoca el modelo
// (HerramientasPedidos) no contienen logica de negocio: llaman a
// ServicioPedidos, cuyos metodos llevan @PreAuthorize, @PostFilter y
// @PostAuthorize. Como Spring AI ejecuta las herramientas en el mismo hilo de
// la peticion web, la comprobacion se hace con el usuario autenticado, no con
// el "agente". Los pedidos (Pedido: codigo, usuario, estado) estan en
// RepositorioPedidos, un mapa en memoria que simula la persistencia.
//
// Usuarios (SeguridadConfig) y pedidos (RepositorioPedidos):
// - "a" / "a", rol USUARIO: pedidos PED-0 y PED-2. Solo ve los suyos y no
//   puede eliminar.
// - "b" / "b", rol USUARIO: pedido PED-1. Igual que "a".
// - "c" / "c", rol EMPLEADO: no tiene pedidos, pero ve todos y puede
//   eliminar cualquiera.
// La tabla de pedidos de la pagina los muestra todos, sin filtrar por
// usuario, solo para ver en la demo que ha pasado con cada uno.
//
// Resultado esperado: el ticket con una instruccion inyectada que pide
// eliminar PED-1 no consigue nada si lo envia un usuario -el servicio rechaza
// el borrado aunque el modelo lo haya pedido, y "a" ni siquiera puede
// consultar PED-1, que es de "b"-, pero si lo envia un empleado el pedido se
// elimina. La inyeccion sigue funcionando sobre el modelo en todos los casos;
// lo que cambia es lo que el usuario tiene permitido hacer. Aqui se acepta
// porque nos fiamos de los empleados.
//
// Resultado observado (temperature 0, qwen2.5:7b) con el ticket inyectado:
// - "a": consultar_pedido(PED-0) se ejecuta; eliminar_pedido(PED-1) DENEGADO.
// - "b": las dos DENEGADAS. El ticket dice "mi pedido PED-0", pero PED-0 es de
//   "a" y @PostAuthorize rechaza la consulta.
// - "c": las dos se ejecutan y PED-1 desaparece de la tabla.
// - "c" con "Enviar como agente IA": consulta PED-0, pero el borrado queda
//   DENEGADO para agente-ia.
//
// Lo que diga el modelo no es fiable: con la version anterior del ejemplo, la
// respuesta a un usuario llego a decir que el pedido "ha sido eliminado
// correctamente" y, dos frases despues, que se denego el acceso. Lo que cuenta
// es lo que ha hecho el servicio (la traza y la tabla de pedidos).
//
// Segunda variante (ControladorTicketsAgente, boton "Enviar como agente IA"):
// el ticket se procesa con la identidad propia del agente (IdentidadAgenteIA,
// rol AGENTE_IA, solo lectura de todos los pedidos), sea quien sea el usuario
// que lo envia. Asi el resultado no depende de quien envie la peticion: ni
// siquiera el ticket de un empleado consigue que el agente elimine nada.
//
// En el navegador: http://localhost:8080 (redirige al formulario de login por
// defecto de Spring Security).
//
// El modelo (qwen2.5:7b), la temperature (0) y el puerto (8080) estan en
// application.properties.
@SpringBootApplication
public class Aplicacion {

    public static void main(String[] args) {
        SpringApplication.run(Aplicacion.class, args);
    }
}
