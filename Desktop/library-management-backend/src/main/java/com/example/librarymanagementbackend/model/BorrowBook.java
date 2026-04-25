package com.example.librarymanagementbackend.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;


@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "borrowBookList")
public class BorrowBook implements Serializable {
    private static final long serialVersionUID = 8523146L;

    @Id
    @GeneratedValue(generator = "native", strategy = GenerationType.SEQUENCE)
    @GenericGenerator(name = "native", strategy = "native")
    private long id;

    @ManyToOne
    @NotNull(message = "Student details must not be null")
    private Student student;

    @ManyToMany
    @NotNull(message = "Book list must not be null")
    private List<Book> books;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @JsonIgnore
    private boolean deleteBorrowBook;


    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @JsonFormat(pattern = "dd-MM-yyyy")
    private LocalDate borrowDate;

    @JsonFormat(pattern = "dd-MM-yyyy")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDate returnDate;

    @PrePersist
    public void perPersist() {
        this.borrowDate = LocalDate.now();
    }

}
