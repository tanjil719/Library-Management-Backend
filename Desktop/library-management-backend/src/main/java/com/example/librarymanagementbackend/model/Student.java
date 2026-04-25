package com.example.librarymanagementbackend.model;

import com.example.librarymanagementbackend.enums.Gender;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import javax.validation.Valid;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.time.LocalDate;

@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "students")
public class Student implements Serializable {
    private static final long serialVersionUID = 41256987455211L;

    @Id
    @GeneratedValue(generator = "native", strategy = GenerationType.SEQUENCE)
    @GenericGenerator(name = "native", strategy = "native")
    private long id;

    @NotNull(message = "Email must be not null")
    @Column(unique = true)
    @Email
    private String email;

    @Embedded
    @Valid
    @NotNull(message = "Name must not be null")
    private Name stdName;

    @Size(min = 2, max = 200, message = "Address length must be between {min} to {max} ")
    @Column(length = 200)
    private String address;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    @NotNull(message = "Birthday date must not be null")
    @JsonFormat(pattern = "dd-MM-yyyy")
    //@JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDate dateOfBirth;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @JsonIgnore
    private boolean borrowBookBoolean;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @JsonIgnore
    private boolean deleteStudent;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @JsonIgnore
    private int fine;

    @PrePersist
    public void prePersist() {
        this.stdName.setFullName(this.stdName.getFirstName() + " " + this.stdName.getLastName());
    }

    @PreUpdate
    public void preUpdate() {
        this.stdName.setFullName(this.stdName.getFirstName() + " " + this.stdName.getLastName());
    }

}
