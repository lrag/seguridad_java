package com.curso.filtro;
import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;

//Añade el atributo SameSite a las cookies que crea la aplicación con addCookie (galletilla)
//La cookie de sesión no pasa por addCookie (la crea Tomcat): su SameSite se configura en OyenteContexto
@WebFilter("/*")
public class SameSiteFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        /*
        Atributo same site

        strict: No se envía en peticiones POST y GET iniciadas por terceros. Tampoco en iframes.
        lax   : No se envía en peticiones POST iniciadas por terceros. Tampoco en iframes.
        none  : Se envía donde haga falta...
        */

        //Todo se prepara ANTES del doFilter: las cookies todavía no existen (las crearán los
        //servlets más adelante), así que envolvemos la respuesta y le ponemos el atributo a cada
        //cookie en el momento en que alguien la añade. No dependemos de si la respuesta ya se ha
        //enviado (commit) cuando la cadena vuelve a este filtro
        HttpServletResponseWrapper respuestaSameSite = new HttpServletResponseWrapper((HttpServletResponse) response) {
            @Override
            public void addCookie(Cookie cookie) {
                if (cookie.getAttribute("SameSite") == null) {
                    cookie.setAttribute("SameSite", "Lax"); //Servlet 6
                }
                super.addCookie(cookie);
            }
        };

        chain.doFilter(request, respuestaSameSite);
    }

    @Override
    public void destroy() {
        // Método de destrucción del filtro (opcional)
    }
}
