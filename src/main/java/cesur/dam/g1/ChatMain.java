package cesur.dam.g1;

import cesur.dam.g1.ai.ChatModelProvider;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.UserMessage;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ChatMain {

    public static void main(String[] args) {
        ChatModel model = ChatModelProvider.getChatModel();
        List<ChatMessage> historial = new ArrayList<>();
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print("Tú: ");
            String mensaje = scanner.nextLine();

            if (mensaje.equalsIgnoreCase("salir")) {
                break;
            }

            historial.add(UserMessage.from(mensaje));
            AiMessage respuesta = model.chat(historial).aiMessage();
            historial.add(respuesta);
            System.out.println("IA: " + respuesta.text());
        }

        scanner.close();
    }
}
