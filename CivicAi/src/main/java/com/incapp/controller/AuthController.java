package com.incapp.controller;


import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.incapp.entity.Citizen;
import com.incapp.entity.Officer;
import com.incapp.service.CitizenService;
import com.incapp.service.ComplaintService;
import com.incapp.service.OfficerService;

import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {
	@Value("${admin.name}")
    private String adminName;

	@Autowired
	private CitizenService citizenService;
	@Autowired
	private OfficerService officerService;
	@Autowired
	private ComplaintService complaintService;

	@GetMapping("/accessDenied")
	public String accessDenied() {
		return "accessDenied";
	}
	
    @GetMapping("/civic_login")
    public String civicLogin() {
        return "civic_login";
    }

    @GetMapping("/citizen/complaint-submit")
    public String citizenComplaintSubmit(HttpSession session, Principal principal) {
        
        String email = principal.getName(); // logged-in email
        
        Citizen citizen = citizenService.getByEmail(email);
        session.setAttribute("name", citizen.getName());
        session.setAttribute("email", email);
        return "citizen/complaint-submit";
    }
    @GetMapping("/citizen/my-complaint")
    public String citizenMyComplaint(HttpSession session, @RequestParam(required = false) String type) {
    	String email=(String)session.getAttribute("email");
        session.setAttribute("complaints", complaintService.getComplaintByCitizen(email));
        return "citizen/my-complaint";
    }
    @GetMapping("/citizen/home")
    public String citizenHome(HttpSession session, Principal principal) {
        
        String email = principal.getName(); // logged-in email
        
        Citizen citizen = citizenService.getByEmail(email);
        session.setAttribute("name", citizen.getName());
        session.setAttribute("email", email);
        session.setAttribute("citizen", citizen);
        session.setAttribute("provider", citizenService.getUserProviderByEmail(email));
        session.setAttribute("countComplaints", complaintService.getComplaintByCitizen(email).size());
        session.setAttribute("countSolvedComplaints", complaintService.getSolvedComplaintByCitizen(email));
        session.setAttribute("countActiveComplaints", complaintService.getActiveComplaintByCitizen(email));
        session.setAttribute("complaints", complaintService.getNotSolvedComplaintByCitizen(email));
        return "citizen/home";
    }

    @GetMapping("/officer/home")
    public String officerHome(HttpSession session, Principal principal,RedirectAttributes ra) {
        
        String email = principal.getName(); // logged-in email
        Officer officer = officerService.getByEmail(email);
        if(officer.getStatus().equalsIgnoreCase("Disable")) {
        	ra.addFlashAttribute("error", "Officer is Suspended!");
			return "redirect:/civic_login";
        }
        session.setAttribute("name", officer.getName());
        session.setAttribute("email", email);
        session.setAttribute("officer", officer);
        session.setAttribute("complaints", complaintService.getComplaintByOfficer(email));
        session.setAttribute("countComplaints", complaintService.getComplaintByOfficer(email).size());
        session.setAttribute("countSolvedComplaints", complaintService.getSolvedComplaintByOfficer(email).size());
        session.setAttribute("countPendingComplaints", complaintService.getPendingComplaintByOfficer(email).size());
        session.setAttribute("countProgressComplaints", complaintService.getProgressComplaintByOfficer(email).size());
        return "officer/home";
    }
    @GetMapping("/officer/my-complaint")
    public String officerMyComplaint(HttpSession session, @RequestParam(required = false) String type) {
    	String email=(String)session.getAttribute("email");
    	if(type!=null && type.equalsIgnoreCase("Pending")) {
    		session.setAttribute("complaints", complaintService.getPendingComplaintByOfficer(email));
    	}else if(type!=null && type.equalsIgnoreCase("Solved")) {
    		session.setAttribute("complaints", complaintService.getSolvedComplaintByOfficer(email));
    	}else if(type!=null && type.equalsIgnoreCase("Progress")) {
    		session.setAttribute("complaints", complaintService.getProgressComplaintByOfficer(email));
    	}else {
    		session.setAttribute("complaints", complaintService.getComplaintByOfficer(email));
    	}
    	return "officer/my-complaint";
    }
    @GetMapping("/admin/home")
    public String adminHome(HttpSession session, Principal principal) {
        
        String email = principal.getName(); // logged-in email
        session.setAttribute("name", adminName);
        session.setAttribute("email", email);
		session.setAttribute("complaints", complaintService.getComplaint());
        session.setAttribute("countComplaints", complaintService.getComplaintCounts());
        session.setAttribute("countSolvedComplaints", complaintService.getComplaintCountsByStatus("Solved"));
        session.setAttribute("countPendingComplaints", complaintService.getComplaintCountsByStatus("Pending"));
        session.setAttribute("countProgressComplaints", complaintService.getComplaintCountsByStatus("Progress"));
        session.setAttribute("countHighPriorityComplaints", complaintService.getComplaintCountsByPriority("High"));
        return "admin/home";
    }
    @GetMapping("/admin/complaints")
    public String adminComplaints(HttpSession session, @RequestParam(required = false) String type) {
    	if(type!=null && type.equalsIgnoreCase("Pending")) {
    		session.setAttribute("complaints", complaintService.getComplaintsByStatus("Pending"));
    	}else if(type!=null && type.equalsIgnoreCase("Solved")) {
    		session.setAttribute("complaints", complaintService.getComplaintsByStatus("Solved"));
    	}else if(type!=null && type.equalsIgnoreCase("Progress")) {
    		session.setAttribute("complaints", complaintService.getComplaintsByStatus("Progress"));
    	}else if(type!=null && type.equalsIgnoreCase("High")) {
    		session.setAttribute("complaints", complaintService.getComplaintsByPriority("High"));
    	}else {
    		session.setAttribute("complaints", complaintService.getComplaint());
    	}
    	return "admin/complaints";
    }
	@GetMapping("/admin/officers")
	public String adminOfficers(Model model) {
	    model.addAttribute("officer", new Officer());
	    model.addAttribute("officers", officerService.getAll());
		return "admin/officers";
	}
	@GetMapping("/admin/citizens")
	public String adminCitizens(Model model) {
	    model.addAttribute("citizens", citizenService.getAll());
		return "admin/citizens";
	}
}