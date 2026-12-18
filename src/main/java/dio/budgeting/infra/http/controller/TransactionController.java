package dio.budgeting.infra.http.controller;

import dio.budgeting.application.usecases.ListTransactionsByCategoryUseCase;
import dio.budgeting.application.usecases.PersistTransactionUseCase;
import dio.budgeting.domain.Category;
import dio.budgeting.infra.http.request.TransactionRequest;
import dio.budgeting.infra.http.response.TransactionResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.audio.transcription.TranscriptionModel;
import org.springframework.ai.audio.tts.TextToSpeechModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/transactions")
public class TransactionController {
    private final PersistTransactionUseCase persistTransactionUseCase;
    private final ListTransactionsByCategoryUseCase listTransactionsByCategoryUseCase;
    private final TranscriptionModel transcriptionModel;
    private final ChatClient chatClient;
    private final TextToSpeechModel textToSpeechModel;


    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse createTransaction(
           @Valid @RequestBody TransactionRequest request
    ){
        var transaction = persistTransactionUseCase.execute(request.toInput());

        return TransactionResponse.from(transaction);
    }

    @GetMapping
    public Page<TransactionResponse> getTransactionsByCategory(
            @RequestParam Category category,
            @PageableDefault(size = 12) Pageable pageable
    ) {
        return listTransactionsByCategoryUseCase.execute(category, pageable)
                .map(TransactionResponse::from);

    }

    @PostMapping(value = "/ai", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public  ResponseEntity<Resource> transcribe(@RequestParam("file") MultipartFile file){
        // audio transcrito
        var userMessage = transcriptionModel.transcribe(file.getResource());

        // passar pro modelo realizar tarefas
        var result = chatClient.prompt().user(userMessage).call().content();

        // transformar a resposta em audio
        byte[] audio = textToSpeechModel.call(result);
        var resource = new ByteArrayResource(audio);

        // retornar na resposta da requisição
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename("audio.mp3")
                                .build()
                                .toString())
                .body(resource);

    }
}
