package com.example.librarymanagementbackend.service;

import com.example.librarymanagementbackend.dto.StdDTO;
import com.example.librarymanagementbackend.enums.Gender;
import com.example.librarymanagementbackend.exceptions.InvalidRequestExc;
import com.example.librarymanagementbackend.exceptions.ResourceAlreadyExistExc;
import com.example.librarymanagementbackend.exceptions.ResourceNotFoundExc;
import com.example.librarymanagementbackend.model.BorrowBook;
import com.example.librarymanagementbackend.model.Student;
import com.example.librarymanagementbackend.repository.BorrowBookRepository;
import com.example.librarymanagementbackend.repository.StudentRepository;
import com.example.librarymanagementbackend.specifications.BorrowBookSpecification;
import com.example.librarymanagementbackend.specifications.StudentSpecification;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import javax.persistence.criteria.CriteriaBuilder;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import static org.springframework.data.jpa.domain.Specification.where;

@AllArgsConstructor
@Service
public class StdService {
    private final StudentRepository studentRepository;
    private final BorrowBookRepository borrowBookRepository;


    //*************************Internal Use***********************//
    public List<BorrowBook> searchForStudentOnly(long stdId) {
        Specification<BorrowBook> matchStudentId = BorrowBookSpecification.matchStudentId(stdId);
        Specification<BorrowBook> specification = Specification.where(matchStudentId);
        return borrowBookRepository.findAll(specification);
    }


    //**********************Secured Use (Controller Use)*************************//
    public Student saveStudent(Student student) {

        return studentRepository.findStdByEmail(student.getEmail()).map(oldStudent -> {
            if (!oldStudent.isDeleteStudent()) {
                throw new ResourceAlreadyExistExc("Student already exist by email: " + student.getEmail());
            }
            oldStudent.setDeleteStudent(false);
            return studentRepository.save(oldStudent);

        }).orElseGet(() -> {
            student.setId(0);
            return studentRepository.save(student);
        });


    }


    //***************************Internal Use************************//
    public Optional<Student> findOptionalStdByEmail(String email) {
        return studentRepository.findStdByEmail(email);
    }

    //****************************Internal Use**********************//
    public Optional<Student> findOptionalStdById(long id) {
        return studentRepository.findById(id);
    }

    //**************************Secured Use**********************//
    public Student findStdById(long id) {

        return studentRepository.findStudentByIdAndDeleteStudentIsFalse(id).
                orElseThrow(() -> new ResourceNotFoundExc("Student not found by Id: " + id));

    }


    //Secured Use
    public Student findStudentByEmail(String email) {

        return studentRepository.findStudentByEmailAndDeleteStudentIsFalse(email)
                .orElseThrow(() -> new ResourceNotFoundExc("Student not found by email: " + email));
    }

    //*************************Secured Use**********************//
    public Student updateStudent(long id, StdDTO stdDTO) {

        return studentRepository.findStudentByIdAndDeleteStudentIsFalse(id).map(oldStudent -> {

            Optional<Student> byEmail = findOptionalStdByEmail(stdDTO.getEmail());
            if (byEmail.isPresent() && id != byEmail.get().getId()) {
                throw new ResourceAlreadyExistExc("Student already exist by email: " + stdDTO.getEmail());
            }

            oldStudent.setStdName(stdDTO.getStdName());
            oldStudent.setAddress(stdDTO.getAddress());
            oldStudent.setEmail(stdDTO.getEmail());
            oldStudent.setGender(stdDTO.getGender());
            oldStudent.setDateOfBirth(stdDTO.getDateOfBirth());
            return studentRepository.save(oldStudent);
        }).orElseThrow(() -> new ResourceNotFoundExc("Student not found by Id: " + id));
    }

    private List<Student> getAllRecord() {
        return studentRepository.findAll();
    }


    //****************************Secured Use**************************//
    public Boolean updateDelete(long id) {
        return findOptionalStdById(id).map(oldStudent -> {
            oldStudent.setDeleteStudent(true);
            // return saveStudent1(oldStudent);
            studentRepository.save(oldStudent);
            return true;
        }).orElseThrow(() -> new ResourceNotFoundExc("Student not found by Id: " + id));
    }

    //***************************Internal Use***********************//
    private Boolean saveStudent1(Student oldStudent) {
        studentRepository.save(oldStudent);
        return true;
    }

    //*********************Secured Use (Controller Use)**********************//
    public Page<Student> searchStd(long id, String stdName, String email, String address, Gender gender, LocalDate dateOfBirth,
                                   Optional<Boolean> borrowBook, Optional<Boolean> deleteStudent, Optional<Integer> fine,
                                   PageRequest pageRequest) {

        if (findOptionalStdById(id).isPresent() && findOptionalStdById(id).get().isDeleteStudent()) {
            throw new InvalidRequestExc("Student id: " + id + " is deleted");
        }

        Specification<Student> matchId = StudentSpecification.matchId(id);
        Specification<Student> nameContaining = StudentSpecification.containingName(stdName);
        Specification<Student> emailContaining = StudentSpecification.emailContaining(email);
        Specification<Student> addressContaining = StudentSpecification.addressContaining(address);
        Specification<Student> equalGender = StudentSpecification.equalGender(gender);
        Specification<Student> fineContaining = StudentSpecification.checkfine(fine);
        Specification<Student> equalDateOfBirth = StudentSpecification.equalDateOfBirth(dateOfBirth);
        Specification<Student> checkBorrowBook = StudentSpecification.checkBorrowBookBoolean(borrowBook);
        Specification<Student> checkDeleteStudent = StudentSpecification.checkDeleteStudent(deleteStudent);


        Specification<Student> specification = where(matchId)
                .and(nameContaining)
                .and(emailContaining)
                .and(addressContaining)
                .and(checkDeleteStudent)
                .and(equalGender)
                .and(fineContaining)
                .and(equalDateOfBirth)
                .and(checkBorrowBook);
        return studentRepository.findAll(specification, pageRequest);
    }


    //*********************Secured Use*******************//
    public List<Student> checkWhoBorrow(boolean check) {
        List<Long> allUniqueStudent = borrowBookRepository.findAllUniqueStudent();
        if (check) {
            return studentRepository.findAllByIdIn(allUniqueStudent);
        } else {
            return studentRepository.findAllByIdNotIn(allUniqueStudent);
        }

    }


}
