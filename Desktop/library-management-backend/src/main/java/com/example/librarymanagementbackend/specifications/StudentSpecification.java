package com.example.librarymanagementbackend.specifications;

import com.example.librarymanagementbackend.enums.Gender;
import com.example.librarymanagementbackend.model.Name;
import com.example.librarymanagementbackend.model.Student;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import javax.persistence.criteria.Path;
import java.time.LocalDate;
import java.util.Optional;

public class StudentSpecification {
    public static Specification<Student> matchId(long id) {
        return (studentRoot, cq, cb) -> {

            if (id > 0) {
                return cb.equal(studentRoot.get("id"), id);
            }
            return cb.conjunction();

        };
    }



    public static Specification<Student> containingName(String stdName) {
        return (studentRoot, cq, cb) -> {
            if (!StringUtils.isEmpty(stdName)) {
                Path<Name> name = studentRoot.get("stdName");
                return cb.like(name.get("fullName"), "%" + stdName + "%");
            }
            return cb.conjunction();
           };
    }


    public static Specification<Student> emailContaining(String email) {
        return (studentRoot, cq, cb) -> StringUtils.isEmpty(email) ? cb.conjunction() :
                cb.like(studentRoot.get("email"), "%" + email + "%");
    }

    public static Specification<Student> equalGender(Gender gender) {
        return (studentRoot, cq, cb) -> (gender == null) ? cb.conjunction() : cb.equal(studentRoot.get("gender"), gender);

    }

    public static Specification<Student> equalDateOfBirth(LocalDate dateOfBirth) {
        return (studentRoot, cq, cb) -> (dateOfBirth == null) ? cb.conjunction() : cb.equal(studentRoot.get("dateOfBirth"), dateOfBirth);

    }

    public static Specification<Student> checkBorrowBookBoolean(Optional<Boolean> borrowBookBoolean) {
        return (studentRoot, cq, cb) -> borrowBookBoolean
                    .map(isBanned -> isBanned ? cb.isTrue(studentRoot.get("borrowBookBoolean")) : cb.isFalse(studentRoot.get("borrowBookBoolean")))
                .orElseGet(cb::conjunction);
    }

     public static Specification<Student> checkDeleteStudent(Optional<Boolean> deleteStudent) {
        return (studentRoot, cq, cb) -> deleteStudent
                    .map(isBanned -> isBanned ? cb.isTrue(studentRoot.get("deleteStudent")) : cb.isFalse(studentRoot.get("deleteStudent")))
                .orElseGet(cb::conjunction);
    }


    public static Specification<Student> checkfine(Optional<Integer> fine) {
        return (studentRoot, cq, cb) ->
                fine.isPresent() ? cb.equal(studentRoot.get("fine"), fine) : cb.conjunction();
    }

    public static Specification<Student> addressContaining(String address) {
        return (studentRoot, cq, cb) -> StringUtils.isEmpty(address) ? cb.conjunction() : cb.like(studentRoot.get("address"), "%" + address + "%");
    }

}
