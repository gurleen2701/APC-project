package in.apcProject.moneymanager.service;

import in.apcProject.moneymanager.dto.IncomeDTO;
import in.apcProject.moneymanager.entity.CategoryEntity;
import in.apcProject.moneymanager.entity.IncomeEntity;
import in.apcProject.moneymanager.entity.ProfileEntity;
import in.apcProject.moneymanager.repository.CategoryRepository;
import in.apcProject.moneymanager.repository.IncomeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IncomeService {

    private final CategoryRepository categoryRepository;
    private final IncomeRepository incomeRepository;

    // Add a new income for a specific user
    public IncomeDTO addIncome(Long profileId, IncomeDTO dto) {
        ProfileEntity profile = ProfileEntity.builder().id(profileId).build();
        CategoryEntity category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        IncomeEntity newIncome = toEntity(dto, profile, category);
        newIncome = incomeRepository.save(newIncome);
        return toDTO(newIncome);
    }

    // Get latest 5 incomes for a specific user
    public List<IncomeDTO> getLatest5IncomesForUser(Long profileId) {
        List<IncomeEntity> list = incomeRepository.findTop5ByProfileIdOrderByDateDesc(profileId);
        return list.stream().map(this::toDTO).toList();
    }

    // Get total income for a specific user
    public BigDecimal getTotalIncomeForUser(Long profileId) {
        BigDecimal total = incomeRepository.findTotalIncomeByProfileId(profileId);
        return total != null ? total : BigDecimal.ZERO;
    }

    // Filter incomes for a specific user
    public List<IncomeDTO> filterIncomes(Long profileId, LocalDate startDate, LocalDate endDate, String keyword, Sort sort) {
        List<IncomeEntity> list = incomeRepository.findByProfileIdAndDateBetweenAndNameContainingIgnoreCase(profileId, startDate, endDate, keyword, sort);
        return list.stream().map(this::toDTO).toList();
    }

    // Delete income for a specific user
    public void deleteIncome(Long profileId, Long incomeId) {
        IncomeEntity entity = incomeRepository.findById(incomeId)
                .orElseThrow(() -> new RuntimeException("Income not found"));
        if (!entity.getProfile().getId().equals(profileId)) {
            throw new RuntimeException("Unauthorized to delete this income");
        }
        incomeRepository.delete(entity);
    }

    // Helper methods
    private IncomeEntity toEntity(IncomeDTO dto, ProfileEntity profile, CategoryEntity category) {
        return IncomeEntity.builder()
                .name(dto.getName())
                .icon(dto.getIcon())
                .amount(dto.getAmount())
                .date(dto.getDate())
                .profile(profile)
                .category(category)
                .build();
    }

    private IncomeDTO toDTO(IncomeEntity entity) {
        return IncomeDTO.builder()
                .id(entity.getId())
                .name(entity.getName())
                .icon(entity.getIcon())
                .categoryId(entity.getCategory() != null ? entity.getCategory().getId() : null)
                .categoryName(entity.getCategory() != null ? entity.getCategory().getName() : "N/A")
                .amount(entity.getAmount())
                .date(entity.getDate())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
