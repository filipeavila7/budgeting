package dio.budgeting;

import dio.budgeting.application.usecases.ListTransactionsByCategoryUseCase;
import dio.budgeting.application.usecases.PersistTransactionUseCase;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.nio.charset.Charset;

@SpringBootApplication
public class BudgetingApplication {
	public static void main(String[] args) {
		SpringApplication.run(BudgetingApplication.class, args);
	}

	@Value("classpath:/prompts/system-message.st")
	private Resource systemPrompt;

	@Bean
	ChatClient chatClient(
			ChatClient.Builder builder,
			PersistTransactionUseCase persistTransactionUseCase,
			ListTransactionsByCategoryUseCase listTransactionsByCategoryUseCase
	) throws IOException {
		return builder
				.defaultSystem(systemPrompt.getContentAsString(Charset.defaultCharset()))
				.defaultTools(
						persistTransactionUseCase,
						listTransactionsByCategoryUseCase
				)
				.build();
	}
}
