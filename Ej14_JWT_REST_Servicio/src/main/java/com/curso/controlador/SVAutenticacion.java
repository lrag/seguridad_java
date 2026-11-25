package com.curso.controlador;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.curso.modelo.entidad.Usuario;
import com.curso.util.CriptografiaUtil;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;


//http://localhost:8080/SVAutenticacion
@WebServlet("/SVAutenticacion")
public class SVAutenticacion extends HttpServlet {
	private static final long serialVersionUID = 1L;

    public SVAutenticacion() {
        super();
    }

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
	}

	/*
	POST /SVAutenticacion
	CT: form/www-url-encoded
	------------------------
	username=aa&password=bb
	*/
	
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		String login = request.getParameter("username");
		String pw    = request.getParameter("password");
		
		System.out.println(login+","+pw);
		
		Connection cx = null;
		try {
			Class.forName("org.h2.Driver");
			cx = DriverManager.getConnection("jdbc:h2:c:/H2/bbdd_seguridad","sa","");

			PreparedStatement pst = cx.prepareStatement("select * from usuario where login=? and pw=?");
			pst.setString(1, login);
			pst.setString(2, pw);
			ResultSet rs = pst.executeQuery();

			if(rs.next()){
				
				Usuario usuario = new Usuario(
						rs.getInt("id"),
						rs.getString("nombre"),
						rs.getString("login"),
						null, //rs.getString("pw"),
						rs.getString("rol")
					); 
				byte[] clave = CriptografiaUtil.clave.getBytes();
	            String token = Jwts.builder()
	                .signWith(Keys.hmacShaKeyFor(clave), SignatureAlgorithm.HS512)
	                .setHeaderParam("typ", "JWT")
	                .setIssuer("servicio-peliculas")
	                .setAudience("aplicacion-web-peliculas")
	                .setSubject(usuario.getLogin())
	                .setIssuedAt(new Date(System.currentTimeMillis()))
	                .setExpiration(new Date(System.currentTimeMillis() + 86_400_000)) //Un día
	                .claim("rol", usuario.getRol())
	                .compact();
	            response.addHeader("Authorization", "Bearer " + token);
	            
	            /*
	            
	            Este proyecto devuelve el JWT asi:
	            
	            200 OK
	            Authorization: Bearer 45yhfb57fh5487fdhrturud4=.xdnvnnnfbhbhbfrbhbhjvjhbhjfbhbhfhbhbr.fgej5jdjwejfjxj65jdjwjc

				Así mola más:
				
				200 OK
				ContentType: application/json
				-----------------------------
				{
					"JWT" : "45yhfb57fh5487fdhrturud4=.xdnvnnnfbhbhbfrbhbhjvjhbhjfbhbhfhbhbr.fgej5jdjwejfjxj65jdjwjc",
					"usuario" : {
						"username" :
						"preferencias" :
						"roles" : 
					}				
				}
	           	*/
	           				
			} else {
				response.sendError(401,"Credenciales incorrectas");
			}
			
		} catch (SQLException e) {
			e.printStackTrace();
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		} finally {
			try {
				cx.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}

}
