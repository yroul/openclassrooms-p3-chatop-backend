package com.openclassrooms.chatop.model;



import java.util.Date;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "\"USERS\"") 
/**
 * 
 * Entity name (User) does not match table name in DB (USERS, in uppercase and plural). In default, no table auto-creation so we need to match the name in DB
 * We need to "escape" the name in the @Table Annotation because as default behavior, every "table name" set in the annotation is transformed in lower case. Escaping like this prevent this default behavior
 */
public class User {

    @Id // Specifies the primary key of the entity.
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @NotBlank(message = "name cannot be null")
    @Size(max = 255)
    private String name;
    @Email
    @NotBlank(message = "email cannot be null")
    @Size(max = 255)
    private String email;
    @NotNull(message = "password cannot be null")
    @Size(min=8,max = 72)
    private String password;
    private Date createdAt;
    private Date updatedAt;

    @OneToMany(mappedBy = "owner")
    private List<Rental> rentals;

    public User() {}

    public User(String email, String name, String password) {
        this.email = email;
        this.name = name;
        this.password = password;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }
    
}
