package expedientesx.cfg;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
public class ConfiguracionSpringSecurity {

	@Bean
	UserDetailsService userDetailsService() {
	    InMemoryUserDetailsManager manager = new InMemoryUserDetailsManager();
	    manager.createUser(User.withUsername("Fernando").password("{noop}1234").roles("AGENTE").build());
	    manager.createUser(User.withUsername("Mulder").password("{noop}fox").roles("AGENTE_ESPECIAL").build());
	    manager.createUser(User.withUsername("Scully").password("{noop}dana").roles("AGENTE_ESPECIAL").build());
	    manager.createUser(User.withUsername("Skinner").password("{noop}walter").roles("DIRECTOR").build());
	    return manager;
	}
	
	@Bean
	SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		
		http
	    .authorizeHttpRequests( auth -> auth
	        .requestMatchers(AntPathRequestMatcher.antMatcher("/paginas/*")).permitAll()
	        .requestMatchers(AntPathRequestMatcher.antMatcher("/css/*")).permitAll()
	        .requestMatchers(AntPathRequestMatcher.antMatcher("/imagenes/*")).permitAll()
	        .requestMatchers(AntPathRequestMatcher.antMatcher("/**")).hasRole("AGENTE_ESPECIAL")
			//.requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, "/clasificar")).hasRole("DIRECTOR")
	        //.requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, "/desclasificar/*")).hasAnyRole("DIRECTOR", "AGENTE_ESPECIAL")
	    );

		http.formLogin(form -> form
			.loginPage("/paginas/nuestro-login.jsp")
			//.loginProcessingUrl("/login") //Si no se indica, se utilizará POST /paginas/nuestro-login.jsp
			//.usernameParameter("login")
			//.passwordParameter("pw")
			.failureUrl("/paginas/nuestro-login.jsp?login_error"));
	
		http.logout(logout -> logout
				.logoutUrl("/logout")
				.logoutSuccessUrl("/paginas/desconectado.jsp"));

		http.csrf(csrf -> csrf.disable());
	
		return http.build();
	}
	
}

//@Component
class CustomUserDetailsService implements UserDetailsService {

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		// TODO Auto-generated method stub
		return null;
	}
	
}




