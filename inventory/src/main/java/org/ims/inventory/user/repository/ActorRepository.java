package org.ims.inventory.user.repository;

import org.ims.inventory.user.model.Actor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ActorRepository extends JpaRepository<Actor, Integer> {
    Optional<Actor> findActorByEmailAddress(String emailAddress);

    boolean existsByEmailAddress(String emailAddress);
}
