package org.ani.SpringSecurityEX.service;

import org.ani.SpringSecurityEX.model.User;
import org.ani.SpringSecurityEX.model.UserPrinciple;
import org.ani.SpringSecurityEX.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class MyUserDetailsService implements UserDetailsService 
{
	@Autowired
	private UserRepository userRepo;
	
	@Autowired
	private JWTService jwtService;
	
	@Autowired
	@Lazy
	private AuthenticationManager authManager;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException 
	{
		User user = userRepo.findByUsername(username);
		
		//if user not found
		if(user == null)
		{
			System.out.println("No User Found!.");
			throw new UsernameNotFoundException("No Such User Found!.");
		}
		
		
		return new UserPrinciple(user);
	}
	
	//This method implementing for bcrypt password
	BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);
	
	
	public User register(User user)
	{
		user.setPassword(encoder.encode(user.getPassword()));
		return userRepo.save(user);
	}
	
	
	//Verify username and password with the help of jwt token
	public String verify(User user)
	{
		Authentication authentication =   
				authManager.authenticate(new UsernamePasswordAuthenticationToken
						(user.getUsername(), user.getPassword()));
		
		if(authentication.isAuthenticated())
		{
			return jwtService.getToken(user.getUsername());
		}
		
		return "Fail";
	}
	

}
