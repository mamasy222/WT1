package ma.mostacho.ebank.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.mostacho.ebank.model.Transaction;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionDTO {
    private Long id;
    private Instant timestamp;
    private BigDecimal amount;
    private String transactionType;
    private String description;

    public static TransactionDTO fromEntity(Transaction transaction) {
        return new TransactionDTO(
                transaction.getId(),
                transaction.getTimestamp(),
                transaction.getAmount(),
                transaction.getTransactionType(),
                transaction.getDescription()
        );
    }
}
