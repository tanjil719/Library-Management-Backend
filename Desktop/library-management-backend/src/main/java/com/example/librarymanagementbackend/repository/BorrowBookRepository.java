package com.example.librarymanagementbackend.repository;

import com.example.librarymanagementbackend.model.Book;
import com.example.librarymanagementbackend.model.BorrowBook;
import com.example.librarymanagementbackend.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;


public interface BorrowBookRepository extends JpaRepository<BorrowBook, Long>, JpaSpecificationExecutor<BorrowBook> {


    public Optional<BorrowBook> findBorrowBooksByIdAndDeleteBorrowBookIsFalse(long id);

    @Query("select distinct u.books from BorrowBook as u")
    public List<Book> findAllUniqueBooks();

    @Query("select distinct u.student.id from BorrowBook as u")
    public List<Long> findAllUniqueStudent();

    public Optional<BorrowBook> findBorrowBooksByStudentId(long id);


}
