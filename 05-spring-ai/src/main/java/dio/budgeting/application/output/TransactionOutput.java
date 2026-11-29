package dio.budgeting.application.output;

import dio.budgeting.domain.Transaction;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record TransactionOutput(
        String id,
        String description,
        String category,
        long amountInCents,
        BigDecimal valueInReais
) {
    public static TransactionOutput from(Transaction transaction) {
        BigDecimal value = BigDecimal.valueOf(transaction.getAmount())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        return new TransactionOutput(
                transaction.getId().uuid().toString(),
                transaction.getDescription(),
                transaction.getCategory().name(),
                transaction.getAmount(),
                value
        );
    }
}
