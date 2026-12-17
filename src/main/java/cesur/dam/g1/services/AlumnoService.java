package cesur.dam.g1.services;

import cesur.dam.g1.models.Alumno;
import cesur.dam.g1.models.Nota;
import cesur.dam.g1.repositories.AlumnoRepository;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import java.util.List;

public class AlumnoService {

    private final SessionFactory sf;
    private final AlumnoRepository repo;

    public AlumnoService(SessionFactory sf, AlumnoRepository repo) {
        this.sf = sf;
        this.repo = repo;
    }

    public void guardar(Alumno alumno) {
        Transaction tx = sf.getCurrentSession().beginTransaction();
        try {
            if (repo.findByNombre(alumno.getNombre()).isEmpty()) {
                repo.save(alumno);
            }
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        }
    }

    public List<Alumno> listarTodos() {
        Transaction tx = sf.getCurrentSession().beginTransaction();
        try {
            List<Alumno> alumnos = repo.findAll();
            tx.commit();
            return alumnos;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        }
    }

    public List<Alumno> buscarPorNombre(String nombre) {
        Transaction tx = sf.getCurrentSession().beginTransaction();
        try {
            List<Alumno> alumnos = repo.findByNombre(nombre);
            tx.commit();
            return alumnos;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        }
    }

    public void insertarDatosPrueba() {
        Alumno ana = new Alumno("Ana");
        ana.addNota(new Nota("Acceso a Datos", 9));
        ana.addNota(new Nota("Interfaces", 8));
        guardar(ana);

        Alumno pablo = new Alumno("Pablo");
        pablo.addNota(new Nota("Acceso a Datos", 7));
        pablo.addNota(new Nota("Interfaces", 6));
        guardar(pablo);

        Alumno lucia = new Alumno("Lucía");
        lucia.addNota(new Nota("Acceso a Datos", 8));
        lucia.addNota(new Nota("Interfaces", 9));
        guardar(lucia);

        Alumno mario = new Alumno("Mario");
        mario.addNota(new Nota("Acceso a Datos", 5));
        mario.addNota(new Nota("Interfaces", 7));
        guardar(mario);
    }
}
