package dio.budgeting.usecases;

import dio.budgeting.application.output.TransactionOutput;
import dio.budgeting.application.usecases.ListTransactionsByCategoryUseCase;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;


@ExtendWith(MockitoExtension.class)
class ListTransactionsByCategoryUseCaseTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private ListTransactionsByCategoryUseCase listTransactionsByCategoryUseCase;

    @Test
    @DisplayName("Should list transactions by category successfully")
    void shouldListTransactionsByCategorySuccessfully() {
        // Arrange
        var category = Category.GROCERIES;

        var transactions = List.of(
                new Transaction("Mercado", 40000, category),
                new Transaction("Academia", 70000, category)
        );

        var pageable = PageRequest.of(0, 10);
        var page = new PageImpl<>(transactions, pageable, transactions.size());

        when(transactionRepository.findAllByCategory(category, pageable))
                .thenReturn(page);

        // Act
        Page<TransactionOutput> output =
                listTransactionsByCategoryUseCase.execute(category, pageable);

        // Assert
        assertEquals(2, output.getTotalElements());
        assertEquals(2, output.getContent().size());

        assertEquals("Mercado", output.getContent().get(0).description());
        assertEquals(40000, output.getContent().get(0).value());

        assertEquals("Academia", output.getContent().get(1).description());
        assertEquals(70000, output.getContent().get(1).value());

        verify(transactionRepository).findAllByCategory(category, pageable);
    }

    @Test
    @DisplayName("Should return empty page when no transactions are found")
    void shouldReturnEmptyPageWhenNoTransactionsAreFound() {
        // Arrange
        var category = Category.GROCERIES;
        var pageable = PageRequest.of(0, 10);

        when(transactionRepository.findAllByCategory(category, pageable))
                .thenReturn(Page.empty(pageable));

        // Act
        var output = listTransactionsByCategoryUseCase.execute(category, pageable);

        // Assert
        assertNotNull(output);
        assertTrue(output.isEmpty());
        assertEquals(0, output.getTotalElements());

        verify(transactionRepository).findAllByCategory(category, pageable);
    }
}