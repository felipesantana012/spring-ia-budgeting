package springia.budgeting.infrastructure.http.response;

import springia.budgeting.application.output.TransactionOutput;

import java.math.BigDecimal;

public record TransactionResponse(String id, String description, double amount, String category) {

    public static TransactionResponse from (TransactionOutput output) {
        return new TransactionResponse(output.id(), output.description(), output.amount(), output.category());
    }
}
