package springia.budgeting.application;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;
import springia.budgeting.application.input.PersistTransactionInput;
import springia.budgeting.application.output.TransactionOutput;
import springia.budgeting.domain.Transaction;
import springia.budgeting.domain.TransactionRepository;

@Service
public class PersistTransactionUseCase {

    private final TransactionRepository transactionRepository;

    public PersistTransactionUseCase(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Tool(name = "persist_transaction", description = "Persiste uma nova transação financeira")
    public TransactionOutput execute(PersistTransactionInput input) {
        var transaction = new Transaction(input.description(), input.amount(), input.category());
        transactionRepository.save(transaction);
        return TransactionOutput.from(transaction);
    }
}
