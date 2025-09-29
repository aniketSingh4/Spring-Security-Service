package org.ani.SpringSecurityEX.config;

import org.ani.SpringSecurityEX.filter.JwtFilter;
import org.ani.SpringSecurityEX.service.MyUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig 
{
	@Autowired
	private UserDetailsService userDetailsService;
	
	@Autowired
	private JwtFilter jwtFilter;
	
	
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception
	{
		return 
			 http
			.csrf(customizer -> customizer.disable())
			.authorizeHttpRequests(request-> request
            .requestMatchers("register","login")
            .permitAll()
            .anyRequest().authenticated())//Restricted for login
			.formLogin(Customizer.withDefaults())//Allow login on browser
			.httpBasic(Customizer.withDefaults())//Allow login from postman
		
			//It create new session for every login request.
			.sessionManagement(session-> session
					.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
			.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)			.build();//It by-pass security for every request
	}
	
	//Hard Coded Username and Password
//	@Bean
//	public UserDetailsService userDetailsService()
//	{
//		UserDetails user1 = User
//				.withDefaultPasswordEncoder()
//				.username("telusko")
//				.password("t@123")
//				.roles("ADMIN")
//				.build();
//		
//		UserDetails user2 = User
//				.withDefaultPasswordEncoder()
//				.username("aniket")
//				.password("a@123")
//				.roles("USER")
//				.build();
//		
//		
//		return new InMemoryUserDetailsManager(user1, user2);
//	}
	
	
	
	//Security with User details(username and password) from db.
	@Bean
	public AuthenticationProvider authenticationProvider()
	{
		DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
		
		//If we don't want to use password encoder
		//provider.setPasswordEncoder(NoOpPasswordEncoder.getInstance());
		provider.setPasswordEncoder(new BCryptPasswordEncoder(12));
		provider.setUserDetailsService(userDetailsService);
		return provider;
	}
	
	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception
	{
		return config.getAuthenticationManager();
	}

}
