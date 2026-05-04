package com.incapp.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.multipart.MultipartFile;

import com.incapp.entity.Complaint;
import com.incapp.entity.ComplaintUpdate;
import com.incapp.entity.Officer;
import com.incapp.repo.CitizenRepository;
import com.incapp.repo.ComplaintRepository;
import com.incapp.repo.ComplaintUpdateRepository;
import com.incapp.repo.OfficerRepository;
import com.incapp.repo.UserRepository;

@Service
public class ComplaintService {
	@Autowired
	private CitizenRepository citizenRepo;
	@Autowired
	private OfficerRepository officerRepo;
	@Autowired
	private UserRepository userRepo;
	@Autowired
	private ComplaintRepository complaintRepo;
	@Autowired
	private ComplaintUpdateRepository complaintUpdateRepo;
	@Autowired
	private MailSevice mailSevice;
	
	public boolean saveComplaint(AIResponse aiResponse, String email, String title, String area, Double latitude, Double longitude,MultipartFile photo1,MultipartFile photo2)  {
		Complaint complaint=new Complaint();
		complaint.setArea(area);
		complaint.setCategory(aiResponse.getCategory());
		String dep=aiResponse.getDepartment();
		complaint.setDepartment(dep);
		List<Officer> offices=officerRepo.findAllByDepartment(dep);
		offices=offices.stream().filter(o->o.getStatus().equalsIgnoreCase("Active")).toList();
		Random random=new Random();
		int i=random.nextInt(offices.size());
		complaint.setOfficer(offices.get(i));
		complaint.setDescription(aiResponse.getComplaintText());
		complaint.setCreatedAt(LocalDateTime.now());
		complaint.setPriority(aiResponse.getPriority());
		complaint.setStatus("Pending");
		complaint.setTitle(title);
		complaint.setCitizen(citizenRepo.findById(email).orElse(null));
		complaint.setLatitude(latitude);
		complaint.setLongitude(longitude);
		byte[] p1=null,p2=null;
		try {
			p1=photo1.getBytes();
			if(p1.length==0) {
				p1=null;
			}
			p2=photo2.getBytes();
			if(p2.length==0) {
				p2=null;
			}
		}catch (Exception e) {
			e.printStackTrace();
			return false;
		}
		complaint.setPhoto1(p1);
		complaint.setPhoto2(p2);
		complaintRepo.save(complaint);
		return true;
	}
	public Complaint getComplaintById(Long id) {
		return complaintRepo.findById(id).orElse(null);
	}
	public List<Complaint> getComplaintByCitizen(String email) {
		return complaintRepo.findByCitizenEmail(email);
	}
	public int getSolvedComplaintByCitizen(String email) {
		List<Complaint> complaints = complaintRepo.findByCitizenEmail(email)
			    .stream()
			    .filter(c -> c.getStatus().equalsIgnoreCase("Solved"))
			    .toList();
		return complaints.size();
	}
	public int getActiveComplaintByCitizen(String email) {
		List<Complaint> complaints = complaintRepo.findByCitizenEmail(email)
			    .stream()
			    .filter(c -> !c.getStatus().equalsIgnoreCase("Solved"))
			    .toList();
		return complaints.size();
	}
	public List<Complaint> getNotSolvedComplaintByCitizen(String email) {
		List<Complaint> complaints = complaintRepo.findByCitizenEmail(email)
			    .stream()
			    .filter(c -> !c.getStatus().equalsIgnoreCase("Solved"))
			    .toList();
		return complaints;
	}
	public List<Complaint> getComplaintByOfficer(String email) {
		return complaintRepo.findByOfficerId(officerRepo.findByEmail(email).getId());
	}
	public List<Complaint> getPendingComplaintByOfficer(String email) {
		List<Complaint> complaints = complaintRepo.findByOfficerId(officerRepo.findByEmail(email).getId())
			    .stream()
			    .filter(c -> c.getStatus().equalsIgnoreCase("Pending"))
			    .toList();
		return complaints;
	}
	public List<Complaint> getSolvedComplaintByOfficer(String email) {
		List<Complaint> complaints = complaintRepo.findByOfficerId(officerRepo.findByEmail(email).getId())
			    .stream()
			    .filter(c -> c.getStatus().equalsIgnoreCase("Solved"))
			    .toList();
		return complaints;
	}
	public List<Complaint> getProgressComplaintByOfficer(String email) {
		List<Complaint> complaints = complaintRepo.findByOfficerId(officerRepo.findByEmail(email).getId())
			    .stream()
			    .filter(c -> c.getStatus().equalsIgnoreCase("Progress"))
			    .toList();
		return complaints;
	}
	public boolean updateStatus(Long id,String status) {
		Complaint complaint=complaintRepo.findById(id).orElse(null);
		if(complaint==null) {
			return false;
		}else {
			complaint.setStatus(status);
			complaintRepo.save(complaint);
			return true;
		}
	}
	public boolean updateComplaint(LocalDate expected ,String remark, Long id, MultipartFile photo1, MultipartFile photo2) {
		ComplaintUpdate complaintUpdate=new ComplaintUpdate();
		complaintUpdate.setExpected(expected);
		complaintUpdate.setRemark(remark);
		complaintUpdate.setComplaint(complaintRepo.findById(id).orElse(null));
		complaintUpdate.setUpdatedAt(LocalDateTime.now());
		byte[] p1=null,p2=null;
		try {
			p1=photo1.getBytes();
			if(p1.length==0) {
				p1=null;
			}
			p2=photo2.getBytes();
			if(p2.length==0) {
				p2=null;
			}
		}catch (Exception e) {
			e.printStackTrace();
			return false;
		}
		complaintUpdate.setPhoto1(p1);
		complaintUpdate.setPhoto2(p2);
		complaintUpdateRepo.save(complaintUpdate);
		return true;
	}
	public byte[] getUpdatePhoto(Long id, String type) {

		ComplaintUpdate update = complaintUpdateRepo.findById(id).orElse(null);
		if (update == null) {
	        return null;
	    }
		byte[] image = null;
		
		if ("1".equals(type)) {
			image = update.getPhoto1();
		} else if ("2".equals(type)) {
			image = update.getPhoto2();
		}
		return image;
	}
	public List<Complaint> getComplaint() {
		return complaintRepo.findAll();
	}
	public Long getComplaintCounts() {
		return complaintRepo.count();
	}
	public int getComplaintCountsByStatus(String status) {
		List<Complaint> complaints = complaintRepo.findAll()
			    .stream()
			    .filter(c -> c.getStatus().equalsIgnoreCase(status))
			    .toList();
		return complaints.size();
	}
	public int getComplaintCountsByPriority(String priority) {
		List<Complaint> complaints = complaintRepo.findAll()
			    .stream()
			    .filter(c -> c.getPriority().equalsIgnoreCase(priority))
			    .toList();
		return complaints.size();
	}
	public List<Complaint> getComplaintsByStatus(String status) {
		List<Complaint> complaints = complaintRepo.findAll()
			    .stream()
			    .filter(c -> c.getStatus().equalsIgnoreCase(status))
			    .toList();
		return complaints;
	}
	public List<Complaint> getComplaintsByPriority(String priority) {
		List<Complaint> complaints = complaintRepo.findAll()
			    .stream()
			    .filter(c -> c.getPriority().equalsIgnoreCase(priority))
			    .toList();
		return complaints;
	}
}
