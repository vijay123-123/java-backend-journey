package com.supreme.library_api.service;

import java.util.*;

import com.supreme.library_api.exception.BookNotFoundException;
import com.supreme.library_api.exception.BookUnavailableException;
import com.supreme.library_api.exception.InvalidReturnException;
import com.supreme.library_api.models.Book;
import com.supreme.library_api.models.BookRequest;
import org.springframework.stereotype.Service;

@Service
public class BookService {

    private final Map<Integer, Book> books =
            new HashMap<>();

    private int nextId = 4;

    public BookService() {

        books.put(1, new Book(
                1, "Effective Java",
                "Joshua Bloch", 5, 5
        ));

        books.put(2, new Book(
                2, "Clean Code",
                "Robert Martin", 3, 3
        ));

        books.put(3, new Book(
                3, "Spring in Action",
                "Craig Walls", 2, 0
        ));
    }

    public List<Book> getAllBooks(Boolean available) {

        // TODO: Filter based on availability
        // TODO: Sort by ID
        if(available==null) {
            return books.values().stream().
                    sorted((a,b)->Integer.compare(a.id(),b.id()))
                    .toList();
        }
        return books.values().stream()
                .filter(book -> (available)?book.availableCopies()>0:book.availableCopies()==0)
                .sorted((a,b)->Integer.compare(a.id(),b.id()))
                .toList();
    }

    public Book getBook(int id) {

        // TODO: Find book
        // TODO: Throw exception if not found

        Book book = books.get(id);
        if(book==null) throw new BookNotFoundException("book not found");
        return book;

    }

    public Book addBook(BookRequest request) {

        // TODO: Validate request
        // TODO: Create book
        // TODO: Store and return book
        validateBookRequest(request);
        Book book = new Book(nextId,request.title(),request.author(),
                request.totalCopies(),request.totalCopies());

        books.put(nextId++ , book);
        return book;
    }

    private void validateBookRequest(BookRequest request) {
        if(request==null || request.totalCopies()<=0 || request.title()==null ||
        request.title().isBlank() || request.author()==null || request.author().isBlank()) {
            throw new IllegalArgumentException("invalid argument/request");
        }
    }

    public Book borrowBook(int id) {

        // TODO: Find book
        // TODO: Check available copies
        // TODO: Decrease available copies
        // TODO: Store updated book

        Book book = books.get(id);
        if(book==null) throw new BookNotFoundException("book not found");
        else if(book.availableCopies()<=0) throw new BookUnavailableException("copies are overed");
        else {
            Book b = new Book(book.id(),book.title(),book.author(),book.totalCopies(),
                    book.availableCopies()-1);
            books.put(b.id(),b);
        }
        return books.get(id);
    }

    public Book returnBook(int id) {

        // TODO: Find book
        // TODO: Validate return operation
        // TODO: Increase available copies
        // TODO: Store updated book
        Book book = books.get(id);
        if(book==null) throw new BookNotFoundException("book not found");
        else if(book.availableCopies()>=book.totalCopies()) throw new InvalidReturnException("copies are already equal to total books");
        else {
            books.put(book.id(),
                    new Book(book.id(),book.title(),book.author(),book.totalCopies(),book.availableCopies()+1));
        }
        return books.get(id);
    }

}