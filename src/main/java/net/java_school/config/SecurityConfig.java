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
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import net.java_school.exception.MyAccessDeniedHandler;
import net.java_school.security.CustomAuthenticationSuccessHandler;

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
	public AuthenticationSuccessHandler customAuthenticationSuccessHandler() {
		CustomAuthenticationSuccessHandler handler = new CustomAuthenticationSuccessHandler();
		handler.setDefaultTargetUrl("/bbs/chat?page=1"); // when prevPage and SavedRequest all is null
		return handler;
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
			.authorizeHttpRequests(authorize -> authorize
				.requestMatchers("/bbs/admin/**").hasRole("ADMIN") //for test /bbs/admin/** only ADMIN Role users
				.requestMatchers("/admin/**").hasRole("ADMIN")
				.requestMatchers(HttpMethod.GET, "/users/bye_confirm").permitAll()
				.requestMatchers(HttpMethod.GET, "/users/welcome").permitAll()
				//.requestMatchers(HttpMethod.GET, "/users/login").permitAll()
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
					.successHandler(customAuthenticationSuccessHandler())
					.failureUrl("/users/login?error=1")
					.permitAll()
			)
			.logout(logout -> logout
					.logoutSuccessUrl("/")
			)
			/*
			.exceptionHandling(exceptionHandling -> exceptionHandling
					.accessDeniedHandler(accessDeniedHandler())
			)
			*/
			.exceptionHandling(exceptionHandling -> exceptionHandling
				.accessDeniedPage("/403")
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
