package com.demo.Controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.demo.Common.ApiResponse;
import com.demo.Model.Member;
import com.demo.Model.Plan;
import com.demo.Service.MemberService;
import com.demo.Service.PlanService;
import com.demo.dto.Login;


@CrossOrigin("http://localhost:3000")
@RestController
@RequestMapping("/api/member")
public class MemberController {
	
	@Autowired
	private MemberService memberService;
	
	@Autowired
	private PlanService planService;
	
	
	@GetMapping("/{id}")
	public ResponseEntity<?> getMemberDetailById(@PathVariable("id") Long id){
		try {
			Member member = memberService.getMemberDetailsById(id);
			return ResponseEntity.ok(member);
		} catch (Exception e) {
			Map<String, String> error = new HashMap<>();
			error.put("error", "Member not found with ID: " + id);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
		}
	}
	
	@GetMapping("/all")
	public List<Member> getAllMembers() {
		 List<Member> members = memberService.getAllMembers();
		 return members;
	}
	
	@GetMapping("/total")
	public Long getTotalMembers() {
		Long total = memberService.getTotalMembers();
		return total;
	}
	
	@PostMapping("/add")
	public ResponseEntity<?> save(@RequestBody Member member) {
		Map<String, String> errors = new HashMap<>();
		
		// Validate required fields (matching @NotBlank on model)
		if (member.getMemberName() == null || member.getMemberName().trim().isEmpty()) {
			errors.put("memberName", "Name is required.");
		}
		if (member.getEmailId() == null || member.getEmailId().trim().isEmpty()) {
			errors.put("emailId", "Email is required.");
		}
		if (member.getUsername() == null || member.getUsername().trim().isEmpty()) {
			errors.put("username", "Username is required.");
		}
		if (member.getPassword() == null || member.getPassword().trim().isEmpty()) {
			errors.put("password", "Password is required.");
		}
		
		// Validate that the plan exists in the database
		if (member.getPlan() != null && member.getPlan().getPlanId() > 0) {
			Optional<Plan> planOpt = planService.findById(member.getPlan().getPlanId());
			if (!planOpt.isPresent()) {
				errors.put("plan", "Plan with ID " + member.getPlan().getPlanId() + " does not exist. Please select a valid plan.");
			}
		}
		
		if (!errors.isEmpty()) {
			return ResponseEntity.badRequest().body(errors);
		}
		
		try {
			Member saved = memberService.addMember(member);
			return ResponseEntity.status(HttpStatus.CREATED).body(saved);
		} catch (Exception e) {
			Map<String, String> error = new HashMap<>();
			error.put("error", "Failed to save member: " + e.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
		}
	}
	
	@DeleteMapping("/delete/{id}")
	public void deleteMember(@PathVariable("id") long id) {
		memberService.deleteMemberById(id);
	}
	
	@PutMapping("/update/{id}")
	public ResponseEntity<?> updateDetails(@PathVariable("id") Long id, @RequestBody Member newMember) {
		
		Optional<Member> optional = memberService.findById(id);
	
		if(!optional.isPresent()) {
			Map<String, String> error = new HashMap<>();
			error.put("error", "Member not found with ID: " + id);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
		}
		
		Map<String, String> errors = new HashMap<>();
		if (newMember.getMemberName() == null || newMember.getMemberName().trim().isEmpty()) {
			errors.put("memberName", "Name is required.");
		}
		if (newMember.getEmailId() == null || newMember.getEmailId().trim().isEmpty()) {
			errors.put("emailId", "Email is required.");
		}
		if (!errors.isEmpty()) {
			return ResponseEntity.badRequest().body(errors);
		}
		
		Member oldMember = optional.get();
		
		oldMember.setMemberName(newMember.getMemberName());
		oldMember.setEmailId(newMember.getEmailId());
		oldMember.setContactNo(newMember.getContactNo());
		oldMember.setDob(newMember.getDob());
		oldMember.setCity(newMember.getCity());
		oldMember.setState(newMember.getState());
		
		try {
			Member updated = memberService.addMember(oldMember);
			return ResponseEntity.ok(updated);
		} catch (Exception e) {
			Map<String, String> error = new HashMap<>();
			error.put("error", "Failed to update member: " + e.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
		}
	}
	
	
	@PostMapping("/loginCheck")
	public ResponseEntity<ApiResponse> loginCheck(@RequestBody Login login){
		String status = null;
		
		ApiResponse apiResponse = memberService.LoginCheck(login);
		
		if(apiResponse!=null) {
			status = "Successfully Logged In !";
		}else {
			status = "Please check your Username and Password";
		}
		
		return new ResponseEntity<ApiResponse>(apiResponse, HttpStatus.OK);
	}
	
}
