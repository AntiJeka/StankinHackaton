package ru.kofa.stankinhackaton.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.kofa.stankinhackaton.exception.CardNotFoundException;
import ru.kofa.stankinhackaton.model.MenuIcon;
import ru.kofa.stankinhackaton.request.CategoryListRequest;
import ru.kofa.stankinhackaton.response.ApiResponse;
import ru.kofa.stankinhackaton.service.menu.IMenuService;

import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@RestController
@AllArgsConstructor
public class MenuController {
    private final IMenuService menuService;

    // <== MENU ==>

    @GetMapping("/all")
    public ResponseEntity<ApiResponse> getAllApp() {
        List<MenuIcon> menuIcons = menuService.getAllMenuIcon();
        return ResponseEntity.ok(new ApiResponse("Success", menuIcons));
    }

    @GetMapping("/menu/get/category")
    public ResponseEntity<ApiResponse> getCategoryList(@RequestBody CategoryListRequest request) {
        List<MenuIcon> list = menuService.getCategoryList(request);
        return ResponseEntity.ok(new ApiResponse("Success", list));
    }

    @GetMapping("/menu/get/name")
    public ResponseEntity<ApiResponse> getNameList(@RequestParam String name) {
        List<MenuIcon> list = menuService.getNameList(name);
        if (list == null) {
            return ResponseEntity.status(NOT_FOUND).body(new ApiResponse("Success", null));
        }
        return ResponseEntity.ok(new ApiResponse("Success", list));
    }

    @DeleteMapping("/menu/{menuId}/delete/menu")
    public ResponseEntity<ApiResponse> deleteMenuApp(@PathVariable Long menuId) {
        try {
            MenuIcon menuIcon = menuService.getMenuApp(menuId);
            if (menuIcon != null) {
                menuService.deleteMenuApp(menuId);
                return ResponseEntity.ok(new ApiResponse("Delete men app success", menuIcon));
            }
        } catch (CardNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND).body(new ApiResponse("Not found menu app", null));
        }
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse("Delete failed", HttpStatus.INTERNAL_SERVER_ERROR));
    }

    // <== MENU ICON ==>

    @PutMapping("/menu/{menuId}/update/image")
    public ResponseEntity<ApiResponse> updateMenuIcon(@RequestParam MultipartFile file, @PathVariable Long menuId) {
        try {
            MenuIcon menuIcon = menuService.updateMenuIcon(file, menuId);
            return ResponseEntity.ok(new ApiResponse("Success", menuIcon));
        } catch (CardNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND).body(new ApiResponse("Not found card", null));
        }
    }

    @PostMapping("/menu/{menuId}/add/icon")
    public ResponseEntity<ApiResponse> addIconMenu(@RequestParam MultipartFile file, @PathVariable Long menuId) {
        try {
            MenuIcon menuIcon = menuService.addIconMenu(file, menuId);
            return ResponseEntity.ok(new ApiResponse("Success", menuIcon));
        } catch (CardNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND).body(new ApiResponse("Not found card", null));
        }
    }

    @DeleteMapping("/menu/{menuId}/delete/icon")
    public ResponseEntity<ApiResponse> deleteIconMenu(@PathVariable Long menuId) {
        try {
            MenuIcon menuIcon = menuService.deleteIconMenu(menuId);
            return ResponseEntity.ok(new ApiResponse("Delete icon success", menuIcon));
        } catch (CardNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND).body(new ApiResponse("Not found menu app", null));
        }

    }


}
