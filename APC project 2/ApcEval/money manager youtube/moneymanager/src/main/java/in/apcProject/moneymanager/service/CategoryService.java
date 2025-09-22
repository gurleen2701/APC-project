package in.apcProject.moneymanager.service;

import in.apcProject.moneymanager.dto.CategoryDTO;
import in.apcProject.moneymanager.entity.CategoryEntity;
import in.apcProject.moneymanager.entity.ProfileEntity;
import in.apcProject.moneymanager.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    // save category for a given user
    public CategoryDTO saveCategory(Long profileId, CategoryDTO categoryDTO) {
        if (categoryRepository.existsByNameAndProfileId(categoryDTO.getName(), profileId)) {
            throw new RuntimeException("Category with this name already exists");
        }

        CategoryEntity newCategory = toEntity(categoryDTO, profileId);
        newCategory = categoryRepository.save(newCategory);
        return toDTO(newCategory);
    }

    // get categories for given user
    public List<CategoryDTO> getCategoriesForUser(Long profileId) {
        return categoryRepository.findByProfileId(profileId)
                .stream().map(this::toDTO).toList();
    }

    // get categories by type for given user
    public List<CategoryDTO> getCategoriesByTypeForUser(Long profileId, String type) {
        return categoryRepository.findByTypeAndProfileId(type, profileId)
                .stream().map(this::toDTO).toList();
    }

    public CategoryDTO updateCategory(Long profileId, Long categoryId, CategoryDTO dto) {
        CategoryEntity existingCategory = categoryRepository.findByIdAndProfileId(categoryId, profileId)
                .orElseThrow(() -> new RuntimeException("Category not found or not accessible"));
        existingCategory.setName(dto.getName());
        existingCategory.setIcon(dto.getIcon());
        existingCategory = categoryRepository.save(existingCategory);
        return toDTO(existingCategory);
    }

    // helper methods
    private CategoryEntity toEntity(CategoryDTO categoryDTO, Long profileId) {
        ProfileEntity profile = ProfileEntity.builder().id(profileId).build();
        return CategoryEntity.builder()
                .name(categoryDTO.getName())
                .icon(categoryDTO.getIcon())
                .profile(profile)
                .type(categoryDTO.getType())
                .build();
    }

    private CategoryDTO toDTO(CategoryEntity entity) {
        return CategoryDTO.builder()
                .id(entity.getId())
                .profileId(entity.getProfile() != null ? entity.getProfile().getId() : null)
                .name(entity.getName())
                .icon(entity.getIcon())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .type(entity.getType())
                .build();
    }
}
