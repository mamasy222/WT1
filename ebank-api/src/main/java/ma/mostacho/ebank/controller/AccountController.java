package ma.mostacho.ebank.controller;

import ma.mostacho.ebank.dto.AccountDetailsDTO;
import ma.mostacho.ebank.model.Account;
import ma.mostacho.ebank.security.UserDetailsImpl;
import ma.mostacho.ebank.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import ma.mostacho.ebank.dto.TransactionDTO;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    @Autowired
    private AccountService accountService;

    @GetMapping
    public ResponseEntity<List<Account>> getUserAccounts(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<Account> accounts = accountService.getAccountsByUserId(userDetails.getId());
        return ResponseEntity.ok(accounts);
    }

    @GetMapping("/{accountId}")
    public ResponseEntity<AccountDetailsDTO> getAccountDetails(
            @PathVariable Long accountId,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        AccountDetailsDTO accountDetails = accountService.getAccountDetails(accountId, userDetails.getId());
        return ResponseEntity.ok(accountDetails);
    }

    @GetMapping("/{accountId}/transactions")
    public ResponseEntity<Page<TransactionDTO>> getTransactionHistory(
            @PathVariable Long accountId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        Page<TransactionDTO> transactions = accountService.getTransactionHistory(accountId, userDetails.getId(), page, size);
        return ResponseEntity.ok(transactions);
    }
}
