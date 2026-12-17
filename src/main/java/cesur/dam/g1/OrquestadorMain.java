package cesur.dam.g1;

import cesur.dam.g1.ai.ChatModelProvider;
import cesur.dam.g1.repositories.AlumnoRepository;
import cesur.dam.g1.services.AlumnoService;
import cesur.dam.g1.services.OrquestadorService;
import org.hibernate.SessionFactory;
import java.util.Scanner;

public class OrquestadorMain {

    public static void main(String[] args) {
        SessionFactory sf = SessionFactoryProvider.getSessionFactory();
        try (Scanner scanner = new Scanner(System.in)) {
            AlumnoRepository repo = new AlumnoRepository(sf);
            AlumnoService service = new AlumnoService(sf, repo);
            service.insertarDatosPrueba();

            OrquestadorService orquestador =
                    new OrquestadorService(ChatModelProvider.getChatModel(), service);

            while (true) {
                System.out.print("Tú: ");
                String mensaje = scanner.nextLine();

                if (mensaje.equalsIgnoreCase("salir")) {
                    break;
                }

                System.out.println("Asistente: " + orquestador.procesarMensaje(mensaje));
            }
        } finally {
            sf.close();
        }
    }
}
