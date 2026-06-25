package com.smart.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfiguration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration

public class Myconfig   {
	
	  @Bean
	    public UserDetailsService getUserDetailsService() {
	        return new UserDetailsServiceImpl();
	    }
       //Passwords should never be stored directly.
	/*Bad:

admin123

Good:

$2a$10$4M2r7P....

BCrypt converts:

admin123

into a secure hash.*/
	    @Bean
	    public BCryptPasswordEncoder passwordEncoder() {
	        return new BCryptPasswordEncoder();
	    }
	    /*What is Authentication Provider?

It performs authentication.

It checks:

Is user present?
Is password correct?*/
	    @Bean
	    public DaoAuthenticationProvider authenticationProvider() {

	        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(getUserDetailsService());
	        
	        provider.setPasswordEncoder(passwordEncoder());
	      

	        
	        return provider;
	    }
	    
	    //configure method....

	    @Bean
	    public SecurityFilterChain securityFilterChain(HttpSecurity http)
	            throws Exception {

	        http
	            .authorizeHttpRequests(auth -> auth
	            		.requestMatchers(
	            		        "/",
	            		        "/home",
	            		        "/about",
	            		        "/signup",
	            		        "/signin",
	            		        "/do_register",
	            		        "/css/**",
	            		        "/js/**",
	            		         "/image/**"
	            		).permitAll()
	                .requestMatchers("/admin/**").hasRole("ADMIN")
	                .requestMatchers("/user/**").hasRole("USER")
	                .anyRequest().authenticated()
	            )
	            .formLogin(form -> form
	                .loginPage("/signin")//the custom login page
	                .defaultSuccessUrl("/user/index", true)//the landing page after asuccessful login
	                .loginProcessingUrl("/dologin")// the url to submit the username and password
	                // .failureUrl("/login-fail")// the landing page after an unsuccessful login
	                .permitAll()
	            )
	            .logout(logout -> logout
	                .logoutSuccessUrl("/signin?logout")
	            )
	            .csrf(csrf -> csrf.disable());

	        return http.build();
	    }
	    
	}


