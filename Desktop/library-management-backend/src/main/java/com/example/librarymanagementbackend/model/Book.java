package com.example.librarymanagementbackend.model;

import com.example.librarymanagementbackend.enums.BookGroup;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;

@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "books")
public class Book implements Serializable {
    private static final long serialVersionUID = 1230456L;

    @Id
    @GeneratedValue(generator = "native", strategy = GenerationType.SEQUENCE)
    @GenericGenerator(strategy = "native", name = "native")
    private long id;

    @NotNull(message = "Book name must not be null")
    @Size(min = 2, max = 50, message = "Book name length must be between {min} to {max}")
    @Column(nullable = false, length = 50, unique = true)
    private String bookName;

    @NotNull(message = "Writer name must not be null")
    @Size(min = 2, max = 50, message = "Writer name length must be between {min} to {max}")
    @Column(nullable = false, length = 50)
    private String writerName;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @JsonIgnore
    private boolean deleteBook;

    @Enumerated(value = EnumType.STRING)
    @NotNull(message = "Group must not be null")
    private BookGroup bookGroup;

    @NotNull(message = "Quantity must not be null")
    private int quantity;


}
