package com.fixflow.identity.entity;

import com.fixflow.identity.constant.EntityConstants;
import com.fixflow.identity.constant.ValidationConstants;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = EntityConstants.USERS_TABLE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = EntityConstants.FIRST_NAME_COLUMN, nullable = false, length = ValidationConstants.FIRST_NAME_MAX_LENGTH)
    private String firstName;

    @Column(name = EntityConstants.LAST_NAME_COLUMN, nullable = false, length = ValidationConstants.LAST_NAME_MAX_LENGTH)
    private String lastName;

    @Column(name = EntityConstants.EMAIL_COLUMN, nullable = false, unique = true, length = ValidationConstants.EMAIL_MAX_LENGTH)
    private String email;

    @Column(name = EntityConstants.PASSWORD_COLUMN, nullable = false, length = EntityConstants.PASSWORD_MAX_LENGTH)
    private String password;

    @Column(name = EntityConstants.PHONE_NUMBER_COLUMN, length = ValidationConstants.PHONE_NUMBER_MAX_LENGTH)
    private String phoneNumber;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = EntityConstants.USER_ROLES_TABLE,
            joinColumns = @JoinColumn(name = EntityConstants.USER_ID_COLUMN, referencedColumnName = EntityConstants.ID_COLUMN),
            inverseJoinColumns = @JoinColumn(name = EntityConstants.ROLE_ID_COLUMN, referencedColumnName = EntityConstants.ID_COLUMN)
    )
    @Builder.Default
    private Set<Role> roles = new HashSet<>();

    @CreationTimestamp
    @Column(name = EntityConstants.CREATED_AT_COLUMN, nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = EntityConstants.UPDATED_AT_COLUMN, nullable = false)
    private LocalDateTime updatedAt;

    public void addRole(Role role) {
        this.roles.add(role);
    }

    public void removeRole(Role role) {
        this.roles.remove(role);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(id, user.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", email='" + email + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
