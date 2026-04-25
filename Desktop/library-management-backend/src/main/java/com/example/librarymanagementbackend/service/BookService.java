package com.example.librarymanagementbackend.service;

import com.example.librarymanagementbackend.dto.BookDTO;
import com.example.librarymanagementbackend.enums.BookGroup;
import com.example.librarymanagementbackend.exceptions.InvalidRequestExc;
import com.example.librarymanagementbackend.exceptions.ResourceAlreadyExistExc;
import com.example.librarymanagementbackend.exceptions.ResourceNotFoundExc;
import com.example.librarymanagementbackend.model.Book;
import com.example.librarymanagementbackend.model.BorrowBook;
import com.example.librarymanagementbackend.repository.BookRepository;
import com.example.librarymanagementbackend.repository.BorrowBookRepository;
import com.example.librarymanagementbackend.specifications.BookSpecification;
import com.example.librarymanagementbackend.specifications.BorrowBookSpecification;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.springframework.data.jpa.domain.Specification.where;

@AllArgsConstructor
@Service
public class BookService {
    private final BookRepository bookRepository;
    private final BorrowBookRepository borrowBookRepository;

    //********************Secured Use********************//
    public Book saveBook(Book book) {
        return bookRepository.findBookByBookName(book.getBookName()).map(oldBook -> {
            if (!oldBook.isDeleteBook()) {
                throw new ResourceAlreadyExistExc("Book already exist with name: " + oldBook.getBookName());
            }
            oldBook.setDeleteBook(false);
            return bookRepository.save(oldBook);
        }).orElseGet(() -> {
            book.setId(0);
            return bookRepository.save(book);
        });

    }


    //************************Internal Use*********************//
    private Book getById(long id) {
        return bookRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundExc("Book not found by Id: " + id));
    }


    //************************Internal Use********************//
    public Optional<Book> findOptionalBookByBookName(String bookName) {
        return bookRepository.findBookByBookName(bookName);
    }

    //************************Secured Use*********************//
    public Boolean updateDelete(long id) {
        return findOptionalBookById(id).map(oldBook -> {
            oldBook.setDeleteBook(true);
            return savebook1(oldBook);
        }).orElseThrow(() -> new ResourceNotFoundExc("Book not found by Id: " + id));
    }

    //*************************Internal Use********************//
    private Boolean savebook1(Book oldBook) {
        bookRepository.save(oldBook);
        return true;
    }


    //************************Secured Use**********************//
    public Book findBookByBookName(String bookName) {

        return bookRepository.findBookByBookNameAndDeleteBookIsFalse(bookName)
                .orElseThrow(() -> new ResourceNotFoundExc("Book not found by name : " + bookName));
    }

    //**************************Internal Use******************//
    public Optional<Book> findOptionalBookById(long id) {
        return bookRepository.findById(id);
    }


    //*****************************Secured Use****************************//
    public Book findBookById(long id) {

        return bookRepository.findBookByIdAndDeleteBookIsFalse(id)
                .orElseThrow(() -> new ResourceNotFoundExc("Book not found by id: " + id));

    }

    //********************************Secured Use*****************************//
    public Book updateBook(long id, BookDTO bookDTO) {

        return bookRepository.findBookByIdAndDeleteBookIsFalse(id).map(oldBook -> {
            Optional<Book> byBookName = findOptionalBookByBookName(bookDTO.getBookName());
            if (byBookName.isPresent() && id != byBookName.get().getId()) {
                throw new ResourceAlreadyExistExc("Book already exist by name : " + bookDTO.getBookName());
            }

            oldBook.setBookName(bookDTO.getBookName());
            oldBook.setWriterName(bookDTO.getWriterName());
            oldBook.setBookGroup(bookDTO.getBookGroup());
            oldBook.setQuantity(bookDTO.getQuantity());
            return bookRepository.save(oldBook);
        }).orElseThrow(() -> new ResourceNotFoundExc("Book not found by Id: " + id));
    }


    //***********************************Secured Use*********************************//
    public Page<Book> searchBook(long id, String writerName, BookGroup bookGroup,
                                 Optional<Integer> quantity, Optional<Boolean> deleteBook, PageRequest pageRequest) {

        if (findOptionalBookById(id).isPresent() && findOptionalBookById(id).get().isDeleteBook()) {
            throw new InvalidRequestExc("Book id: " + id + " is deleted");
        }


        Specification<Book> matchBookId = BookSpecification.matchId(id);
        Specification<Book> nameContaining = BookSpecification.writerNameContaining(writerName);
        Specification<Book> equalBookGroup = BookSpecification.equalBookGroup(bookGroup);
        Specification<Book> quantityContaining = BookSpecification.quantityContaining(quantity);
        Specification<Book> checkDeleteBook = BookSpecification.checkDeleteBook(deleteBook);

        Specification<Book> specification = where(matchBookId)
                .and(nameContaining)
                .and(equalBookGroup)
                .and(quantityContaining)
                .and(checkDeleteBook);
        return bookRepository.findAll(specification, pageRequest);

    }

    public List<Book> checkWhichBorrow(boolean check) {

        List<Book> allUniqueBooks = borrowBookRepository.findAllUniqueBooks();
        if (check) {
            return allUniqueBooks;
        } else {
            List<Long> collect = borrowBookRepository.findAllUniqueBooks().stream().map(Book::getId).collect(Collectors.toList());
            return bookRepository.findAllByIdNotIn(collect);
        }
    }


    private List<Book> getAllRecord() {
        return bookRepository.findAll();
    }


}
