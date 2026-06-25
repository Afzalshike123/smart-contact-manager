package com.smart.controller;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.smart.entities.Contact;
import com.smart.entities.User;
import com.smart.helper.Message;
import com.smart.repo.ContactRepository;
import com.smart.repo.UserRepository;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
					/*UserController uese the 

					Handles pages that require login:*/
@Controller
@RequestMapping("/user")
public class UserController {
	@Autowired
	private BCryptPasswordEncoder passwordEncoder;
	@Autowired
	private UserRepository userrepository;
	@Autowired
	private ContactRepository contactrepository;
	// add common data
	@ModelAttribute
	 public void AddCommonData( Model model,Principal principal) {
		 String  userName=principal.getName();
		 System.out.println("USERNAME:"+userName);
		 // to fetch the data using interface repository to the all data
		  User user= this.userrepository.getUserByUserName(userName);
		  System.out.println("USER"+user);
		System.out.println("dashboard is running");
		model.addAttribute("user", user);
		 
	 }
	
	
	//dashboard home 
	@RequestMapping("/index")		// principal is used for the  get the details from the logged-in user
	public String dashboard(Model model,Principal principal) {
		model.addAttribute("title", "User dshboard");
		return "normal/user_dashboard";
	}
	//open add form handler
	@GetMapping("/add-contact")
	public String OpenAddContactForm(Model model) {
	 model.addAttribute("title", "Add Contact");
	 model.addAttribute("contact", new Contact());
		
		return "normal/user_contact_form";
	}
	//processing add contact form 
	@PostMapping("/process-contact")
	public String processContact(@Valid @ModelAttribute Contact contact,BindingResult result
			, @RequestParam("profileImage") MultipartFile file,/*What is MultipartFile?
MultipartFile is a Spring interface used to receive uploaded files from an HTML form.
When a user selects an image, PDF, document, etc., 
and submits the form, Spring stores that uploaded file inside a MultipartFile object.*/
			Principal principal,HttpSession session,Model model ) {
		if(result.hasErrors()) {
			System.out.println("validation Error");
			model.addAttribute("contact",contact);
			return "normal/user_contact_form";
		}
		try {
		String name = principal.getName();
		 User user= this.userrepository.getUserByUserName(name);
		  
		 //processing and uploading file...
		 if(file.isEmpty()) {
			 //if the file is empty then try our message
			 System.out.println("file  is empty");
			 contact.setImage("contact.jpeg");
		 }
		 else {
			 //file the file to folder and update  the name to coantact
			 contact.setImage(file.getOriginalFilename());
			 File saveFile = new ClassPathResource("static/image").getFile();
			 Path path = Paths.get(saveFile.getAbsolutePath()+File.separator+file.getOriginalFilename());
			 Files.copy(file.getInputStream(),path,StandardCopyOption.REPLACE_EXISTING);
			 System.out.println("Image is Uploaded");
		 }
		 
		 contact.setUser(user);
		 user.getC().add(contact);
		this.userrepository.save(user);
		System.out.println("Added  to the database");
		//message success......
		session.setAttribute("message",new Message("Your contact is added !! And more...","success"));
		 
		
		 System.out.println("DATa"+contact);
		}
		catch(Exception e) {
			System.out.println("ERROR"+e.getMessage());
			e.printStackTrace();
			//message success......
			session.setAttribute("message",new Message("Some thing went wrong !! Try again..","danger"));
			
		}
		return "normal/user_contact_form";
	}

	//showing contact handler
	//per page = 5[n]
	//current page =0[page]
	@GetMapping("/show-contacts/{page}")
	public String ShowContact(@PathVariable("page") Integer page,Model model,Principal principal) {
		//contact ki list ko bhejni hai
		 String userName=principal.getName();
	 User	user=this. userrepository.getUserByUserName(userName);
	 //current page- page
	 //contact per   page-5
	 PageRequest pageable=PageRequest.of(page,5);
	  System.out.println("User Name = " + userName);
	    System.out.println("User ID = " + user.getId());
	    Page<Contact> contacts =
	            this.contactrepository.findContactsByUser(user.getId(), pageable);
	  //System.out.println("Contacts Size = " + contacts.size());
	  for(Contact c : contacts.getContent()) {
	        System.out.println(c.getName());
	    }
	  model.addAttribute("currentPage",page);
	  model.addAttribute("totalPages", contacts.getTotalPages());

	    model.addAttribute("contacts", contacts);
	//  model.addAttribute("contacts", contacts);
	  
	  
		 model.addAttribute("title", "view Contact");
		return "normal/show_contacts";
	}
	//showing particular contact details
	@GetMapping("/{cid}/contact")
	public String showContactDetails(@PathVariable("cid") Integer cid,Model model,Principal principal) {
		System.out.println("cid"+cid);
		Optional<Contact> contact1 = this.contactrepository.findById(cid);
		Contact contact = contact1.get();
		String userName = principal.getName();
		User user = this.userrepository.getUserByUserName(userName);
		 if(user.getId()==contact.getUser().getId()) {
			 model.addAttribute("contact", contact);
				
		 }
		return "normal/contact_detail";
	}
	//delete contact handler
	@GetMapping("/delete/{cid}")
	public String DeleteContact(@PathVariable("cid") Integer cid,Model model,Principal principal,HttpSession session) {
		String userName = principal.getName();
		User user = this.userrepository.getUserByUserName(userName);
		Optional<Contact> contact2 = this.contactrepository.findById(cid);
		Contact  contact3 = contact2.get();
		Contact contact = contact2.get();
		if(user.getId()==contact.getUser().getId()) {

			 this.contactrepository.delete(contact);

			session.setAttribute("message",new Message("contact deleted successfully...","success"));
		}
		return"redirect:/user/show-contacts/0";
	}
	//open update from handler
	@PostMapping("/update-contact/{cid}")
	public String updateForm(@PathVariable("cid") Integer cid,Model model) {
		Contact contact = this.contactrepository.findById(cid).get();
		model.addAttribute("contact", contact);
		model.addAttribute("title","update contact");
		return "normal/update_form";
	}

