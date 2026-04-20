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

import com.demo.Model.Claim;
import com.demo.Model.Member;
import com.demo.Service.ClaimService;

@CrossOrigin("http://localhost:3000")
@RestController
@RequestMapping("/claim")
public class ClaimController {
	
	@Autowired
	private ClaimService claimService;
	
	@GetMapping("/all")
	public List<Claim> getAllClaims(){
		List<Claim> claims = claimService.getAllClaims();
		return claims;
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<?> getClaimDetailById(@PathVariable("id") Long id){
		try {
			Claim claim = claimService.getClaimDetailsById(id);
			return ResponseEntity.ok(claim);
		} catch (Exception e) {
			Map<String, String> error = new HashMap<>();
			error.put("error", "Claim not found with ID: " + id);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
		}
	}
	
	@GetMapping("/total")
	public Long getTotalClaims() {
		Long total = claimService.getTotalClaims();
		return total;
	}
	
	@GetMapping("/fetchMember/{id}")
	public ResponseEntity<?> getClaimByMemberId(@PathVariable("id") Long id) {
		try {
			Claim claim = claimService.getClaimByMemberId(id);
			if (claim == null) {
				Map<String, String> error = new HashMap<>();
				error.put("error", "No claim found for member ID: " + id);
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
			}
			return ResponseEntity.ok(claim);
		} catch (Exception e) {
			Map<String, String> error = new HashMap<>();
			error.put("error", "No claim found for member ID: " + id);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
		}
	}
	
	@GetMapping("/total/pending")
	public Long getTotalPendingClaims() {
		Long total = claimService.getTotalPendingClaims("Pending");
		return total;
	}
	
	@GetMapping("/total/approved")
	public Long getTotalApprovedClaims() {
		Long total = claimService.getTotalApprovedClaims("Approved");
		return total;
	}
	
	@PostMapping("/add")
	public ResponseEntity<?> save(@RequestBody Claim claim) {
		Map<String, String> errors = new HashMap<>();
		
		if (claim.getClaimAmount() <= 0) {
			errors.put("claimAmount", "Claim amount must be a positive number.");
		}
		
		if (claim.getMember() == null || claim.getMember().getMemberId() <= 0) {
			errors.put("member", "A valid member ID is required.");
		}
		
		if (!errors.isEmpty()) {
			return ResponseEntity.badRequest().body(errors);
		}
		
		try {
			Claim saved = claimService.addClaim(claim);
			return ResponseEntity.status(HttpStatus.CREATED).body(saved);
		} catch (Exception e) {
			Map<String, String> error = new HashMap<>();
			error.put("error", "Failed to save claim: " + e.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
		}
	}
	
	@DeleteMapping("/delete/{id}")
	public void deleteClaim(@PathVariable("id") long id) {
		claimService.deleteClaimById(id);
	}
	
	@PutMapping("/process/{id}")
	public ResponseEntity<?> processClaim(@PathVariable("id") Long id, @RequestBody Claim newClaim) {
		Optional<Claim> optional = claimService.findById(id);
		
		if(!optional.isPresent()) {
			Map<String, String> error = new HashMap<>();
			error.put("error", "Claim not found with ID: " + id);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
		}
		
		if (newClaim.getClaimStatus() == null || newClaim.getClaimStatus().trim().isEmpty()) {
			Map<String, String> error = new HashMap<>();
			error.put("claimStatus", "Please select a process response (Approved/Rejected).");
			return ResponseEntity.badRequest().body(error);
		}
		
		Claim oldClaim = optional.get();
		oldClaim.setClaimStatus(newClaim.getClaimStatus());
		
		try {
			Claim updated = claimService.addClaim(oldClaim);
			return ResponseEntity.ok(updated);
		} catch (Exception e) {
			Map<String, String> error = new HashMap<>();
			error.put("error", "Failed to process claim: " + e.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
		}
	}
	
	
	
	
}
