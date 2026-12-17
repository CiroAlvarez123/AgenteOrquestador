package cesur.dam.g1.models;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "alumno")
public class Alumno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @OneToMany(mappedBy = "alumno", cascade = CascadeType.PERSIST,
            fetch = FetchType.EAGER)
    private List<Nota> notas = new ArrayList<>();

    public Alumno() {}

    public Alumno(String nombre) {
        this.nombre = nombre;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public List<Nota> getNotas() {
        return notas;
    }

    public void addNota(Nota nota) {
        notas.add(nota);
        nota.setAlumno(this);
    }

    @Override
    public String toString() {
        return nombre + ": " + notas;
    }
}
