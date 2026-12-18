package dio.budgeting.application.usecases;

import dio.budgeting.application.output.TransactionOutput;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListTransactionsByCategoryUseCase {

    private final TransactionRepository transactionRepository;

    // Uso HTTP
    public Page<TransactionOutput> execute(
            Category category,
            Pageable pageable
    ) {
        return transactionRepository.findAllByCategory(category, pageable)
                .map(TransactionOutput::from);
    }

    // Uso pelo Spring AI
    @Tool(
            name = "listTransactionsByCategory",
            description = "Lista transações financeiras por categoria"
    )
    public List<TransactionOutput> executeForAI(
            @ToolParam(description = "Categoria da transação")
            Category category
    ) {
        return transactionRepository.findAllByCategory(category)
                .stream()
                .map(TransactionOutput::from)
                .toList();
    }
}