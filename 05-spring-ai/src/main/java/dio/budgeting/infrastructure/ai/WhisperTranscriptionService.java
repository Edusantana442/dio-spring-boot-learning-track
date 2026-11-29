package dio.budgeting.infrastructure.ai;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class WhisperTranscriptionService {

    private static final String WHISPER_EXECUTABLE =
            "tools/whisper/whisper-cli.exe";

    private static final String WHISPER_MODEL =
            "tools/whisper/ggml-base.bin";

    public String transcribe(MultipartFile file) throws IOException, InterruptedException {
        try {
            Path audioFile = Files.createTempFile("audio-", ".wav");
            file.transferTo(audioFile);

            Path outputPrefix = Files.createTempFile("transcription-", "");
            Files.deleteIfExists(outputPrefix);

            ProcessBuilder builder = new ProcessBuilder(
                    WHISPER_EXECUTABLE,
                    "-m", WHISPER_MODEL,
                    "-f", audioFile.toString(),
                    "-l", "pt",
                    "-nt",
                    "-np",
                    "-otxt",
                    "-of", outputPrefix.toString()
            );

            Process process = builder.start();
            String errorOutput = new String(process.getErrorStream().readAllBytes());
            int exitCode = process.waitFor();

            if (exitCode != 0) {
                throw new RuntimeException("O Whisper não conseguiu transcrever o áudio.");
            }

            Path transcriptionFile = Path.of(outputPrefix + ".txt");
            String transcription = Files.readString(transcriptionFile);

            Files.deleteIfExists(audioFile);
            Files.deleteIfExists(transcriptionFile);

            return transcription;

        } catch (IOException e) {
            throw new RuntimeException("Erro ao processar o áudio", e);
        }
    }
}
