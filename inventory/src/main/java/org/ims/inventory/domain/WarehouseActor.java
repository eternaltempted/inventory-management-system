package org.ims.inventory.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;
import org.ims.inventory.util.Validator;

import java.time.OffsetDateTime;
import java.util.Objects;

/**
 * Клас для створення екземплярів користувачів підприємства для доступу до вебзастосунку
 */
@Entity
@Table(name = "warehouse_actor")
@Getter @NoArgsConstructor
public class WarehouseActor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Integer id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_id", unique = true, nullable = false)
    private Actor actor;

    @NotNull @NotBlank
    @Column(name = "password_hashed", nullable = false)
    private String passwordHashed;

    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "role", nullable = false)
    private Role role;

    @NotNull
    @Column(name = "created_at", updatable = false, nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", updatable = false)
    private WarehouseActor createdBy;

    public WarehouseActor(WarehouseActor issuer) {
        setActorOnCreate(issuer);
    }

    /**
     * Встановлює роль для користувача системи.
     * @param customer користувач, якому встановлюється роль
     * @param issuer користувач, який встановлює роль
     * @param role роль, яка встановлюється користувачу <code>customer</code>
     */
    public void updateRole(WarehouseActor customer, WarehouseActor issuer, Role role) {
        Validator.validateObject(role, "Роль");

        if (issuer.getRole() != Role.ADMINISTRATOR) {
            throw new SecurityException(
                    "Помилка: Недостатньо прав для виконання цієї операції."
            );
        }

        if (issuer == customer) {
            throw new IllegalStateException(
                    "Помилка: Неможливо змінити роль користувача."
            );
        }

        this.role = role;
    }

    /**
     * Встановлює користувача системи, що створює запис про користувача складу та час формування запису на поточний (з урахування часового поясу).
     * @param actor користувач системи, що створює запис. Використання параметра null забороняється.
     */
    private void setActorOnCreate(WarehouseActor actor) {
        this.createdBy = Objects.requireNonNull(actor);
        this.createdAt = OffsetDateTime.now();
    }
}
