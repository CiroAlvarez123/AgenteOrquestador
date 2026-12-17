package cesur.dam.g1.repositories;

import cesur.dam.g1.models.Alumno;
import org.hibernate.SessionFactory;
import java.util.List;

public class AlumnoRepository {

    private final SessionFactory sf;

    public AlumnoRepository(SessionFactory sf) {
        this.sf = sf;
    }

    public void save(Alumno alumno) {
        sf.getCurrentSession().persist(alumno);
    }

    public List<Alumno> findAll() {
        return sf.getCurrentSession()
                .createQuery("FROM Alumno", Alumno.class)
                .getResultList();
    }

    public List<Alumno> findByNombre(String nombre) {
        return sf.getCurrentSession()
                .createQuery("FROM Alumno a WHERE lower(a.nombre) = lower(:nombre)",
                        Alumno.class)
                .setParameter("nombre", nombre)
                .getResultList();
    }
}
