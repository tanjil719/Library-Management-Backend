package com.example.librarymanagementbackend.service;

import com.example.librarymanagementbackend.dto.BorrowBookDTO;
import com.example.librarymanagementbackend.exceptions.ResourceAlreadyExistExc;
import com.example.librarymanagementbackend.model.*;
import com.example.librarymanagementbackend.exceptions.InvalidRequestExc;
import com.example.librarymanagementbackend.exceptions.ResourceNotFoundExc;
import com.example.librarymanagementbackend.repository.BookRepository;
import com.example.librarymanagementbackend.repository.StudentRepository;
import com.example.librarymanagementbackend.specifications.BorrowBookSpecification;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import javax.crypto.BadPaddingException;
import java.time.LocalDate;

import java.time.LocalDateTime;
import java.time.temporal.Temporal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@AllArgsConstructor
@Service
public class BorrowBookService {
    private com.example.librarymanagementbackend.repository.BorrowBookRepository borrowBookRepository;
    private StdService studentService;

    private final BookRepository bookRepository;

    private final StudentRepository studentRepository;


    //*************************Secured Use***********************//
    public BorrowBook saveBorrowBook(BorrowBook borrowBook) {

        Student student = borrowBook.getStudent();

        if (studentService.findStdById(student.getId()) == null) {
            throw new ResourceNotFoundExc("No student record is found by id " + student.getId());
        }

        student = studentService.findStdById(student.getId());

        if (student.isBorrowBookBoolean()) {
            throw new InvalidRequestExc("The student id " + student.getId() + " already borrowed books");
        }

        if (borrowBook.getBooks().size() > 5) {
            throw new InvalidRequestExc("A student can't borrowed more then 5 books");
        }


        if (!borrowBook.getBooks().isEmpty()) {
            borrowBook.getBooks().forEach(book -> {
                bookRepository.findBookByIdAndQuantityIsGreaterThan(book.getId(), 0).map(saveBook -> {
                    saveBook.setQuantity(saveBook.getQuantity() - 1);
                    return bookRepository.save(saveBook);

                }).orElseThrow(() -> new ResourceNotFoundExc("No book record found by id " + book.getId()));
            });
        }

        //Updating Student Record
        student.setBorrowBookBoolean(true);

        studentRepository.save(student);

        return borrowBookRepository.save(borrowBook);

    }

    //************************Secured Use**********************//
    public Boolean updateBorrowBookAfterReturn(BorrowBook borrowBook) {
        return borrowBookRepository.findBorrowBooksByIdAndDeleteBorrowBookIsFalse(borrowBook.getId()).map(borrowBooks -> {

            Student student1 = borrowBooks.getStudent();

            if (studentService.findStdById(student1.getId()) == null) {
                throw new ResourceNotFoundExc("No student record is found by id " + student1.getId());
            }

            student1 = studentService.findStdById(student1.getId());

            if (!student1.isBorrowBookBoolean() || borrowBook.getBooks().isEmpty()) {
                throw new InvalidRequestExc("The student id " + student1.getId() + " do not borrow any book");
            }

            borrowBook.getBooks().forEach(book -> {
                bookRepository.findBookByIdAndQuantityIsGreaterThanEqual(book.getId(), 0).map(saveBook -> {
                    saveBook.setQuantity(saveBook.getQuantity() + 1);
                    return bookRepository.save(saveBook);

                }).orElseThrow(() -> new ResourceNotFoundExc("No book record found by id " + book.getId()));
            });

            //Updating Student Record
            borrowBooks.setReturnDate(LocalDate.now());
            int days = borrowBooks.getReturnDate().compareTo(borrowBooks.getBorrowDate());
            if (days > 2) {
                days = days - 2;
                student1.setFine(student1.getFine() + (days * 10));
            }
            student1.setBorrowBookBoolean(false);

            studentRepository.save(student1);

            borrowBookRepository.save(borrowBooks);
            return true;
        }).orElseThrow(() -> new ResourceNotFoundExc("No borrow record found by id: +" + borrowBook.getId()));

    }


    //************************Secured Use**************************//
    public BorrowBook updateBorrowBook(long id, BorrowBookDTO borrowBookDTO) {
        return borrowBookRepository.findBorrowBooksByIdAndDeleteBorrowBookIsFalse(id).map(borrowBook1 -> {
            borrowBook1.setStudent(borrowBookDTO.getStudent());
            borrowBook1.setBooks(borrowBookDTO.getBooks());
            borrowBook1.setBorrowDate(borrowBookDTO.getBorrowDate());
            borrowBook1.setReturnDate(borrowBookDTO.getReturnDate());
            return borrowBookRepository.save(borrowBook1);
        }).orElseThrow(() -> new ResourceNotFoundExc("No borrow record found by id: +" + id));

    }

    //************************Internal Use**********************//
    public Optional<BorrowBook> findOptionalBorrowBookById(long id) {
        return borrowBookRepository.findById(id);
    }


    //*************************Secured Use***********************//
    public BorrowBook findBorrowBookById(long id) {
        return borrowBookRepository.findBorrowBooksByIdAndDeleteBorrowBookIsFalse(id)
                .orElseThrow(() -> new ResourceNotFoundExc("No borrow record found by id: " + id));
    }

  //**************************Secured Use************************//
    public Boolean deleteById(long id) {
        return findOptionalBorrowBookById(id).map(borrowBook -> {
            Student student = borrowBook.getStudent();
            if (student.isBorrowBookBoolean()) {
                throw new InvalidRequestExc(" Student id " + borrowBook.getStudent().getId() + " borrowed book. Can't delete without return");
            }
            borrowBook.setDeleteBorrowBook(true);
            borrowBookRepository.save(borrowBook);
            return true;
        }).orElseThrow(() -> new ResourceNotFoundExc("No borrow record found by id " + id));
    }

    //**********************Secured Use************************//
    public Page<BorrowBook> searchBorrowRecord(long id, long stdId, long bookId, LocalDate borrowDate, LocalDate returnDate, PageRequest pageRequest) {


        Specification<BorrowBook> matchStudentId = BorrowBookSpecification.matchStudentId(stdId);
        Specification<BorrowBook> matchId = BorrowBookSpecification.matchId(id);
        Specification<BorrowBook> matchBookId = BorrowBookSpecification.matchBookId(bookId);
        Specification<BorrowBook> equalReturnDate = BorrowBookSpecification.equalReturnDate(returnDate);
        Specification<BorrowBook> sixMonthPrevRecord = BorrowBookSpecification.prevRecord(borrowDate);

        Specification<BorrowBook> specification = Specification.where(matchId).and(matchStudentId).and(matchBookId)
                .and(sixMonthPrevRecord)
                .and(equalReturnDate);
        return borrowBookRepository.findAll(specification, pageRequest);
    }

    public BorrowBook checkByStd(long id) {


        return borrowBookRepository.findBorrowBooksByStudentId(id)
                .orElseThrow(() -> new ResourceNotFoundExc("No borrow record found by id: " + id));

    }


    //*********************Secured Use*************************//
    public List<BorrowBook> checkEmpty() {
        Specification<BorrowBook> check = BorrowBookSpecification.matchEmpty();
        Specification<BorrowBook> specification = Specification.where(check);
        return borrowBookRepository.findAll(specification);
    }
}
