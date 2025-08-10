package ma.mostacho.ebank.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class TransferRequestDTO {
    private Long fromAccountId;
    private String toAccountNumber;
    private BigDecimal amount;
    private String description;
}
