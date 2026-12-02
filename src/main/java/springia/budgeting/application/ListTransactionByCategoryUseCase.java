package springia.budgeting.application;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;
import springia.budgeting.application.output.TransactionOutput;
import springia.budgeting.domain.Category;
import springia.budgeting.domain.TransactionRepository;

import java.util.List;

@Service
public class ListTransactionByCategoryUseCase {

    private final TransactionRepository transactionRepository;

    public ListTransactionByCategoryUseCase(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Tool(name = "list_transactions_by_category", description = "Lista transações financeiras por categoria")
    public List<TransactionOutput> execute(@ToolParam(description = "Categoria de uma transação") Category category) {
        var transactions = transactionRepository.findAllByCategory(category);
        return transactions.stream()
                .map(TransactionOutput::from)
                .toList();
    }
}
