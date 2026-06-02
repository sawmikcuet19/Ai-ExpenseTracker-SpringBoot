package com.aiExpenseTracker.service;

import com.aiExpenseTracker.dto.request.TransactionRequest;
import com.aiExpenseTracker.dto.response.TransactionAnalysisResponse;
import com.aiExpenseTracker.dto.response.TransactionResponse;
import com.aiExpenseTracker.model.Transaction;
import com.aiExpenseTracker.model.Category;
import com.aiExpenseTracker.model.User;
import com.aiExpenseTracker.exception.AppException;
import com.aiExpenseTracker.repository.TransactionRepository;
import com.aiExpenseTracker.repository.CategoryRepository;
import com.aiExpenseTracker.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final GeminiService geminiService;
    private final ObjectMapper objectMapper;

    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactions(Long userId, LocalDate startDate,
                                                     LocalDate endDate, Long categoryId,
                                                     String type, String search, int limit, int offset) {
        PageRequest page = PageRequest.of(offset / limit, limit);
        List<Transaction> list = transactionRepository.findFilteredTransactions(
                userId, startDate, endDate, categoryId, type, search, page);
        return list.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TransactionResponse getById(Long id, Long userId) {
        Transaction txn = transactionRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Transaction not found"));
        if (!txn.getUser().getId().equals(userId)) {
            throw AppException.notFound("Transaction not found");
        }
        return toResponse(txn);
    }

    @Transactional
    public TransactionResponse create(Long userId, TransactionRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> AppException.notFound("User not found"));
        Transaction txn = new Transaction();
        txn.setUser(user);
        if (req.getCategoryId() != null) {
            Category cat = categoryRepository.findById(req.getCategoryId())
                    .orElseThrow(() -> AppException.badRequest("Category not found"));
            txn.setCategory(cat);
        }
        txn.setAmount(req.getAmount());
        txn.setType(req.getType());
        txn.setDescription(req.getDescription());
        txn.setNotes(req.getNotes());
        txn.setTransactionDate(req.getTransactionDate());
        txn = transactionRepository.save(txn);
        return toResponse(txn);
    }

    @Transactional
    public TransactionResponse update(Long id, Long userId, TransactionRequest req) {
        Transaction txn = transactionRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Transaction found"));
        if (!txn.getUser().getId().equals(userId)) {
            throw AppException.notFound("Transaction not found");
        }
        
        if (req.getCategoryId() != null) {
            Category cat = categoryRepository.findById(req.getCategoryId())
                    .orElseThrow(() -> AppException.badRequest("Category not found"));
            txn.setCategory(cat);
        } else {
            txn.setCategory(null); // Explicitly set to null if categoryId is missing/null in request
        }
        
        if (req.getAmount() != null) txn.setAmount(req.getAmount());
        if (req.getType() != null) txn.setType(req.getType());
        if (req.getDescription() != null) txn.setDescription(req.getDescription());
        if (req.getNotes() != null) txn.setNotes(req.getNotes());
        if (req.getTransactionDate() != null) txn.setTransactionDate(req.getTransactionDate());
        
        txn = transactionRepository.save(txn);
        return toResponse(txn);
    }

    @Transactional
    public void delete(Long id, Long userId) {
        Transaction txn = transactionRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Transaction not found"));
        if (!txn.getUser().getId().equals(userId)) {
            throw AppException.notFound("Transaction not found");
        }
        transactionRepository.delete(txn);
    }

    @Transactional(readOnly = true)
    public TransactionAnalysisResponse analyze(List<Long> transactionIds, Long userId) {
        List<Transaction> txns = transactionRepository.findAllById(transactionIds);
        txns = txns.stream().filter(t -> t.getUser().getId().equals(userId)).toList();
        if (txns.isEmpty()) {
            throw AppException.notFound("No transactions found for analysis");
        }
        User user = userRepository.findById(userId).get();
        String currency = user.getCurrency();

        StringBuilder lines = new StringBuilder();
        for (Transaction t : txns) {
            String catName = t.getCategory() != null ? t.getCategory().getName() : "uncategorized";
            String desc = t.getDescription() != null ? " | " + t.getDescription() : "";
            lines.append(String.format("- %s: %s %s %.2f | %s%s\n",
                    t.getTransactionDate(), t.getType(), currency, t.getAmount(), catName, desc));
        }
        String json = geminiService.analyzeTransactionList(lines.toString(), currency);
        try {
            return objectMapper.readValue(json, TransactionAnalysisResponse.class);
        } catch (Exception e) {
            throw AppException.internal("Failed to parse AI analysis response");
        }
    }

    private TransactionResponse toResponse(Transaction t) {
        TransactionResponse r = new TransactionResponse();
        r.setId(t.getId());
        r.setAmount(t.getAmount());
        r.setType(t.getType());
        r.setDescription(t.getDescription());
        r.setNotes(t.getNotes());
        r.setTransactionDate(t.getTransactionDate());
        r.setCreatedAt(t.getCreatedAt());
        if (t.getCategory() != null) {
            r.setCategoryId(t.getCategory().getId());
            r.setCategoryName(t.getCategory().getName());
            r.setCategoryIcon(t.getCategory().getIcon());
            r.setCategoryColor(t.getCategory().getColor());
        }
        return r;
    }
}
