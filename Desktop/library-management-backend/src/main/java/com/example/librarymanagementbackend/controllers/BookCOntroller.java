package com.example.librarymanagementbackend.controllers;

import com.example.librarymanagementbackend.dto.BookDTO;
import com.example.librarymanagementbackend.enums.BookGroup;
import com.example.librarymanagementbackend.model.Book;
import com.example.librarymanagementbackend.service.BookService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping(value = "/books")
@AllArgsConstructor
public class BookCOntroller {
    private BookService bookService;


    @PostMapping(value = "/save-book")
    public ResponseEntity<?> saveBook(@RequestBody @Valid Book book) {

        return ResponseEntity.status(HttpStatus.CREATED).body(bookService.saveBook(book));
    }


    @PutMapping(value = "/update-book/{id}")
    public ResponseEntity<?> updateBook(@PathVariable(value = "id") long id, @RequestBody @Valid BookDTO bookDTO) {
        return ResponseEntity.status(HttpStatus.OK).body(bookService.updateBook(id, bookDTO));
    }

    @GetMapping(value = "/book-by-id/{id}")
    public ResponseEntity<?> bookById(@PathVariable(value = "id") long id) {
        return ResponseEntity.status(HttpStatus.OK).body(bookService.findBookById(id));
    }

    @GetMapping(value = "/book-by-name")
    public ResponseEntity<?> bookByName(@RequestParam(value = "bookName") String bookName) {

        Book book = bookService.findBookByBookName(bookName);
        return ResponseEntity.status(HttpStatus.OK).body(book);
    }


    @GetMapping("/search-book")
    public ResponseEntity<?> searchBook(@RequestParam(value = "id", defaultValue = "0") long id,
                                        @RequestParam(value = "writerName", defaultValue = "") String writerName,
                                        @RequestParam(value = "bookGroup", defaultValue = "") BookGroup bookGroup,
                                        @RequestParam(value = "quantity") Optional<Integer> quantity,
                                        @RequestParam(value = "deleteBook") Optional<Boolean> deleteBook,
                                        @RequestParam(value = "page", defaultValue = "0") int page,
                                        @RequestParam(value = "size", defaultValue = "10") int size) {

        PageRequest pageRequest = PageRequest.of(page, size, Sort.Direction.ASC, "id");
        return ResponseEntity.status(HttpStatus.OK).body(bookService.searchBook(id, writerName, bookGroup, quantity, deleteBook, pageRequest));

    }

    @DeleteMapping(value = "/delete-by-id/{id}")
    public ResponseEntity<?> deleteById(@PathVariable(value = "id") long id) {
        return ResponseEntity.status(HttpStatus.OK).body(bookService.updateDelete(id));
    }

    @GetMapping(value = "/find-which-Borrowed-or-not")
    public ResponseEntity<?> findWhoBorrowedOrNot(@RequestParam(value = "check") boolean check) {
        List<Book> record = bookService.checkWhichBorrow(check);
        return ResponseEntity.status(HttpStatus.OK).body(record);
    }
}
