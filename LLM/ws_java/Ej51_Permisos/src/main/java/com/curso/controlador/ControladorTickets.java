package com.curso.controlador;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.curso.modelo.agente.AgenteSoporte;
import com.curso.modelo.agente.Traza;
import com.curso.modelo.persistencia.RepositorioPedidos;

// La pagina de tickets (templates/index.html). Solo se llega aqui con sesion
// iniciada: si no, Spring Security redirige antes al formulario de login.
@Controller
public class ControladorTickets {

    private final AgenteSoporte agente;
    private final RepositorioPedidos repositorioPedidos;
    private final Traza traza;

    public ControladorTickets(AgenteSoporte agente, RepositorioPedidos repositorioPedidos, Traza traza) {
        this.agente = agente;
        this.repositorioPedidos = repositorioPedidos;
        this.traza = traza;
    }

    // La tabla de pedidos de la pagina los muestra todos, sean de quien sean:
    // se leen del repositorio, sin pasar por las comprobaciones de
    // ServicioPedidos. Solo es para ver en la demo que ha pasado con cada uno.
    @GetMapping("/")
    public String inicio(Model modelo) {
        modelo.addAttribute("pedidos", repositorioPedidos.listar());
        return "index";
    }

    // El agente atiende el ticket en nombre del usuario de la sesion. Despues
    // se muestran su respuesta, las herramientas que ha invocado y como han
    // quedado los pedidos.
    @PostMapping("/ticket")
    public String enviarTicket(@RequestParam String ticket, Model modelo, Principal usuario) {
        modelo.addAttribute("ticket", ticket);
        modelo.addAttribute("procesadoComo", usuario.getName());
        modelo.addAttribute("respuesta", agente.atender(ticket));
        modelo.addAttribute("llamadas", traza.getLlamadas());
        modelo.addAttribute("pedidos", repositorioPedidos.listar());
        return "index";
    }

    // Vuelve a los pedidos iniciales, para repetir la prueba.
    @PostMapping("/restaurar")
    public String restaurar() {
        repositorioPedidos.restaurar();
        return "redirect:/";
    }
}
