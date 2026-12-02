package springia.budgeting;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.ai.openai.OpenAiAudioTranscriptionModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "OPENAI_API_KEY", matches = ".+")
public class OpenAiTranscriptionModelIT {

    @Autowired
    OpenAiAudioTranscriptionModel openAiAudioTranscriptionModel;

    @ParameterizedTest
    @CsvSource({
            "01.ogg, 25,00",
            "02.ogg, 3 reais",
            "03.ogg, 50 reais",
            "04.ogg, 70 reais"
    })
    public void should_containsExpectedKeywords_when_audioFilesAreProcessed(String fileName, String expectedKeywords ){
        var recording = new ClassPathResource("audio/" + fileName);
        var response = openAiAudioTranscriptionModel.call(recording);

        assertThat(response).contains(expectedKeywords);

        System.out.println(response);
    }
}
