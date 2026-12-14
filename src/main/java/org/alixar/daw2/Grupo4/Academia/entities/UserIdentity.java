package org.alixar.daw2.Grupo4.Academia.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;


@AllArgsConstructor
@Data

@Entity
@Table(name = "user_identities",
        uniqueConstraints = @UniqueConstraint(columnNames = {"provider", "provider_user_id"}))
@Getter
@Setter
@NoArgsConstructor
public class UserIdentity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 30)  private String provider;
    @Column(nullable = false)               private String providerUserId;
    private String providerUsername;
    private String email;
    @Column(length = 1000) private String avatarUrl;
    private LocalDateTime linkedAt;
    private LocalDateTime lastLoginAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;
}
