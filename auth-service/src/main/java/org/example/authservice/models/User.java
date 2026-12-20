package org.example.authservice.models;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.sql.Timestamp;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name="Users")
@Getter
@Setter
public class User {
    @Id
    @GeneratedValue(strategy =GenerationType.UUID)
    private UUID id;
    @Column(nullable = false,unique = true)
    private String email;
    private String password_hash;
    @Column(name="status",nullable = false,length = 20)
    @Enumerated(EnumType.STRING)
    private UserStatus status;
    private Timestamp created_at;
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name="user_roles",joinColumns = @JoinColumn(name="user_id"))
    @Column(name="role_name",nullable = false,length = 50)
    private Set<String> roles =new HashSet<>();
    public User(String email,String password_hash,UserStatus status,Timestamp created_at){
        this.email=email;
        this.password_hash=password_hash;
        this.status=status;
        this.created_at=created_at;
    }

    public User() {
    }
    public void addRole(String role){
        this.roles.add(role);
    }
    public Set<String> getRoles(){
        return Collections.unmodifiableSet(roles);
    }
}
