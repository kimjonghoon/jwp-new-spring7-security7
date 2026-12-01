package net.java_school.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;

import net.java_school.exception.MyAccessDeniedHandler;

import javax.sql.DataSource;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.jdbc.JdbcDaoImpl;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
	
	private final DataSource dataSource;

	public SecurityConfig(DataSource dataSource) {
		this.dataSource = dataSource;
	}
	
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
	
	@Bean
	public UserDetailsService userDetailsService() {
		JdbcDaoImpl jdbcDao = new JdbcDaoImpl();
		jdbcDao.setDataSource(dataSource);
		jdbcDao.setUsersByUsernameQuery("SELECT email as username, passwd as password, 1 as enabled FROM member WHERE email = ?");
		jdbcDao.setAuthoritiesByUsernameQuery("SELECT email as username, authority FROM authorities WHERE email = ?");
		return jdbcDao;
	}

	@Bean
	public AccessDeniedHandler accessDeniedHandler() {
		return new MyAccessDeniedHandler();
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
			.authorizeHttpRequests(authorize -> authorize
				//for test /bbs/admin/** only ADMIN Role users
				.requestMatchers("/bbs/admin/**").hasRole("ADMIN")
				.requestMatchers("/admin/**").hasRole("ADMIN")
				.requestMatchers(HttpMethod.GET, "/users/bye_confirm").permitAll()
				.requestMatchers(HttpMethod.GET, "/users/login").permitAll()
				.requestMatchers(HttpMethod.GET, "/users/welcome").permitAll()
				.requestMatchers(HttpMethod.GET, "/users/signUp").permitAll()
				.requestMatchers(HttpMethod.POST, "/users/signUp").permitAll()
				.requestMatchers("/users/**").authenticated()
				.requestMatchers(HttpMethod.GET, "/bbs/**").permitAll()
				.requestMatchers("/bbs/**").authenticated()
				.anyRequest().permitAll()
			)
			.formLogin(form -> form
					.loginPage("/users/login")
					.loginProcessingUrl("/login")
					.defaultSuccessUrl("/bbs/chat?page=1")
					.failureUrl("/users/login?error=1")
			)
			.logout(logout -> logout
					.logoutSuccessUrl("/")
			)
			.exceptionHandling(exceptionHandling -> exceptionHandling
					.accessDeniedHandler(accessDeniedHandler())
			)
			.sessionManagement(session -> session
					.sessionConcurrency(concurrency -> concurrency
							.maximumSessions(1)
							.maxSessionsPreventsLogin(true)
					)
			);
			
		return http.build();
	}
}
