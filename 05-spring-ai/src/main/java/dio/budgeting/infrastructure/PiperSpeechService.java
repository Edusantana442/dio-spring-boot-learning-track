package dio.budgeting.infrastructure.ai;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class PiperSpeechService {

    private static final String PYTHON =
            ".venv-piper/Scripts/python.exe";

    private static final String MODEL =
            "tools/piper/pt_BR-faber-medium.onnx";

    public byte[] synthesize(String text)
            throws IOException, InterruptedException {

        Path audioFile = Files.createTempFile("piper-response-", ".wav");

        try {
            ProcessBuilder builder = new ProcessBuilder(
                    PYTHON,
                    "-m", "piper",
                    "-m", MODEL,
                    "-f", audioFile.toAbsolutePath().toString()
            );

            builder.redirectErrorStream(true);

            Process process = builder.start();

            try (var input = process.getOutputStream()) {
                input.write(text.getBytes(StandardCharsets.UTF_8));
            }

            byte[] output = process.getInputStream().readAllBytes();
            int exitCode = process.waitFor();

            if (exitCode != 0) {
                throw new RuntimeException(
                        "Erro no Piper: " +
                                new String(output, StandardCharsets.UTF_8)
                );
            }

            return Files.readAllBytes(audioFile);

        } finally {
            Files.deleteIfExists(audioFile);
        }
    }
}
