package org.ani.SpringSecurityEX.filter;

import java.io.IOException;

import org.ani.SpringSecurityEX.service.MyUserDetailsService;
import org.springframework.context.ApplicationContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class JwtFilter extends OncePerRequestFilter
{
	
	@Autowired
	private JwtService jwtService;
	
	@Autowired
	private ApplicationContext context;

	@Override
	protected void doFilterInternal(HttpServletRequest request, 
			HttpServletResponse response, 
			FilterChain filterChain)
			throws ServletException, IOException 
	{
		String authHeader = request.getHeader("Authorization");
		String token = null;
		String userName = null;
		
		
		if(authHeader != null && authHeader.startsWith("Bearer ")) {
			token = authHeader.substring(7);
			userName = jwtService.extractUsername(token);
		}
		
		//Validating token
		if(userName != null && SecurityContextHolder.getContext().getAuthentication() == null)
		{
			UserDetails details = context
					               .getBean(MyUserDetailsService.class)
					               .loadUserByUsername(userName);
			
			
			if(jwtService.validateToken(token,details))
			{
				UsernamePasswordAuthenticationToken authToken = new 
						UsernamePasswordAuthenticationToken(details, null);
				
				authToken.setDetails(new WebAuthenticationDetails(request));
				SecurityContextHolder.getContext().setAuthentication(authToken);
			}
		}
		filterChain.doFilter(request, response);
	}

}
