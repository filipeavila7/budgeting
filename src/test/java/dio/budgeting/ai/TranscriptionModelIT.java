package dio.budgeting.ai;

import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.ai.google.genai.transcription.GoogleGenAiTranscriptionModel;
import org.springframework.core.io.ClassPathResource;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;


@EnabledIfEnvironmentVariable(named = "GEMINI_API_KEY", matches = ".+")
@SpringBootTest
public class TranscriptionModelIT {

    @Autowired
    GoogleGenAiTranscriptionModel transcriptionModel;


    @ParameterizedTest
    @CsvSource({
            "audio.mp3, R$ 50"
    })
    public void should_containsExpectedKeywords_when_audioFilesAreProcessed(String fileName, String expectedKeyword){
        var recording = new ClassPathResource("audio/" + fileName);

        var prompt = new AudioTranscriptionPrompt(recording);

        var response = transcriptionModel.call(prompt);

        var transcription = response.getResult().getOutput();

        assertThat(transcription)
                .containsIgnoringCase(expectedKeyword);

        System.out.println(transcription);
    }


}
