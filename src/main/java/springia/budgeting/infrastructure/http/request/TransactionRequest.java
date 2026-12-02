package springia.budgeting.infrastructure.http.request;

import springia.budgeting.application.input.PersistTransactionInput;
import springia.budgeting.domain.Category;

public record TransactionRequest(String description, Category category, long amount) {

    public PersistTransactionInput toInput() {
        return new PersistTransactionInput(description, amount, category);
    }
}
