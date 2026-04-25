package com.example.librarymanagementbackend.repository;

import com.example.librarymanagementbackend.enums.BookGroup;
import com.example.librarymanagementbackend.model.Book;
import com.example.librarymanagementbackend.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long>, JpaSpecificationExecutor<Book> {
    public Optional<Book> findBookByBookName(String  bookName);

    public List<Book> findAllByIdNotIn(List<Long> ids);

    public Optional<Book> findBookByBookNameAndDeleteBookIsFalse(String bookName);

    public Optional<Book> findBookByIdAndDeleteBookIsFalse(long id);

    public Optional<Book> findBookByIdAndQuantityIsGreaterThan(long id, int quantity);

     public Optional<Book> findBookByIdAndQuantityIsGreaterThanEqual(long id, int quantity);
}
