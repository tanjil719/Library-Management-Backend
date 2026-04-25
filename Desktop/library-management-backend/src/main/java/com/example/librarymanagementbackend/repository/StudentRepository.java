package com.example.librarymanagementbackend.repository;

import com.example.librarymanagementbackend.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long>, JpaSpecificationExecutor<Student> {

    public Optional<Student> findStdByEmail(String email);

    public Optional<Student> findStudentByIdAndDeleteStudentIsFalse(long id);

    public Optional<Student> findStudentByEmailAndDeleteStudentIsFalse(String email);

    public List<Student> findAllByIdIn(List<Long> id);

    public List<Student> findAllByIdNotIn(List<Long> longList);

}
