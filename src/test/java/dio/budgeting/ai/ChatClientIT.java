package dio.budgeting.ai;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@EnabledIfEnvironmentVariable(named = "GEMINI_API_KEY", matches = ".+")
@SpringBootTest
public class ChatClientIT {

    //@Autowired
    //OpenAiChatModel openAiChatModel;

    @Autowired
    private GoogleGenAiChatModel googleGenAiChatModel; // usar o modelo do gemini



    @Test
    void should_executeSum_when_prompted()  {
       var chatClient = ChatClient.builder(googleGenAiChatModel)
                .defaultSystem("voce é um matemático") // system prompt, define uma instrução padrão para as conversas.
                .build();

       var response = chatClient
               // define a mensagem enviada à IA.
               .prompt("soma 10 + 20. Depois subtraia 30 do resultado anterior, e depois exiba somente o resultado sem explicações")
               .call().content(); // executa a chamada ao modelo e pega o conteudo da resposta


        assertThat(response).contains("0");
        System.out.println(response);
    }


}
