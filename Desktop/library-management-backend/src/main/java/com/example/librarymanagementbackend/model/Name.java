package com.example.librarymanagementbackend.model;

import lombok.*;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.List;

@NoArgsConstructor
@Getter
@Setter
@ToString
@Embeddable
public class Name implements Serializable {
    private static final long serialVersionUID = 789456L;

    @NotNull(message = "First Name must not be null")
    @Size(min = 2, max = 50, message = "First name length should be between {min} to {max}")
    @Column(nullable = false, length = 50)
    private String firstName;

    @NotNull(message = "Last Name must not be null")
    @Size(min = 2, max = 50, message = "Last Name length should be between {min} to {max} ")
    @Column(nullable = false, length = 50)
    private String lastName;

    private String fullName;

    public Name(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.fullName = this.firstName + this.lastName;
    }



}
