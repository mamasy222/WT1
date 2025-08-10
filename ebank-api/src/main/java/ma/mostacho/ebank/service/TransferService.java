package ma.mostacho.ebank.service;

import ma.mostacho.ebank.dto.TransferRequestDTO;
import ma.mostacho.ebank.model.Account;
import ma.mostacho.ebank.model.Transaction;
import ma.mostacho.ebank.repository.AccountRepository;
import ma.mostacho.ebank.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class TransferService {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Transactional
    public void executeTransfer(TransferRequestDTO transferRequest, Long userId) {
        // 1. Retrieve accounts
        Account fromAccount = accountRepository.findById(transferRequest.getFromAccountId())
                .orElseThrow(() -> new RuntimeException("Source account not found"));
        Account toAccount = accountRepository.findByAccountNumber(transferRequest.getToAccountNumber())
                .orElseThrow(() -> new RuntimeException("Destination account not found"));

        // 2. Security Check: User must own the source account
        if (!fromAccount.getOwner().getId().equals(userId)) {
            throw new AccessDeniedException("You do not have permission to transfer from this account.");
        }

        // 3. Validations
        if (fromAccount.getId().equals(toAccount.getId())) {
            throw new IllegalArgumentException("Source and destination accounts cannot be the same.");
        }
        if (fromAccount.getBalance().compareTo(transferRequest.getAmount()) < 0) {
            throw new IllegalArgumentException("Insufficient funds.");
        }
        if (transferRequest.getAmount().signum() <= 0) {
            throw new IllegalArgumentException("Transfer amount must be positive.");
        }

        // 4. Perform the transfer
        fromAccount.setBalance(fromAccount.getBalance().subtract(transferRequest.getAmount()));
        toAccount.setBalance(toAccount.getBalance().add(transferRequest.getAmount()));

        // 5. Record transactions
        Transaction debitTransaction = new Transaction(null, Instant.now(), transferRequest.getAmount().negate(), "DEBIT",
                "Transfer to " + toAccount.getAccountNumber() + ": " + transferRequest.getDescription(), fromAccount);
        Transaction creditTransaction = new Transaction(null, Instant.now(), transferRequest.getAmount(), "CREDIT",
                "Transfer from " + fromAccount.getAccountNumber() + ": " + transferRequest.getDescription(), toAccount);

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);
        transactionRepository.save(debitTransaction);
        transactionRepository.save(creditTransaction);
    }
}
