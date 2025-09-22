package in.apcProject.moneymanager.controller;

import in.apcProject.moneymanager.dto.CategoryDTO;
import in.apcProject.moneymanager.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/categories")
public class CategoryController {


    private final CategoryService categoryService;

    @PostMapping("/{profileId}")
    public ResponseEntity<CategoryDTO> saveCategory(
            @PathVariable Long profileId,
            @RequestBody CategoryDTO categoryDTO) {
        CategoryDTO savedCategory = categoryService.saveCategory(profileId, categoryDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedCategory);
    }

    @GetMapping("/{profileId}")
    public ResponseEntity<List<CategoryDTO>> getCategories(@PathVariable Long profileId) {
        List<CategoryDTO> categories = categoryService.getCategoriesForUser(profileId);
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/{profileId}/type/{type}")
    public ResponseEntity<List<CategoryDTO>> getCategoriesByTypeForUser(
            @PathVariable Long profileId,
            @PathVariable String type) {
        List<CategoryDTO> list = categoryService.getCategoriesByTypeForUser(profileId, type);
        return ResponseEntity.ok(list);
    }

    @PutMapping("/{profileId}/{categoryId}")
    public ResponseEntity<CategoryDTO> updateCategory(
            @PathVariable Long profileId,
            @PathVariable Long categoryId,
            @RequestBody CategoryDTO categoryDTO) {
        CategoryDTO updatedCategory = categoryService.updateCategory(profileId, categoryId, categoryDTO);
        return ResponseEntity.ok(updatedCategory);
    }
}
