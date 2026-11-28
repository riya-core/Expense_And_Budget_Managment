# Hook for Person 1 (TransactionService)

```java
private final BudgetAlertService budgetAlertService;   // inject

@Transactional
public TransactionResponse create(TransactionRequest req) {
    Transaction saved = transactionRepository.save(entity);
    budgetAlertService.check(saved);      // <-- the one line Person 2 needs
    return mapper.toResponse(saved);
}
// also call it in update(); skip it in delete().
```
`check()` ignores INCOME transactions and transactions with no budget, so it is always safe to call.
