package com.example.pfemanager.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "administrators")
@NoArgsConstructor
public class Admin extends User {

    @Override
    protected Role profileRole() {
        return Role.ADMINISTRATEUR;
    }
}
