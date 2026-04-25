package com.example.librarymanagementbackend.dto;
import java.util.List;
import com.example.librarymanagementbackend.model.Book;
import com.example.librarymanagementbackend.model.Student;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import java.time.LocalDate;


@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class BorrowBookDTO {

    @ManyToOne
    private Student student;

    @ManyToMany
    private List<Book> books;


    @JsonFormat(pattern = "dd-MM-yyyy")
    private LocalDate borrowDate;

    @JsonFormat(pattern = "dd-MM-yyyy")
    private LocalDate returnDate;


}
