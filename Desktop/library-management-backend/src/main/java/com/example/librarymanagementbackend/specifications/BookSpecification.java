package com.example.librarymanagementbackend.specifications;

import com.example.librarymanagementbackend.enums.BookGroup;
import com.example.librarymanagementbackend.model.Book;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Optional;

public class BookSpecification {
    public static Specification<Book> matchId(long id) {
        return (bookRoot, cq, cb) -> {

            if (id > 0) {
                return cb.equal(bookRoot.get("id"), id);
            }
            return cb.conjunction();
        };
    }

    public static Specification<Book> bookNameContaining(String bookName) {
        return (bookRoot, cq, cb) -> StringUtils.isEmpty(bookName) ? cb.conjunction() :
                cb.like(bookRoot.get("bookName"), "%" + bookName + "%");
    }

    public static Specification<Book> writerNameContaining(String writerName) {
        return (bookRoot, cq, cb) -> StringUtils.isEmpty(writerName) ? cb.conjunction() :
                cb.like(bookRoot.get("writerName"), "%" + writerName + "%");
    }


    public static Specification<Book> equalBookGroup(BookGroup bookGroup) {
        return (bookRoot, cq, cb) -> (bookGroup == null) ? cb.conjunction() : cb.equal(bookRoot.get("bookGroup"), bookGroup);

    }

    public static Specification<Book> quantityContaining(Optional<Integer> quantity) {
        return (bookRoot, cq, cb) ->
                quantity.isPresent() ? cb.equal(bookRoot.get("quantity"), quantity.get()) : cb.conjunction();
    }

    public static Specification<Book> checkDeleteBook(Optional<Boolean> deleteBook) {
        return (bookRoot, cq, cb) -> deleteBook
                .map(isBanned -> isBanned ? cb.isTrue(bookRoot.get("deleteBook")) : cb.isFalse(bookRoot.get("deleteBook")))
                .orElseGet(cb::conjunction);
    }
}
