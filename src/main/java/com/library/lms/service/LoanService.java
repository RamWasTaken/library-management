package com.library.lms.service;

import com.library.lms.dto.loan.LoanResponse;
import com.library.lms.entity.Book;
import com.library.lms.entity.Loan;
import com.library.lms.entity.LoanStatus;
import com.library.lms.entity.Member;
import com.library.lms.exception.BookNotAvailableException;
import com.library.lms.exception.BookNotFoundException;
import com.library.lms.exception.LoanNotFoundException;
import com.library.lms.exception.MemberNotEligibleException;
import com.library.lms.repository.BookRepository;
import com.library.lms.repository.LoanRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class LoanService {

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;

    private final int loanPeriodDays;
    private final BigDecimal finePerDay;
    private final BigDecimal unpaidFineThreshold;

    public LoanService(LoanRepository loanRepository,
                        BookRepository bookRepository,
                        @Value("${library.loan.period-days}") int loanPeriodDays,
                        @Value("${library.fine.rate-per-day}") BigDecimal finePerDay,
                        @Value("${library.fine.unpaid-threshold}") BigDecimal unpaidFineThreshold) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
        this.loanPeriodDays = loanPeriodDays;
        this.finePerDay = finePerDay;
        this.unpaidFineThreshold = unpaidFineThreshold;
    }

    @Transactional
    public LoanResponse issueLoan(Long bookId, Member member) {
        BigDecimal outstanding = totalUnpaidFines(member);
        if (outstanding.compareTo(unpaidFineThreshold) >= 0) {
            throw new MemberNotEligibleException(
                    "Outstanding fines of " + outstanding + " exceed the allowed limit of " + unpaidFineThreshold);
        }

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new BookNotFoundException("Book not found with id: " + bookId));

        if (book.getAvailableCopies() <= 0) {
            throw new BookNotAvailableException("No available copies for book: " + book.getTitle());
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);

        LocalDate issueDate = LocalDate.now();
        Loan loan = new Loan(book, member, issueDate, issueDate.plusDays(loanPeriodDays), LoanStatus.ISSUED);
        loanRepository.save(loan);

        return toResponse(loan);
    }

    @Transactional
    public LoanResponse returnLoan(Long loanId, Member member) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new LoanNotFoundException("Loan not found with id: " + loanId));

        if (!loan.getMember().getId().equals(member.getId())) {
            // Don't reveal that a loan with this id exists for someone else
            throw new LoanNotFoundException("Loan not found with id: " + loanId);
        }

        if (loan.getStatus() == LoanStatus.RETURNED) {
            throw new BookNotAvailableException("This loan has already been returned");
        }

        LocalDate returnDate = LocalDate.now();
        loan.setReturnDate(returnDate);
        loan.setStatus(LoanStatus.RETURNED);
        loan.setFineAmount(calculateFine(loan.getDueDate(), returnDate));

        Book book = loan.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.save(book);

        loanRepository.save(loan);
        return toResponse(loan);
    }

    public List<LoanResponse> getMyLoans(Member member) {
        return loanRepository.findByMemberOrderByIssueDateDesc(member)
                .stream().map(this::toResponse).toList();
    }

    public List<LoanResponse> getAllLoans() {
        return loanRepository.findAll().stream().map(this::toResponse).toList();
    }

    /**
     * Fine calculation, isolated in its own method so it stays simple and
     * easy to unit test later: overdue days * configured rate per day,
     * zero if returned on or before the due date.
     */
    public BigDecimal calculateFine(LocalDate dueDate, LocalDate returnDate) {
        long overdueDays = ChronoUnit.DAYS.between(dueDate, returnDate);
        if (overdueDays <= 0) {
            return BigDecimal.ZERO;
        }
        return finePerDay.multiply(BigDecimal.valueOf(overdueDays));
    }

    private BigDecimal totalUnpaidFines(Member member) {
        return loanRepository.findByMemberAndFinePaidFalseAndFineAmountGreaterThan(member, BigDecimal.ZERO)
                .stream()
                .map(Loan::getFineAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private LoanResponse toResponse(Loan loan) {
        return new LoanResponse(
                loan.getId(),
                loan.getBook().getId(),
                loan.getBook().getTitle(),
                loan.getMember().getId(),
                loan.getMember().getName(),
                loan.getIssueDate(),
                loan.getDueDate(),
                loan.getReturnDate(),
                loan.getStatus(),
                loan.getFineAmount(),
                loan.isFinePaid()
        );
    }
}
