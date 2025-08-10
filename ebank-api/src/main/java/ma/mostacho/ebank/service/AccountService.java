package ma.mostacho.ebank.service;

import ma.mostacho.ebank.dto.AccountDetailsDTO;
import ma.mostacho.ebank.dto.TransactionDTO;
import ma.mostacho.ebank.model.Account;
import ma.mostacho.ebank.repository.AccountRepository;
import ma.mostacho.ebank.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Transactional(readOnly = true)
    public List<Account> getAccountsByUserId(Long userId) {
        return accountRepository.findByOwnerId(userId);
    }

    @Transactional(readOnly = true)
    public AccountDetailsDTO getAccountDetails(Long accountId, Long userId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Error: Account not found."));

        // Security Check: Ensure the user owns the account
        if (!account.getOwner().getId().equals(userId)) {
            throw new AccessDeniedException("You do not have permission to view this account.");
        }

        // Fetch recent transactions (e.g., the first page of 10 transactions)
        Pageable pageable = PageRequest.of(0, 10);
        List<TransactionDTO> recentTransactions = transactionRepository
                .findByAccountIdOrderByTimestampDesc(accountId, pageable)
                .stream()
                .map(TransactionDTO::fromEntity)
                .collect(Collectors.toList());

        return AccountDetailsDTO.fromEntity(account, recentTransactions);
    }

    @Transactional(readOnly = true)
    public Page<TransactionDTO> getTransactionHistory(Long accountId, Long userId, int page, int size) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Error: Account not found."));

        // Security Check
        if (!account.getOwner().getId().equals(userId)) {
            throw new AccessDeniedException("You do not have permission to view this account's transactions.");
        }

        Pageable pageable = PageRequest.of(page, size);
        return transactionRepository.findByAccountIdOrderByTimestampDesc(accountId, pageable)
                .map(TransactionDTO::fromEntity);
    }
}
