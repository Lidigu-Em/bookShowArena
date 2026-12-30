package com.bookshow.movieservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Table(name = "theatres")
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Theatre {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    @Column(nullable = false, length = 150)
    private String name;
    @Column(nullable = false, length = 100)
    private String city;
    @Size(max = 120)
    @Column( length = 120)
    private String locality;
    @Size(max = 500)
    @Column(length = 500)
    private String address;

}
