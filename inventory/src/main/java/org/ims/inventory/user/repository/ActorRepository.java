package org.ims.inventory.repository;

import org.ims.inventory.user.Actor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ActorRepository extends JpaRepository<Actor, Integer> {
    Optional<Actor> findActorByEmailAddress(String emailAddress);
}
