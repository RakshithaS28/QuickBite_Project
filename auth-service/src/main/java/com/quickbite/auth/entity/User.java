package com.quickbite.auth.entity;

import jakarta.persistence.*;

@Entity
@Table(name="users")
public class User {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false, unique=true, length=120) private String email;
    @Column(nullable=false, length=100) private String name;
    @Column(nullable=false) private String password;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=30) private Role role;
    public User() {}
    public User(String email,String name,String password,Role role){this.email=email;this.name=name;this.password=password;this.role=role;}
    public Long getId(){return id;} public String getEmail(){return email;} public String getName(){return name;} public String getPassword(){return password;} public Role getRole(){return role;}
    public void setId(Long id){this.id=id;} public void setEmail(String email){this.email=email;} public void setName(String name){this.name=name;} public void setPassword(String password){this.password=password;} public void setRole(Role role){this.role=role;}
}
