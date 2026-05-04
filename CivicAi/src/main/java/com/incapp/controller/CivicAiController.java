package com.incapp.controller;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.incapp.entity.Citizen;
import com.incapp.entity.Complaint;
import com.incapp.entity.Officer;
import com.incapp.service.AIResponse;
import com.incapp.service.AIService;
import com.incapp.service.CitizenService;
import com.incapp.service.ComplaintService;
import com.incapp.service.OfficerService;

import jakarta.servlet.http.HttpSession;


@Controller
public class CivicAiController {

	@Autowired
	private CitizenService citizenService;
	@Autowired
	private ComplaintService complaintService;
	@Autowired
	private OfficerService officerService;
	@Autowired
	private AIService aiService;


	@GetMapping("/")
	public String home() {
		return "index";
	}
	@GetMapping("/citizen_register")
	public String citizenRegister() {
		return "citizen_register";
	}
    
	@PostMapping("/register")
	public String register(@ModelAttribute Citizen citizen,@RequestParam String fname,@RequestParam String lname,@RequestParam String password,RedirectAttributes ra) {
		citizen.setName(fname+" "+lname);
		if(citizenService.save(citizen,password)) {
			ra.addFlashAttribute("success", "Registration successful");
			return "redirect:/civic_login";
		}else {
			ra.addFlashAttribute("msg", "Citizen Already Exist!");
			return "redirect:/citizen_register";
		}
	}  
    @GetMapping("/admin/OfficerStatus")
    public String officerStatus(@RequestParam Long id,RedirectAttributes ra) {
    	officerService.updateStatus(id);
		ra.addFlashAttribute("success", "Officer Status Updated!");
        return "redirect:/admin/officers";
    }
	@PostMapping("/admin/officers/save")
	public String saveOfficer(@ModelAttribute Officer officer,RedirectAttributes ra) {
		if(officerService.save(officer)) {
			ra.addFlashAttribute("success", "Registration successful");
			return "redirect:/admin/officers";
		}else {
			ra.addFlashAttribute("error", "Officer Already Exist!");
			return "redirect:/admin/officers";
		}
	}
	@GetMapping("/reset_password")
    public String resetPassword(@RequestParam String token, RedirectAttributes ra) {
    	String email=citizenService.validateToken(token);
		if(email==null) {
			ra.addFlashAttribute("error", "Invalid or Expired token.");
			return "redirect:/civic_login";
		}
        return "reset_password";
    }
	@PostMapping("/forgotPassword")
	public String forgotPassword(@RequestParam String email,RedirectAttributes ra) {
		if(citizenService.resetPassword(email)) {
			ra.addFlashAttribute("success", "Reset Link Mail Sent Success");
		}else {
			ra.addFlashAttribute("error", "Email ID Not Registered!");
		}
		return "redirect:/civic_login";
	} 
	@PostMapping("/updatePassword")
	public String updatePassword(@RequestParam String password,@RequestParam String token, RedirectAttributes ra) {
		String email=citizenService.validateToken(token);
		if(email==null) {
			ra.addFlashAttribute("error", "Invalid or Expired token.");
			return "redirect:/civic_login";
		}
		if(citizenService.updatePassword(email, password)) {
			ra.addFlashAttribute("success","Password updated!");
		}else {
			ra.addFlashAttribute("error","User Not Found!");
		}
		return "redirect:/civic_login";
	} 
	@PostMapping("/citizen/complaints/ai_analysis")
	public String complaintsAnalysis(@RequestParam String description,HttpSession session) {
		AIResponse aiResponse= aiService.classifyComplaint(description);
		session.setAttribute("aiResponse",aiResponse);
		return "redirect:/citizen/complaint-submit";
	} 
	@PostMapping("/citizen/complaints/save")
	public String saveComplaint(@RequestParam String title,@RequestParam String area,@RequestParam Double latitude,@RequestParam Double longitude,@RequestPart(name = "photo1",required = false) MultipartFile photo1,@RequestPart(name = "photo2",required = false) MultipartFile photo2,HttpSession session,RedirectAttributes ra) {
		AIResponse aiResponse= (AIResponse)session.getAttribute("aiResponse");
		String email=(String)session.getAttribute("email");
		if(complaintService.saveComplaint(aiResponse,email,title, area, latitude, longitude,photo1,photo2)) {
			ra.addFlashAttribute("success","Compliant Submitted!");
		}else {
			ra.addFlashAttribute("error","Compliant NOT Submitted!");
		}
		return "redirect:/citizen/complaint-submit";
	} 
    @GetMapping("/officer/ComplaintResolved")
    public String officerMyComplaint(@RequestParam Long id) {
    	complaintService.updateStatus(id,"Solved");
        return "redirect:/officer/my-complaint";
    }
    @GetMapping("/admin/ComplaintDetails")
    public String adminComplaintDetails(@RequestParam Long id,Model m) {
    	Complaint complaint=complaintService.getComplaintById(id);
    	if(complaint==null) {
    		return "redirect:/admin/complaints";
    	}
    	m.addAttribute("complaint",complaint );
        return "admin/complaint-details";
    }
    @GetMapping("/citizen/ComplaintDetails")
    public String citizenComplaintDetails(@RequestParam Long id,Model m) {
    	Complaint complaint=complaintService.getComplaintById(id);
    	if(complaint==null) {
    		return "redirect:/citizen/my-complaint";
    	}
    	m.addAttribute("complaint",complaint );
        return "citizen/complaint-details";
    }
    @GetMapping("/officer/ComplaintDetails")
    public String officerComplaintDetails(@RequestParam Long id,Model m) {
    	Complaint complaint=complaintService.getComplaintById(id);
    	if(complaint==null) {
    		return "redirect:/officer/my-complaint";
    	}
    	m.addAttribute("complaint",complaint );
        return "officer/complaint-details";
    }
	@PostMapping("/officer/complaints/update")
	public String updateComplaint(@RequestParam LocalDate expected , @RequestParam String remark,@RequestParam Long id,@RequestPart(name = "photo1",required = false) MultipartFile photo1,@RequestPart(name = "photo2",required = false) MultipartFile photo2,RedirectAttributes ra) {
		if(complaintService.updateComplaint(expected,remark,id,photo1,photo2)) {
			complaintService.updateStatus(id,"Progress");
			ra.addFlashAttribute("success","Compliant Updated!");
		}else {
			ra.addFlashAttribute("error","Compliant NOT Updated!");
		}
		return "redirect:/officer/ComplaintDetails?id="+id;
	} 
	@GetMapping("/update/photo/{id}/{type}")
	@ResponseBody
	public ResponseEntity<byte[]> getUpdatePhoto(@PathVariable Long id, @PathVariable String type) {
	    byte[] image = complaintService.getUpdatePhoto(id, type);
	    if (image == null) {
	        return ResponseEntity.notFound().build();
	    }
	    return ResponseEntity.ok()
	            .header("Content-Type", "image/jpeg") // or detect dynamically
	            .body(image);
	}
	@PostMapping("/citizen/profile/update")
	public String updateCitizenProfile(@RequestParam String name,@RequestParam String phone,@RequestParam String address,HttpSession session, RedirectAttributes ra) {
		String email=(String)session.getAttribute("email");
		citizenService.updateCitizenProfile(email,name,phone,address);
		ra.addFlashAttribute("success","Profile Updated!");
		return "redirect:/citizen/home";
	} 
	@PostMapping("/officer/profile/update")
	public String updateOfficerProfile(@RequestParam String name,@RequestParam String phone,HttpSession session, RedirectAttributes ra) {
		String email=(String)session.getAttribute("email");
		citizenService.updateOfficerProfile(email,name,phone);
		ra.addFlashAttribute("success","Profile Updated!");
		return "redirect:/officer/home";
	} 
	@PostMapping("/officer/password/update")
	public String updateOfficerPassword(@RequestParam String opassword,@RequestParam String npassword,HttpSession session, RedirectAttributes ra) {
		String email=(String)session.getAttribute("email");
		if(citizenService.updatePassword(email,opassword,npassword)){
			ra.addFlashAttribute("success","Password Updated!");
		}else {
			ra.addFlashAttribute("error","Password NOT Updated!");
		}
		return "redirect:/officer/home";
	} 

	@PostMapping("/citizen/password/update")
	public String updatecitizenPassword(@RequestParam String opassword,@RequestParam String npassword,HttpSession session, RedirectAttributes ra) {
		String email=(String)session.getAttribute("email");
		if(citizenService.updatePassword(email,opassword,npassword)){
			ra.addFlashAttribute("success","Password Updated!");
		}else {
			ra.addFlashAttribute("error","Password NOT Updated!");
		}
		
		return "redirect:/citizen/home";
	} 
}
