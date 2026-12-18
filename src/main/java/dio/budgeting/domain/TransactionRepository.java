package dio.budgeting.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface TransactionRepository {
    Transaction save(Transaction transaction);

    Page<Transaction> findAllByCategory(Category category, Pageable pageable);

    List<Transaction> findAllByCategory(Category category);
}
