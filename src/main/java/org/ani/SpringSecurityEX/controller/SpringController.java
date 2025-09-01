package org.ani.SpringSecurityEX.controller;

import java.util.ArrayList;
import java.util.List;

import org.ani.SpringSecurityEX.dummyModel.Student;
import org.ani.SpringSecurityEX.model.User;
import org.ani.SpringSecurityEX.service.MyUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/security")
public class SpringController 
{
	
	@Autowired
	private MyUserDetailsService service;
	
	
	//Student List to store Temporary records
	List<Student> studentList = new ArrayList<Student>(List.of(
			new Student(1,"Rahul",98),
			new Student(2,"Sumit",54)));
	
	
	@GetMapping("/")
	public String getDetail(HttpServletRequest request)
	{
		return "Welcome to Spring Boot Security." + request.getSession().getId();
	}
	
	@GetMapping("/student")
	public List<Student> getAllStudent()
	{
		return studentList;
	}
	
	
	@PostMapping()
	public Student addStudent(@RequestBody Student student)
	{
		studentList.add(student);
		return student;
	}
	
	@PostMapping("/register")
	public User register(@RequestBody User user)
	{
		return service.register(user);
	}
	
	/*
	 * If I want to add data into spring security project so to add we have to use csrf token
	 * other wise it will not add and give us 401 unauthorized error.
	 */
	
	@GetMapping("/csrf")
	public CsrfToken getCsrfToken(HttpServletRequest request)
	{
		return (CsrfToken)request.getAttribute("_csrf");
	}
	
	//Method Related JWT Token
	@PostMapping("/login")
	public String login(@RequestBody User user)
	{
		
		return service.verify(user);
	}

}
