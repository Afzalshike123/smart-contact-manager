package com.smart.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.smart.entities.Contact;
import com.smart.entities.User;
import com.smart.helper.Message;
import com.smart.repo.UserRepository;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller

public class HomeController {
	@Autowired
	private BCryptPasswordEncoder passwordEncoder;
	@Autowired
	private UserRepository userrepository;
	@GetMapping("/test")
	@ResponseBody
	public String test() {
		User user = new User();
		user.setName("shaik afzal");
		 
		user.setEmail("afzalrct5@gmail.com");
		Contact contact=new Contact();
		contact.setName("ali");
		contact.setUser(user);
		 
		//in the user entity have the conatct list so, here 
		// we add  the contact  or remove the contact 
		user.getC().add(contact);
		userrepository.save(user);
		System.out.println("it is working");
		return "working correctly now";
		}
	//start here
	@GetMapping("/home")
	public String home(Model model) {
		model.addAttribute("title", "Home page");
		System.out.println("this is a  running now");
		return "home";
	}
	@GetMapping("/about")
	public String about(Model model) {
		model.addAttribute("title", "about page");
		System.out.println("this is a  running now");
		return "about";
	}
	@GetMapping("/signup")
	public String signup(Model model) {
		model.addAttribute("user", new User());
		model.addAttribute("title", " Register-Smart Contact Manager");
		System.out.println("this is a  running now");
		return "signup";
	}
	//handler for the register user	
	//HttpSession is used to store data for a particular user across multiple requests.
//For example, in your Smart Contact Manager project, after a user signs up or logs in, you may want to show a message like:
	//"Registration Successful!" like that for the session
	@PostMapping("/do_register")
	public String registerUser(@Valid @ModelAttribute("user") User user,BindingResult r,@RequestParam(value="agreement",defaultValue="false") boolean agreement,Model model,HttpSession session ) {
		// for the  error message if the error is occured it will throw the message and send to the catch block
		// then the catch will execute if no error then try will execute .
		try {
			if(!agreement) {
				System.out.println("you have not agreed the terms and conditions");
				throw new Exception("you have not agreed the terms and conditions");
			}
			if(r.hasErrors()) {
				System.out.println("ERROR"+r.toString());
				model.addAttribute("user", user);
				return "signup";
			}
			
			
			user.setRole("ROLE_USER");
			user.setEnabled(true);
			user.setImageUrl("default.png");
			user.setPassword(passwordEncoder.encode(user.getPassword()));
			System.out.println("Agreement"+agreement);
			System.out.println("User"+user);
		  User result=this.userrepository.save(user);
		  // if the every thing is write the message will be show 
		  model.addAttribute("user", new User());
		  session.setAttribute("message", new Message(" successfully Registered !!" ,"alert-success"));
			return "signup";
		  
			
		}
		catch(Exception e) {
			e.printStackTrace();
			model.addAttribute("user", user);
			session.setAttribute("message", new Message("something went wrong !!"+e.getMessage(),"alert-danger"));
			
			return "signup";
		}
	}
	//handler for the custom login  controller
	@GetMapping("/signin")
	 public String customLogin(Model m){
		m.addAttribute("title", "Login page");
		 return "login";
	 }
	 


} 