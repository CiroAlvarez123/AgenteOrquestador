package cesur.dam.g1.ai;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;

public class ChatModelProvider {

    public static ChatModel getChatModel() {
        return ollama(); // Cambiar por groq() para utilizar Groq.
    }

    private static ChatModel ollama() {
        return OllamaChatModel.builder()
                .baseUrl("http://localhost:11434")
                .modelName("llama3.1:8b")
                .temperature(0.0)
                .build();
    }

    private static ChatModel groq() {
        return OpenAiChatModel.builder()
                .baseUrl("https://api.groq.com/openai/v1")
                .apiKey(System.getenv("GROQ_API_KEY"))
                .modelName("openai/gpt-oss-20b")
                .temperature(0.0)
                .build();
    }
}
