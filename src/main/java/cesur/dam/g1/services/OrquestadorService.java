package cesur.dam.g1.services;

import cesur.dam.g1.ai.Solicitud;
import cesur.dam.g1.models.Alumno;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.request.ResponseFormat;
import java.util.List;

public class OrquestadorService {

    private final ChatModel model;
    private final AlumnoService alumnoService;
    private final ObjectMapper mapper = new ObjectMapper();

    public OrquestadorService(ChatModel model, AlumnoService alumnoService) {
        this.model = model;
        this.alumnoService = alumnoService;
    }

    public String procesarMensaje(String mensaje) {
        String instrucciones =
                "Clasifica la consulta del usuario. Devuelve únicamente un objeto JSON, " +
                "sin explicaciones ni bloques de código. " +
                "Si pide los datos de un alumno por su nombre, devuelve " +
                "{\"tool\":\"buscar_alumno\",\"parametros\":{\"nombre\":\"Ana\"}} " +
                "sustituyendo Ana por el nombre solicitado. " +
                "Si pide todos los alumnos (por ejemplo, muéstrame todos), devuelve " +
                "{\"tool\":\"listar_alumnos\",\"parametros\":{}}. " +
                "Para cualquier otra consulta, devuelve " +
                "{\"tool\":\"ninguna\",\"parametros\":{}}.";

        ChatRequest peticion = ChatRequest.builder()
                .messages(SystemMessage.from(instrucciones), UserMessage.from(mensaje))
                .responseFormat(ResponseFormat.JSON)
                .build();

        String json = model.chat(peticion).aiMessage().text();

        if (json == null) {
            return "No se ha podido interpretar la consulta.";
        }

        Solicitud solicitud;
        try {
            solicitud = mapper.readValue(json, Solicitud.class);
        } catch (JsonProcessingException e) {
            return "No se ha podido interpretar la consulta.";
        }

        if (solicitud == null || solicitud.getTool() == null) {
            return "No se ha podido interpretar la consulta.";
        }

        switch (solicitud.getTool()) {
            case "buscar_alumno":
                if (solicitud.getParametros() == null) {
                    return "Indica el nombre del alumno.";
                }
                String nombre = solicitud.getParametros().get("nombre");
                if (nombre == null || nombre.isBlank()) {
                    return "Indica el nombre del alumno.";
                }
                return mostrarAlumnos(alumnoService.buscarPorNombre(nombre.trim()));

            case "listar_alumnos":
                return mostrarAlumnos(alumnoService.listarTodos());

            default:
                return "Solo se atienden consultas sobre alumnos.";
        }
    }

    private String mostrarAlumnos(List<Alumno> alumnos) {
        if (alumnos.isEmpty()) {
            return "No se han encontrado alumnos.";
        }

        String resultado = "";
        for (Alumno alumno : alumnos) {
            resultado += alumno + "\n";
        }
        return resultado.trim();
    }
}
