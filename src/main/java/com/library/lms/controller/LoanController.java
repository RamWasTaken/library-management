package com.library.lms.controller;

import com.library.lms.dto.loan.LoanResponse;
import com.library.lms.entity.Member;
import com.library.lms.repository.MemberRepository;
import com.library.lms.service.LoanService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService loanService;
    private final MemberRepository memberRepository;

    public LoanController(LoanService loanService, MemberRepository memberRepository) {
        this.loanService = loanService;
        this.memberRepository = memberRepository;
    }

    // Members manage their own loans; admins get read-only visibility into all loans
    @PostMapping("/issue")
    @PreAuthorize("hasRole('MEMBER')")
    public ResponseEntity<LoanResponse> issueLoan(@RequestParam Long bookId, Authentication authentication) {
        Member member = currentMember(authentication);
        return ResponseEntity.status(HttpStatus.CREATED).body(loanService.issueLoan(bookId, member));
    }

    @PostMapping("/{id}/return")
    @PreAuthorize("hasRole('MEMBER')")
    public ResponseEntity<LoanResponse> returnLoan(@PathVariable Long id, Authentication authentication) {
        Member member = currentMember(authentication);
        return ResponseEntity.ok(loanService.returnLoan(id, member));
    }

    @GetMapping("/my-loans")
    @PreAuthorize("hasRole('MEMBER')")
    public ResponseEntity<List<LoanResponse>> myLoans(Authentication authentication) {
        Member member = currentMember(authentication);
        return ResponseEntity.ok(loanService.getMyLoans(member));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<LoanResponse>> allLoans() {
        return ResponseEntity.ok(loanService.getAllLoans());
    }

    private Member currentMember(Authentication authentication) {
        String email = authentication.getName();
        return memberRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Authenticated member not found: " + email));
    }
}
