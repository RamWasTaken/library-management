package com.library.lms.service;

import com.library.lms.dto.book.BookRequest;
import com.library.lms.dto.book.BookResponse;
import com.library.lms.entity.Book;
import com.library.lms.exception.BookNotFoundException;
import com.library.lms.repository.BookRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public BookResponse createBook(BookRequest request) {
        Book book = new Book(
                request.getTitle(),
                request.getAuthor(),
                request.getIsbn(),
                request.getGenre(),
                request.getTotalCopies(),
                request.getTotalCopies() // all copies start out available
        );
        bookRepository.save(book);
        return toResponse(book);
    }

    public Page<BookResponse> searchBooks(String search, Pageable pageable) {
        Page<Book> page = (search == null || search.isBlank())
                ? bookRepository.findAll(pageable)
                : bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(search, search, pageable);

        return page.map(this::toResponse);
    }

    public BookResponse getBook(Long id) {
        return toResponse(findBookOrThrow(id));
    }

    public BookResponse updateBook(Long id, BookRequest request) {
        Book book = findBookOrThrow(id);

        int copiesOnLoan = book.getTotalCopies() - book.getAvailableCopies();

        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setIsbn(request.getIsbn());
        book.setGenre(request.getGenre());
        book.setTotalCopies(request.getTotalCopies());
        book.setAvailableCopies(Math.max(request.getTotalCopies() - copiesOnLoan, 0));

        bookRepository.save(book);
        return toResponse(book);
    }

    public void deleteBook(Long id) {
        Book book = findBookOrThrow(id);
        bookRepository.delete(book);
    }

    private Book findBookOrThrow(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException("Book not found with id: " + id));
    }

    private BookResponse toResponse(Book book) {
        return new BookResponse(
                book.getId(), book.getTitle(), book.getAuthor(), book.getIsbn(),
                book.getGenre(), book.getTotalCopies(), book.getAvailableCopies()
        );
    }
}
