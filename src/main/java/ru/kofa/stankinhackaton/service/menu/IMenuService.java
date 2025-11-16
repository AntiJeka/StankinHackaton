package ru.kofa.stankinhackaton.service.menu;

import org.springframework.web.multipart.MultipartFile;
import ru.kofa.stankinhackaton.model.MenuIcon;
import ru.kofa.stankinhackaton.request.CategoryListRequest;

import java.util.List;

public interface IMenuService {
    List<MenuIcon> getAllMenuIcon();

    MenuIcon getMenuApp(Long id);
    MenuIcon updateMenuIcon(MultipartFile file, Long id);
    MenuIcon addIconMenu(MultipartFile file, Long id);

    MenuIcon deleteIconMenu(Long id);
    void deleteMenuApp(Long id);

    List<MenuIcon> getCategoryList(CategoryListRequest request);

    List<MenuIcon> getNameList(String name);
}
