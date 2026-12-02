package springia.budgeting;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.ai.openai.OpenAiAudioSpeechModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.nio.file.Files;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "OPENAI_API_KEY", matches = ".+")
public class OpenAiSpeechModelIT {

    @Autowired
    OpenAiAudioSpeechModel openAiAudioSpeechModel;

    @Test
    public void should_produceAudio_when_textIsProvided() throws IOException {
        var response = openAiAudioSpeechModel.call("O valor total do serviço ficou em 80 reais. Posso confirmar o pagamento ?");

        assertThat(response).hasSizeGreaterThan(1024);
        var tempFile = Files.createTempFile("AUDIO", ".wav");
        Files.write(tempFile, response);

        System.out.println(tempFile.toAbsolutePath());
    }
}
