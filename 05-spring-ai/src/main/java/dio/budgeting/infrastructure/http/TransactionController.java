package dio.budgeting.infrastructure.http;

import dio.budgeting.application.ListTransactionsByCategoryUseCase;
import dio.budgeting.application.PersistTransactionUseCase;
import dio.budgeting.domain.Category;
import dio.budgeting.infrastructure.http.request.TransactionRequest;
import dio.budgeting.infrastructure.http.response.TransactionResponse;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.List;

import dio.budgeting.infrastructure.http.request.AiRequest;
import org.springframework.web.bind.annotation.RequestBody;

import dio.budgeting.infrastructure.ai.WhisperTranscriptionService;
import dio.budgeting.infrastructure.ai.PiperSpeechService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/transactions")
public class TransactionController {
    private final PersistTransactionUseCase persistTransactionUseCase;
    private final ListTransactionsByCategoryUseCase listTransactionsByCategoryUseCase;


    private final ChatClient chatClient;


    private final WhisperTranscriptionService whisperTranscriptionService;
    private final PiperSpeechService piperSpeechService;

    public TransactionController(PersistTransactionUseCase persistTransactionUseCase,
                                 ListTransactionsByCategoryUseCase listTransactionsByCategoryUseCase,
                                 @Value("classpath:prompts/system-message.st") Resource systemPrompt,
                                 ChatClient.Builder chatClientBuilder,
                                 WhisperTranscriptionService whisperTranscriptionService, PiperSpeechService piperSpeechService) throws IOException {
        this.persistTransactionUseCase = persistTransactionUseCase;
        this.listTransactionsByCategoryUseCase = listTransactionsByCategoryUseCase;
        this.chatClient = chatClientBuilder
                .defaultSystem(systemPrompt.getContentAsString(Charset.defaultCharset()))
                .defaultTools(persistTransactionUseCase, listTransactionsByCategoryUseCase)
                .build();

        this.whisperTranscriptionService = whisperTranscriptionService;
        this.piperSpeechService = piperSpeechService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse createTransaction(@RequestBody TransactionRequest request) {
        var transaction = persistTransactionUseCase.execute(request.toInput());
        return TransactionResponse.from(transaction);
    }

    @GetMapping("/{category}")
    public List<TransactionResponse> readTransactions(@PathVariable Category category) {
        return listTransactionsByCategoryUseCase.execute(category).stream().map(TransactionResponse::from).toList();
    }

    @PostMapping("/ai/test")
    public String testAi() {
        return chatClient.prompt()
                .user("Consulte as transações da categoria GROCERIES e apresente os valores em reais. Lembre-se: os valores estão armazenados em centavos, então divida cada valor por 100 antes de apresentá-los.")
                .call()
                .content();
    }

    @PostMapping("/ai/chat")
    public String chat(@RequestBody AiRequest request) {
        return chatClient.prompt()
                .user(request.message())
                .call()
                .content();
    }

    @PostMapping(value = "/ai/transcribe", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String transcribe(@RequestParam("file") MultipartFile file)
            throws IOException, InterruptedException {

        return whisperTranscriptionService.transcribe(file);
    }

    @PostMapping(value = "/ai/voice", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String voice(@RequestParam("file") MultipartFile file)
            throws IOException, InterruptedException {

        String transcription = whisperTranscriptionService.transcribe(file);

        return chatClient.prompt()
                .user(transcription)
                .call()
                .content();
    }

    @PostMapping(
            value = "/ai/voice/audio",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = "audio/wav"
    )
    public ResponseEntity<byte[]> voiceAudio(
            @RequestParam("file") MultipartFile file)
            throws IOException, InterruptedException {

        String transcription = whisperTranscriptionService.transcribe(file);

        String responseText = chatClient.prompt()
                .user(transcription)
                .call()
                .content();

        byte[] audio = piperSpeechService.synthesize(responseText);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("audio/wav"))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"resposta.wav\"")
                .body(audio);
    }

}
