package com.example.librarymanagementbackend.dto;

import com.example.librarymanagementbackend.enums.BookGroup;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;


@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class BookDTO {


    private String bookName;

    private String writerName;

    @Enumerated(value = EnumType.STRING)
    private BookGroup bookGroup;

    private int quantity;

}