	//update contact handler
	@PostMapping("/process-update")
	public String updateHandler(@ModelAttribute Contact contact ,@RequestParam("profileImage") MultipartFile file, Model model ,HttpSession session,Principal principal) {
		try {
			
			//old contact details
			Contact oldcontact =
				    this.contactrepository.findById((int) contact.getCid()).get();
			//image..
			if(!file.isEmpty()) {
				//delete old photo
				
				
				// Delete old photo
				if (oldcontact.getImage() != null &&
				    !oldcontact.getImage().equals("default.png")) {

				    File deleteFile = new ClassPathResource("static/image").getFile();

				    File oldFile = new File(deleteFile, oldcontact.getImage());

				    if (oldFile.exists()) {
				        oldFile.delete();
				        System.out.println("Old image deleted successfully");
				    }
				}
//				 
				//update new photo
				 File saveFile = new ClassPathResource("static/image").getFile();
				 Path path = Paths.get(saveFile.getAbsolutePath()+File.separator+file.getOriginalFilename());
				 Files.copy(file.getInputStream(),path,StandardCopyOption.REPLACE_EXISTING);
				 contact.setImage(file.getOriginalFilename());
				
			}
			else {
				contact.setImage(oldcontact.getImage());
			}
			User user = this.userrepository.getUserByUserName(principal.getName());
			contact.setUser(user);
			this.contactrepository.save(contact);
			session.setAttribute("message",new Message("Your Contact is Update...","success"));
			
		}
		catch(Exception e) {
			e.printStackTrace();
		}
		
		
		
		
		System.out.println("contact name "+contact.getName());
		
		System.out.println("contact id "+contact.getCid());
		return "redirect:/user/" + contact.getCid() + "/contact";
		
	}
	//your profile handler
	@GetMapping("/profile")
	public String yourProfile(Model model) {
		model.addAttribute("title"," profile page");
		return "normal/profile";
	}
	//for the setting handler
	@GetMapping("/settings")
	public String openSettings(Model model) {
		model.addAttribute("title","settings");
		return "normal/settings";
	}
	//changing password
	@GetMapping("/change-password")
	public String openChangePasswordPage(Model model) {
	    model.addAttribute("title", "Change Password");
	    return "normal/change_password";
	}
	//handlling the password
	@PostMapping("/change-password")
	public String changePassword(
	        @RequestParam("oldPassword") String oldPassword,
	        @RequestParam("newPassword") String newPassword,
	        @RequestParam("confirmPassword") String confirmPassword,
	        Principal principal,
	        HttpSession session) {

	    String userName = principal.getName();

	    User currentUser =
	            this.userrepository.getUserByUserName(userName);

	    // Check old password
	    if (!passwordEncoder.matches(
	            oldPassword,
	            currentUser.getPassword())) {

	        session.setAttribute("message",
	                new Message("Old Password is incorrect !!",
	                        "danger"));

	        return "redirect:/user/change-password";
	    }

	    // Check confirm password
	    if (!newPassword.equals(confirmPassword)) {

	        session.setAttribute("message",
	                new Message("Passwords do not match !!",
	                        "danger"));

	        return "redirect:/user/change-password";
	    }

	    // Save new password
	    currentUser.setPassword(
	            passwordEncoder.encode(newPassword));

	    this.userrepository.save(currentUser);

	    session.setAttribute("message",
	            new Message("Password changed successfully !!",
	                    "success"));

	    return "redirect:/user/change-password";
	}
	//delete-account handler
	@GetMapping("/delete-account")
	public String deleteAccountPage(Model model) {

	    model.addAttribute("title", "Delete Account");

	    return "normal/delete_account";
	}
	//delete account logic
	@PostMapping("/delete-account")
	public String deleteAccount(
	        Principal principal,
	        HttpSession session) {

	    String userName = principal.getName();

	    User user =
	            userrepository.getUserByUserName(userName);

	    userrepository.delete(user);

	    session.invalidate();

	    return "redirect:/";
	}
	//deleting confirm
	@GetMapping("/delete-account-confirm")
	public String deleteAccountConfirm(
	        Principal principal,
	        HttpSession session) {

	    String userName = principal.getName();

	    User user = this.userrepository.getUserByUserName(userName);

	    this.userrepository.delete(user);

	    session.invalidate();

	    return "redirect:/";
	}
	
	
	

}
