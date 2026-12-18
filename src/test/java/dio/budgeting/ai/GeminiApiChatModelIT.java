package dio.budgeting.ai;

import com.google.genai.Client;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.ai.google.genai.GoogleGenAiChatOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@EnabledIfEnvironmentVariable(named = "GEMINI_API_KEY", matches = ".+")
@SpringBootTest
public class GeminiApiChatModelIT {

    @Autowired
    Client genAiClient; // auto configuração

    @Test
    void should_receiveResponse_when_chatModelIsCalled() {

        var options = GoogleGenAiChatOptions.builder()
                .model("gemini-2.5-flash")
                .temperature(0.8)
                .build();

        var chatModel = GoogleGenAiChatModel.builder()
                .genAiClient(genAiClient)
                .options(options)
                .build();

        var response = chatModel.call(
                "Gere um registro de budgeting, com descrição de gasto, valor em reais e local"
        );

        assertThat(response).isNotEmpty();

        System.out.println(response);
    }
}
