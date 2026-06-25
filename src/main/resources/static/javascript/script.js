console.log("this is a script file")
 const toggleSidebar =()=>{
	//$  select the html element whose class is sidebar
	//is() checks a condition if there then true or flase
	if($(".sidebar").is(":visible")){
		 				//Hide Sidebar
		$(".sidebar").css("display","none");
		$(".content").css("margin-left","0%");
		
	}
	else{				//shows an element
		$(".sidebar").css("display","block");
			$(".content").css("margin-left","20%");
		
	}
 };