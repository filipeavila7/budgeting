package dio.budgeting.application.input;

import dio.budgeting.domain.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.ai.tool.annotation.ToolParam;


public record PersistTransactionInput(

        @ToolParam(description = "Descrição da transação, obrigatória e com no máximo 100 caracteres.")
        @NotBlank
        @Size(max = 100)
        String description,

        @ToolParam(description = "Valor da transação em centavos. Deve ser um número inteiro maior que zero. Exemplo: R$ 50,00 = 5000.")
        @Positive
        long amount,

        @ToolParam(description = "Categoria da transação. Deve corresponder a uma das categorias disponíveis.")
        @NotNull
        Category category
) {
}