package ru.kofa.stankinhackaton.service.menu;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.kofa.stankinhackaton.exception.CardNotFoundException;
import ru.kofa.stankinhackaton.model.CardApp;
import ru.kofa.stankinhackaton.model.IconMenu;
import ru.kofa.stankinhackaton.model.MenuIcon;
import ru.kofa.stankinhackaton.repository.*;
import ru.kofa.stankinhackaton.request.CategoryListRequest;

import javax.sql.rowset.serial.SerialBlob;
import java.io.IOException;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class MenuService implements IMenuService{
    private final MenuIconRepository menuIconRepository;
    private final IconMenuRepository iconMenuRepository;
    private final CardRepository cardRepository;
    private final IconCardRepository iconCardRepository;
    private final ScreenshotRepository screenshotRepository;
    private final ReviewRepository reviewRepository;

    // <== MENU ==>

    @Override
    public List<MenuIcon> getAllMenuIcon() {
        return menuIconRepository.findAll();
    }

    @Override
    public MenuIcon getMenuApp(Long id) {
        return menuIconRepository.findById(id)
                .orElseThrow(() -> new CardNotFoundException("Menu not found"));
    }

    @Override
    public void deleteMenuApp(Long id) {
        MenuIcon menuIcon = getMenuApp(id);
        CardApp cardApp = menuIcon.getCard();

        cardRepository.delete(cardApp);
    }

    @Override
    public List<MenuIcon> getCategoryList(CategoryListRequest request) {
        List<String> requestedCategories = request.getCategories();

        if (requestedCategories == null || requestedCategories.isEmpty()) {
            return menuIconRepository.findAll();
        }

        return menuIconRepository.findAll().stream()
                .filter(menuIcon -> menuIcon.getCategories() != null)
                .filter(menuIcon -> {
                    List<String> menuCategories = menuIcon.getCategories();
                    return menuCategories.stream()
                            .anyMatch(requestedCategories::contains);
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<MenuIcon> getNameList(String name) {
        if (name == null || name.trim().isEmpty()) {
            return menuIconRepository.findAll();
        }

        String normalizedSearch = name.trim().toLowerCase();
        return menuIconRepository.findBySearchTerm(normalizedSearch);
    }

    // <== MENU ICON ==>

    @Override
    public MenuIcon updateMenuIcon(MultipartFile file, Long id) {
        MenuIcon menuIcon = getMenuApp(id);

        try {
            IconMenu icon = menuIcon.getIcon();
            icon.setFileName(file.getOriginalFilename());
            icon.setFileType(file.getContentType());
            icon.setImage(new SerialBlob(file.getBytes()));

            iconMenuRepository.save(icon);

        } catch(SQLException | IOException e) {
            throw new RuntimeException(e.getMessage());
        }
        return menuIcon;
    }

    @Override
    public MenuIcon addIconMenu(MultipartFile file, Long menuId) {
        MenuIcon menuIcon = getMenuApp(menuId);

        try {
            IconMenu iconMenu = menuIcon.getIcon();
            if (iconMenu == null) {
                iconMenu = new IconMenu();
            }

            iconMenu.setFileName(file.getOriginalFilename());
            iconMenu.setFileType(file.getContentType());
            iconMenu.setImage(new SerialBlob(file.getBytes()));
            iconMenu.setMenu(menuIcon);

            iconMenuRepository.save(iconMenu);

            menuIcon.setIcon(iconMenu);

            menuIconRepository.save(menuIcon);

        } catch (SQLException | IOException e) {
            throw new RuntimeException("Error saving menu icon: " + e.getMessage());
        }

        return menuIcon;
    }

    @Override
    public MenuIcon deleteIconMenu(Long id) {
        MenuIcon menuIcon = getMenuApp(id);

        if (menuIcon.getIcon() != null) {
            IconMenu iconMenu = menuIcon.getIcon();
            menuIcon.setIcon(null);
            iconMenuRepository.delete(iconMenu);
            menuIconRepository.save(menuIcon);
        }

        return menuIcon;
    }
}
