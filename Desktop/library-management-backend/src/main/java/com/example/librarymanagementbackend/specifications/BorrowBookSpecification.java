package com.example.librarymanagementbackend.specifications;

import com.example.librarymanagementbackend.model.Book;
import com.example.librarymanagementbackend.model.BorrowBook;
import com.example.librarymanagementbackend.model.Student;
import org.springframework.data.jpa.domain.Specification;

import javax.persistence.criteria.Path;
import java.time.LocalDate;
import java.util.Optional;

public class BorrowBookSpecification {
    public static Specification<BorrowBook> matchId(long id) {
        return (borrowBookRoot, cq, cb) -> {

            if (id > 0) {
                return cb.equal(borrowBookRoot.get("id"), id);
            }
            return cb.conjunction();
        };
    }

    public static Specification<BorrowBook> matchStudentId(long id) {
        return (borrowBookRoot, cq, cb) -> {
            if (id > 0) {
                Path<Student> student = borrowBookRoot.get("student");
                return cb.equal(student.get("id"), id);
            }

            return cb.conjunction();
        };
    }


    public static Specification<BorrowBook> equalBorrowDate(LocalDate borrowDate) {
        return (borrowBookRoot, cq, cb) -> (borrowDate == null) ? cb.conjunction() : cb.equal(borrowBookRoot.get("borrowDate"), borrowDate);

    }

    public static Specification<BorrowBook> equalReturnDate(LocalDate returnDate) {
        return (borrowBookRoot, cq, cb) -> (returnDate == null) ? cb.conjunction() : cb.equal(borrowBookRoot.get("returnDate"), returnDate);

    }


    public static Specification<BorrowBook> matchBookId(long bookId) {
        return (borrowBookRoot, cq, cb) -> {
            if (bookId > 0) {
                Path<Book> books = borrowBookRoot.join("books");
                return cb.equal(books.get("id"), bookId);
            }
            return cb.conjunction();
        };
    }

    public static Specification<BorrowBook> prevRecord(LocalDate borrowDate) {
        return (borrowBookRoot, cq, cb) -> {
            if (borrowDate != null) {
                //  LocalDate previousDate = borrowDate.minusMonths(6);
                return cb.between(borrowBookRoot.get("borrowDate"), borrowDate.minusMonths(6), borrowDate);

                //  return   cb.between(borrowBook.get("borrowDate"), borrowDate, previousDate );
            }
            return cb.conjunction();
        };


    }

    public static Specification<BorrowBook> matchEmpty() {
        return (borrowBookRoot, cq, cb) -> {
            return cb.isEmpty(borrowBookRoot.get("books"));

        };
    }

}
