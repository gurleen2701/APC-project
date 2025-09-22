package in.apcProject.moneymanager.service;

import in.apcProject.moneymanager.dto.ExpenseDTO;
import in.apcProject.moneymanager.dto.IncomeDTO;
import in.apcProject.moneymanager.dto.RecentTransactionDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static java.util.stream.Stream.concat;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final IncomeService incomeService;
    private final ExpenseService expenseService;

    public Map<String, Object> getDashboardData(Long profileId) {
        Map<String, Object> returnValue = new LinkedHashMap<>();

        // latest incomes & expenses for given user
        List<IncomeDTO> latestIncomes = incomeService.getLatest5IncomesForUser(profileId);
        List<ExpenseDTO> latestExpenses = expenseService.getLatest5ExpensesForUser(profileId);

        // merge them into a unified transaction list
        List<RecentTransactionDTO> recentTransactions = concat(
                latestIncomes.stream().map(income ->
                        RecentTransactionDTO.builder()
                                .id(income.getId())
                                .profileId(profileId)
                                .icon(income.getIcon())
                                .name(income.getName())
                                .amount(income.getAmount())
                                .date(income.getDate())
                                .createdAt(income.getCreatedAt())
                                .updatedAt(income.getUpdatedAt())
                                .type("income")
                                .build()),
                latestExpenses.stream().map(expense ->
                        RecentTransactionDTO.builder()
                                .id(expense.getId())
                                .profileId(profileId)
                                .icon(expense.getIcon())
                                .name(expense.getName())
                                .amount(expense.getAmount())
                                .date(expense.getDate())
                                .createdAt(expense.getCreatedAt())
                                .updatedAt(expense.getUpdatedAt())
                                .type("expense")
                                .build())
        )
                .sorted((a, b) -> {
                    int cmp = b.getDate().compareTo(a.getDate());
                    if (cmp == 0 && a.getCreatedAt() != null && b.getCreatedAt() != null) {
                        return b.getCreatedAt().compareTo(a.getCreatedAt());
                    }
                    return cmp;
                })
                .collect(Collectors.toList());

        // totals
        returnValue.put("totalBalance",
                incomeService.getTotalIncomeForUser(profileId)
                        .subtract(expenseService.getTotalExpenseForUser(profileId)));
        returnValue.put("totalIncome", incomeService.getTotalIncomeForUser(profileId));
        returnValue.put("totalExpense", expenseService.getTotalExpenseForUser(profileId));
        returnValue.put("recent5Expenses", latestExpenses);
        returnValue.put("recent5Incomes", latestIncomes);
        returnValue.put("recentTransactions", recentTransactions);

        return returnValue;
    }
}
