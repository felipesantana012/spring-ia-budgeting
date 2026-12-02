package springia.budgeting.infrastructure.persistence.repository;

import org.springframework.stereotype.Repository;
import springia.budgeting.domain.Category;
import springia.budgeting.domain.Transaction;
import springia.budgeting.domain.TransactionRepository;
import springia.budgeting.infrastructure.persistence.entity.TransactionEntity;

import java.util.List;

@Repository
public class JpaTransactionRepository implements TransactionRepository {

    private final TransactionEntityRepository transactionEntityRepository;

    public JpaTransactionRepository(TransactionEntityRepository transactionEntityRepository) {
        this.transactionEntityRepository = transactionEntityRepository;
    }

    @Override
    public Transaction save(Transaction transaction) {
       var entity = TransactionEntity.fromDomain(transaction);
       return transactionEntityRepository.save(entity).toDomain();
    }

    @Override
    public List<Transaction> findAllByCategory(Category category) {
        return transactionEntityRepository.findAllByCategory(category)
                .stream()
                .map(TransactionEntity::toDomain)
                .toList();
    }
}
