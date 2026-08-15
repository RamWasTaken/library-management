package com.library.lms.dto.loan;

import com.library.lms.entity.LoanStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public class LoanResponse {

    private final Long id;
    private final Long bookId;
    private final String bookTitle;
    private final Long memberId;
    private final String memberName;
    private final LocalDate issueDate;
    private final LocalDate dueDate;
    private final LocalDate returnDate;
    private final LoanStatus status;
    private final BigDecimal fineAmount;
    private final boolean finePaid;

    public LoanResponse(Long id, Long bookId, String bookTitle, Long memberId, String memberName,
                         LocalDate issueDate, LocalDate dueDate, LocalDate returnDate,
                         LoanStatus status, BigDecimal fineAmount, boolean finePaid) {
        this.id = id;
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.memberId = memberId;
        this.memberName = memberName;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.status = status;
        this.fineAmount = fineAmount;
        this.finePaid = finePaid;
    }

    public Long getId() {
        return id;
    }

    public Long getBookId() {
        return bookId;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public Long getMemberId() {
        return memberId;
    }

    public String getMemberName() {
        return memberName;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public LoanStatus getStatus() {
        return status;
    }

    public BigDecimal getFineAmount() {
        return fineAmount;
    }

    public boolean isFinePaid() {
        return finePaid;
    }
}
