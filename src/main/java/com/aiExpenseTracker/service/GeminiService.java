package com.aiExpenseTracker.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class GeminiService {

    private final ChatModel chatModel;
    private final ObjectMapper objectMapper;

    public String generateMonthlyInsight(double totalIncome, double totalExpenses,
                                         double savingsRate, String expenseBreakdownText,
                                         String trendText, String currency) {
        String prompt = String.format(
                "Analyze this user's monthly financial data and generate actionable insights.\n\n" +
                "Currency: %s\n" +
                "Total Income: %s %.2f\n" +
                "Total Expenses: %s %.2f\n" +
                "Savings Rate: %.1f%%\n\n" +
                "Breakdown:\n%s\n\n" +
                "Trend:\n%s\n\n" +
                "Return ONLY a JSON object (no markdown) with these keys: summary, highlights[], concerns[], recommendations[{title, detail}], topSpendingCategory, estimatedMonthlySavings, healthScore.",
                currency, currency, totalIncome, currency, totalExpenses, savingsRate,
                expenseBreakdownText, trendText
        );
        return callAi(prompt);
    }

    public String generateBudgetAlert(String categoryName, double budgetAmount,
                                      double spentAmount, int daysIntoPeriod,
                                      int totalPeriodDays, String currency) {
        String prompt = String.format(
                "Generate a budget alert JSON for category %s. Spent %.2f of %.2f. Return keys: severity (info, warning, critical), title, message, suggestions[].",
                categoryName, spentAmount, budgetAmount
        );
        return callAi(prompt);
    }

    public String generateSavingsTips(String categoryText, double monthlyIncome, String currency) {
        String prompt = "Generate exactly 4 personalized savings tips as JSON for these categories:\n" + categoryText + "\nReturn keys: overallTip, tips[{category, title, detail, estimatedSavings}]";
        return callAi(prompt);
    }

    public String analyzeTransactionList(String transactionLines, String currency) {
        String prompt = "Analyze these transactions and provide spending insights as JSON. Return keys: insight (2-3 sentences), highlight (short phrase).\n" + transactionLines;
        return callAi(prompt);
    }

    public String analyzeBudgetList(String budgetLines, String currentDate) {
        String prompt = "Analyze these budgets as JSON. Return an object with a key 'analyses' containing items with keys: budgetId, status (good, caution, concerning), message (1 sentence).\n" + budgetLines;
        return callAi(prompt);
    }

    private String callAi(String prompt) {
        try {
            String response = chatModel.call(prompt);
            return cleanJson(response);
        } catch (Exception e) {
            log.error("Gemini API call failed: {}", e.getMessage());
            // Throwing a custom message that the frontend can display via the toast
            throw new RuntimeException("AI Service is temporarily unavailable (Google Quota/Demand). Please try again in a few minutes.");
        }
    }

    private String cleanJson(String raw) {
        if (raw == null) return "";
        String cleaned = raw.trim();
        
        // 1. Try to find JSON inside markdown code blocks
        Pattern pattern = Pattern.compile("(?s)```(?:json)?\\s*(.*?)\\s*```");
        Matcher matcher = pattern.matcher(cleaned);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        
        // 2. Fallback: extract from first { or [ to last } or ]
        int start = -1;
        int firstBrace = cleaned.indexOf('{');
        int firstBracket = cleaned.indexOf('[');
        if (firstBrace != -1 && firstBracket != -1) start = Math.min(firstBrace, firstBracket);
        else if (firstBrace != -1) start = firstBrace;
        else if (firstBracket != -1) start = firstBracket;

        int end = -1;
        int lastBrace = cleaned.lastIndexOf('}');
        int lastBracket = cleaned.lastIndexOf(']');
        end = Math.max(lastBrace, lastBracket);

        if (start != -1 && end != -1 && end > start) {
            return cleaned.substring(start, end + 1).trim();
        }

        return cleaned;
    }
}
