package com.smart.helper;

public class Message {
	
	//Instead of storing a plain string in the session:
	//like session.setAttribute("message", "Registration Successful");
	//you can store both the message text and its type:
	//session.setAttribute("message",
   // new Message("Successfully Registered !!", "alert-success"));
	// content is Stores the actual message.
	private String content;
	//Stores the message type (usually a Bootstrap CSS class).
	//Examples:
//	"alert-success"  // Green message
//	"alert-danger"   // Red message
//	"alert-warning"  // Yellow message
	private String type;
	public Message(String content, String type) {
		super();
		this.content = content;
		this.type = type;
	}
	public String getContent() {
		return content;
	}
	public void setContent(String content) {
		this.content = content;
	}
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	

}
