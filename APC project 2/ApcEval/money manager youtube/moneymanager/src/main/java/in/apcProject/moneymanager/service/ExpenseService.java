package in.apcProject.moneymanager.service;

import in.apcProject.moneymanager.dto.ExpenseDTO;
import in.apcProject.moneymanager.entity.CategoryEntity;
import in.apcProject.moneymanager.entity.ExpenseEntity;
import in.apcProject.moneymanager.entity.ProfileEntity;
import in.apcProject.moneymanager.repository.CategoryRepository;
import in.apcProject.moneymanager.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final CategoryRepository categoryRepository;
    private final ExpenseRepository expenseRepository;

    // Add a new expense for a specific user
    public ExpenseDTO addExpense(Long profileId, ExpenseDTO dto) {
        ProfileEntity profile = ProfileEntity.builder().id(profileId).build();
        CategoryEntity category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        ExpenseEntity newExpense = toEntity(dto, profile, category);
        newExpense = expenseRepository.save(newExpense);
        return toDTO(newExpense);
    }

    // Get latest 5 expenses for a specific user
    public List<ExpenseDTO> getLatest5ExpensesForUser(Long profileId) {
        List<ExpenseEntity> list = expenseRepository.findTop5ByProfileIdOrderByDateDesc(profileId);
        return list.stream().map(this::toDTO).toList();
    }

    // Get total expenses for a specific user
    public BigDecimal getTotalExpenseForUser(Long profileId) {
        BigDecimal total = expenseRepository.findTotalExpenseByProfileId(profileId);
        return total != null ? total : BigDecimal.ZERO;
    }

    // Filter expenses for a specific user
    public List<ExpenseDTO> filterExpenses(Long profileId, LocalDate startDate, LocalDate endDate, String keyword, Sort sort) {
        List<ExpenseEntity> list = expenseRepository.findByProfileIdAndDateBetweenAndNameContainingIgnoreCase(profileId, startDate, endDate, keyword, sort);
        return list.stream().map(this::toDTO).toList();
    }

    // Delete expense for a specific user
    public void deleteExpense(Long profileId, Long expenseId) {
        ExpenseEntity entity = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new RuntimeException("Expense not found"));
        if (!entity.getProfile().getId().equals(profileId)) {
            throw new RuntimeException("Unauthorized to delete this expense");
        }
        expenseRepository.delete(entity);
    }

    // Notifications: Get expenses for a user on a specific date
    public List<ExpenseDTO> getExpensesForUserOnDate(Long profileId, LocalDate date) {
        List<ExpenseEntity> list = expenseRepository.findByProfileIdAndDate(profileId, date);
        return list.stream().map(this::toDTO).toList();
    }

    // Helper methods
    private ExpenseEntity toEntity(ExpenseDTO dto, ProfileEntity profile, CategoryEntity category) {
        return ExpenseEntity.builder()
                .name(dto.getName())
                .icon(dto.getIcon())
                .amount(dto.getAmount())
                .date(dto.getDate())
                .profile(profile)
                .category(category)
                .build();
    }

    private ExpenseDTO toDTO(ExpenseEntity entity) {
        return ExpenseDTO.builder()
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
