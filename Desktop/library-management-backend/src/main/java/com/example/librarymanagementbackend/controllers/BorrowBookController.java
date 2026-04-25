package com.example.librarymanagementbackend.controllers;

import ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy;
import com.example.librarymanagementbackend.dto.BorrowBookDTO;
import com.example.librarymanagementbackend.model.BorrowBook;
import com.example.librarymanagementbackend.service.BorrowBookService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping(value = "/borrowBooks")
@AllArgsConstructor
public class BorrowBookController {
    private final BorrowBookService borrowBookService;

    @PostMapping(value = "/save-borrow-record")
    public ResponseEntity<?> saveBorrowRecord(@RequestBody @Valid BorrowBook borrowBook) {
        return ResponseEntity.status(HttpStatus.CREATED).body(borrowBookService.saveBorrowBook(borrowBook));
    }


    @PutMapping(value = "/update-borrow-book-after-return")
    public ResponseEntity<?> updateBorrowBookAfterReturn(@RequestBody @Valid BorrowBook returnBook) {
        return ResponseEntity.status(HttpStatus.OK).body(borrowBookService.updateBorrowBookAfterReturn(returnBook));
    }


    @GetMapping(value = "/borrow-book-by-id/{id}")
    public ResponseEntity<?> borrowBookById(@PathVariable(value = "id") long id) {

        return ResponseEntity.status(HttpStatus.OK).body(borrowBookService.findBorrowBookById(id));
    }

    @PutMapping(value = "/delete-by-id/{id}")
    public ResponseEntity<?> deleteById(@PathVariable(value = "id") long id) {

        return ResponseEntity.status(HttpStatus.OK).body(borrowBookService.deleteById(id));
    }


    @GetMapping("/search-borrow-record")
    public ResponseEntity<?> searchBorrowRecord(@RequestParam(value = "id", defaultValue = "0") long id,
                                                @RequestParam(value = "stdId", defaultValue = "0") long stdId,
                                                @RequestParam(value = "bookId", defaultValue = "0") long bookId,
                                                @RequestParam(value = "borrowDate", defaultValue = "") @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate borrowDate,
                                                @RequestParam(value = "returnDate", defaultValue = "") @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate returnDate,
                                                @RequestParam(value = "page", defaultValue = "0") int page,
                                                @RequestParam(value = "size", defaultValue = "10") int size) {

        PageRequest pageRequest = PageRequest.of(page, size, Sort.Direction.ASC, "id");
        return ResponseEntity.status(HttpStatus.OK).body(borrowBookService.searchBorrowRecord(id, stdId, bookId, borrowDate,
                returnDate, pageRequest));
    }

    @PutMapping(value = "/update-borrow-book/{id}")
    public ResponseEntity<?> updateBorrowBook(@PathVariable(value = "id") long id, @RequestBody @Valid BorrowBookDTO borrowBookDTO) {
        return ResponseEntity.status(HttpStatus.OK).body(borrowBookService.updateBorrowBook(id, borrowBookDTO));
    }

    @GetMapping(value = "/check-By-Std-id")
    public ResponseEntity<?> checkWhoBorrow( @RequestParam(value = "stdId") long stdId){
        return ResponseEntity.status(HttpStatus.OK).body(borrowBookService.checkByStd(stdId));
    }

        @GetMapping(value = "/check-empty")
    public ResponseEntity<?> checkEmpty(){
        return ResponseEntity.status(HttpStatus.OK).body(borrowBookService.checkEmpty());
    }


}
