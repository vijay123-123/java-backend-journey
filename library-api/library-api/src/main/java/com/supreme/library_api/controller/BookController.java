package com.supreme.library_api.controller;

import java.util.List;

import com.supreme.library_api.models.Book;
import com.supreme.library_api.models.BookRequest;
import com.supreme.library_api.service.BookService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/books")
public class BookController {

    private final BookService service;

    public BookController(BookService service) {
        this.service = service;
    }

    // TODO: Add appropriate mapping
    @GetMapping
    public ResponseEntity<List<Book>> getAllBooks(
            @RequestParam(required = false) Boolean available) {

        List<Book> books = service.getAllBooks(available);
        ResponseEntity<List<Book>> re =  new ResponseEntity<>(books , HttpStatusCode.valueOf(200));
        return re;
    }

    // TODO: Add appropriate mapping
    @GetMapping("/{id}")
    public ResponseEntity<Book> getBook(@PathVariable int id) {
        Book book = service.getBook(id);
        ResponseEntity<Book> re = new ResponseEntity<>(book , HttpStatusCode.valueOf(200));
        return re;
    }

    // TODO: Add appropriate mapping
    @PostMapping
    public ResponseEntity<Book> addBook(
            @RequestBody BookRequest req) {

        Book book = service.addBook(req);
        return new ResponseEntity<Book>(book , HttpStatusCode.valueOf(201));
    }

    // TODO: Add appropriate mapping
    @PostMapping("/{id}/borrow")
    public ResponseEntity<Book> borrowBook(@PathVariable int id) {
        Book book = service.borrowBook(id);
        return new ResponseEntity<Book>(book , HttpStatusCode.valueOf(200));
    }

    // TODO: Add appropriate mapping
    @PostMapping("/{id}/return")
    public ResponseEntity<Book> returnBook(@PathVariable int id) {
        Book book = service.returnBook(id);
        return new ResponseEntity<Book>(book,HttpStatusCode.valueOf(200));
    }
}