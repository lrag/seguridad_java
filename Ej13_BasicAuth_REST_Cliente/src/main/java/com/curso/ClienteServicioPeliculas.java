package com.curso;

import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

//Cliente stand alone hecho con el RestClient de Spring. No arranca Spring, es un main normal
public class ClienteServicioPeliculas {

	public static void main(String[] args) {
		try {

			RestClient client = RestClient.builder()
					//metemos la autenticación: "Authorization: Basic base64(a:a)" en todas las peticiones
					.defaultHeaders(headers -> headers.setBasicAuth("a", "a"))
					.build();

			//Invocamos al método get del recurso al que queremos acceder, que nos retornará un JSON
			ResponseEntity<String> response = client
					.get()
					.uri("http://localhost:8080/servicios/peliculas")
					.accept(MediaType.APPLICATION_JSON)
					.retrieve()
					//Por defecto RestClient lanza una excepción con los 4xx y 5xx. Así comprobamos nosotros el estado
					.onStatus(HttpStatusCode::isError, (request, respuesta) -> { })
					.toEntity(String.class);

			//Si el estado es distinto a 200 algo mal a ocurrido
			if (response.getStatusCode().value() != 200) {
				throw new RuntimeException("Failed : HTTP error code : " + response.getStatusCode().value());
			}

			//obtenemos el cliente en json
			String output = response.getBody();

			System.out.println("Resultado del servidor.... \n");
			System.out.println(output);

		} catch (Exception e) {

			e.printStackTrace();

		}

	}
}
