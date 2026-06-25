package com.smart.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.smart.entities.User;

public  interface  UserRepository extends JpaRepository<User,Integer>{
	/*  The getUserByUserName() method is used to retrieve a user from the database based on the email address 
	 * entered during login. Spring Security calls this method inside UserDetailsService to load the user's details such as email, 
	 * password, and role for authentication.
	 *  The @Param("email") annotation binds the method parameter to the :email placeholder in the JPQL query.*/	   
	//This method is used to fetch a user from the database using the email address.
	 @Query("select u from User u where u.email=:email")
	public User getUserByUserName(@Param("email") String email);
}
