package dio.budgeting.usecases;

import dio.budgeting.application.input.PersistTransactionInput;
import dio.budgeting.application.usecases.PersistTransactionUseCase;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;



import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PersistTransactionUseCaseTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private PersistTransactionUseCase persistTransactionUseCase;

    @Test
    @DisplayName("Should register a transaction successfully")
    void shouldRegisterTransactionSuccessfully() {
        // Arrange
        var input = new PersistTransactionInput(
                "Salário",
               40000,
                Category.GROCERIES
        );

        var transaction = new Transaction(
                input.description(),
                input.amount(),
                input.category()
        );

        when(transactionRepository.save(any(Transaction.class)))
                .thenReturn(transaction);

        // Act
        var output = persistTransactionUseCase.execute(input);

        // Assert
        assertNotNull(output);
        assertEquals(transaction.getDescription(), output.description());
        assertEquals(transaction.getAmount(), output.value());
        assertEquals(transaction.getCategory().name(), output.category());

        verify(transactionRepository).save(any(Transaction.class));
    }
}