package in.apcProject.moneymanager.controller;

import in.apcProject.moneymanager.dto.ExpenseDTO;
import in.apcProject.moneymanager.service.ExpenseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    // Add a new expense for a specific user
    @PostMapping("/{profileId}")
    public ResponseEntity<ExpenseDTO> addExpense(
            @PathVariable Long profileId,
            @RequestBody ExpenseDTO dto) {
        ExpenseDTO saved = expenseService.addExpense(profileId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // Get current month expenses for a specific user
    @GetMapping("/{profileId}/current-month")
    public ResponseEntity<List<ExpenseDTO>> getCurrentMonthExpenses(@PathVariable Long profileId) {
        LocalDate now = LocalDate.now();
        LocalDate startDate = now.withDayOfMonth(1);
        LocalDate endDate = now.withDayOfMonth(now.lengthOfMonth());

        List<ExpenseDTO> expenses = expenseService.filterExpenses(profileId, startDate, endDate, "", null);
        return ResponseEntity.ok(expenses);
    }

    // Delete an expense for a specific user
    @DeleteMapping("/{profileId}/{id}")
    public ResponseEntity<Void> deleteExpense(@PathVariable Long profileId, @PathVariable Long id) {
        expenseService.deleteExpense(profileId, id);
        return ResponseEntity.noContent().build();
    }
}
