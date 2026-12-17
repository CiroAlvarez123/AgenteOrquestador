package cesur.dam.g1;

import cesur.dam.g1.models.Alumno;
import cesur.dam.g1.repositories.AlumnoRepository;
import cesur.dam.g1.services.AlumnoService;
import org.hibernate.SessionFactory;

public class Main {

    public static void main(String[] args) {
        SessionFactory sf = SessionFactoryProvider.getSessionFactory();
        try {
            AlumnoRepository repo = new AlumnoRepository(sf);
            AlumnoService service = new AlumnoService(sf, repo);
            service.insertarDatosPrueba();

            System.out.println("Todos los alumnos:");
            for (Alumno alumno : service.listarTodos()) {
                System.out.println(alumno);
            }

            System.out.println("\nBúsqueda de Ana:");
            for (Alumno alumno : service.buscarPorNombre("Ana")) {
                System.out.println(alumno);
            }
        } finally {
            sf.close();
        }
    }
}
