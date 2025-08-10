package ma.mostacho.ebank.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.mostacho.ebank.model.Account;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountDetailsDTO {
    private Long id;
    private String accountNumber;
    private BigDecimal balance;
    private String currency;
    private String accountType;
    private List<TransactionDTO> transactions;

    public static AccountDetailsDTO fromEntity(Account account, List<TransactionDTO> transactions) {
        return new AccountDetailsDTO(
                account.getId(),
                account.getAccountNumber(),
                account.getBalance(),
                account.getCurrency(),
                account.getAccountType(),
                transactions
        );
    }
}
