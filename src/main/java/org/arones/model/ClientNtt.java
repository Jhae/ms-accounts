package org.arones.model;

import java.time.OffsetDateTime;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;


@Entity
@Table(name = "clients")
@Getter @Setter @ToString
public class ClientNtt {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "doc_number")
    private String docNumber;
    @Column(name = "full_name")
    private String fullName;

    private String email;

    @CreationTimestamp
    @Column(name = "created_at")
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    @ToString.Exclude
    @OneToMany(fetch = FetchType.LAZY, mappedBy = "clientNtt")
    private List<AccountNtt> accountNtts;

    @ToString.Exclude
    @OneToMany(fetch = FetchType.LAZY, mappedBy = "clientNtt")
    private List<AccountNtt> externalAccNtts;


}
