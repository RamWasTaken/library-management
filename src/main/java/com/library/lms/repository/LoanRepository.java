package com.library.lms.repository;

import com.library.lms.entity.Loan;
import com.library.lms.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.util.List;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    List<Loan> findByMemberOrderByIssueDateDesc(Member member);

    List<Loan> findByMemberAndFinePaidFalseAndFineAmountGreaterThan(Member member, BigDecimal amount);
}
