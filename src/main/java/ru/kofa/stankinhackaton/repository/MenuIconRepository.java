package ru.kofa.stankinhackaton.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.kofa.stankinhackaton.model.CardApp;
import ru.kofa.stankinhackaton.model.MenuIcon;

import java.util.List;
import java.util.Map;

@Repository
public interface MenuIconRepository extends JpaRepository<MenuIcon, Long> {

    MenuIcon findByCard(CardApp card);

    List<MenuIcon> findByNameContainingIgnoreCase(String normalizedSearch);

    // Универсальный метод для поиска
    @Query("SELECT mi FROM MenuIcon mi WHERE " +
            "LOWER(mi.name) = LOWER(:search) OR " +
            "LOWER(mi.name) LIKE LOWER(CONCAT(:search, '%')) OR " +
            "LOWER(mi.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "EXISTS (SELECT c FROM mi.categories c WHERE LOWER(c) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<MenuIcon> findBySearchTerm(@Param("search") String search);
}
