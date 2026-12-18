package dio.budgeting.ai;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import org.springframework.ai.google.genai.tts.GoogleGenAiTextToSpeechModel;

import java.io.IOException;
import java.nio.file.Files;


@EnabledIfEnvironmentVariable(named = "GEMINI_API_KEY", matches = ".+")
@SpringBootTest
public class SpeechModelIT {

    @Autowired
    GoogleGenAiTextToSpeechModel textToSpeechModel;


    @Test
    public void should_produceAudio_when_TextIsProvided() throws IOException {
       var response = textToSpeechModel.call("o valor total dos serviços ficou 80 reais. Posso confirmar o pagamento?");

       assertThat(response).hasSizeGreaterThan(1024);

       var tempFile = Files.createTempFile("AUDIO_", ".mp3");

       Files.write(tempFile, response);

        System.out.println(tempFile.toAbsolutePath());
    }


}
