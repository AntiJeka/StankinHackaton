package ru.kofa.stankinhackaton.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.kofa.stankinhackaton.model.IconMenu;

@Repository
public interface IconMenuRepository extends JpaRepository<IconMenu, Long> {
}
