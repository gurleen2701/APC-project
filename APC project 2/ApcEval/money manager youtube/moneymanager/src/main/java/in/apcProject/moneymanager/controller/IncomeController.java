package in.apcProject.moneymanager.controller;

import in.apcProject.moneymanager.dto.IncomeDTO;
import in.apcProject.moneymanager.service.IncomeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/incomes")
public class IncomeController {

    private final IncomeService incomeService;

    // Add a new income for a specific user
    @PostMapping("/{profileId}")
    public ResponseEntity<IncomeDTO> addIncome(
            @PathVariable Long profileId,
            @RequestBody IncomeDTO dto) {
        IncomeDTO saved = incomeService.addIncome(profileId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // Get current month incomes for a specific user
    @GetMapping("/{profileId}/current-month")
    public ResponseEntity<List<IncomeDTO>> getCurrentMonthIncomes(@PathVariable Long profileId) {
        LocalDate now = LocalDate.now();
        LocalDate startDate = now.withDayOfMonth(1);
        LocalDate endDate = now.withDayOfMonth(now.lengthOfMonth());

        List<IncomeDTO> incomes = incomeService.filterIncomes(profileId, startDate, endDate, "", null);
        return ResponseEntity.ok(incomes);
    }

    // Delete an income for a specific user
    @DeleteMapping("/{profileId}/{id}")
    public ResponseEntity<Void> deleteIncome(@PathVariable Long profileId, @PathVariable Long id) {
        incomeService.deleteIncome(profileId, id);
        return ResponseEntity.noContent().build();
    }
}
