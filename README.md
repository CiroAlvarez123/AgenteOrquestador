# Agente orquestador en Java con LangChain4j

Proyecto Maven de consola. Tres ejercicios acumulativos, con un commit y una etiqueta Git para cada uno.

## 1. Capa de datos

Equivale a la etiqueta `ejercicio-1`.

1. Abrir la carpeta como proyecto Maven en IntelliJ IDEA y seleccionar JDK 27 (igual que HelloHibernateG1).
2. Iniciar el MySQL utilizado en clase. La configuración de ejemplo es `jdbc:mysql://localhost:3307/ad`, usuario `user`, contraseña de ejemplo `pwd`. Si tu instalación es distinta, adaptar `src/main/resources/hibernate.cfg.xml` localmente. No publicar contraseñas reales.
3. Abrir la Query Console de IntelliJ desde la conexión de esa base de datos y ejecutar `schema.sql`. No elimina datos existentes. Se supone que la base de datos `ad` ya existe. Si la BD está vacía de alumnos y notas, las pruebas deben dejar 4 alumnos y 8 notas.
4. Recargar Maven y ejecutar `Main.java`.
5. Ejecutar otra vez: no se vuelven a introducir los alumnos de prueba.

Salida de ejemplo (el orden puede variar):

```
Todos los alumnos:
Ana: [Acceso a Datos: 9.0, Interfaces: 8.0]
Pablo: [Acceso a Datos: 7.0, Interfaces: 6.0]
Lucía: [Acceso a Datos: 8.0, Interfaces: 9.0]
Mario: [Acceso a Datos: 5.0, Interfaces: 7.0]

Búsqueda de Ana:
Ana: [Acceso a Datos: 9.0, Interfaces: 8.0]
```

Para comprobar si hay duplicados:

```sql
SELECT COUNT(*) FROM alumno;
SELECT COUNT(*) FROM nota;
```

### Clases

- `Alumno`: entidad contenedora. `@OneToMany(mappedBy="alumno")` indica el atributo que mantiene la relación. `addNota` actualiza los dos lados.
- `Nota`: entidad contenida. `@ManyToOne` apunta al alumno y `@JoinColumn` corresponde a su clave foránea.
- `CascadeType.PERSIST`: al insertar un alumno, sus notas también se insertan.
- `FetchType.EAGER`: las notas están cargadas al terminar las consultas, por lo que podemos mostrarlas fuera de la transacción. Es razonable para cuatro alumnos.
- `AlumnoRepository`: exactamente tres métodos: `save` (alta), `findAll`, `findByNombre`. No implementa un CRUD genérico porque no hace falta buscar por id, borrar o actualizar.
- `AlumnoService`: gestiona las transacciones, llama al repositorio y prepara datos de prueba. Comprueba el nombre antes de insertar, tal como EquipoService comprueba duplicados en HelloHibernateG1. El nombre identifica a cada alumno ficticio a efectos de la carga; no sería suficiente en una aplicación escolar real.
- `SessionFactoryProvider`: una sola fábrica de sesiones, siguiendo HelloHibernateG1.
- `Main`: prueba los tres métodos de la capa de datos, sin IA.

## 2. Chat sin base de datos

Equivale a la etiqueta `ejercicio-2`.

1. Instalar Ollama si no lo tienes.
2. En la terminal ejecutar `ollama pull llama3.1:8b`. Comprueba con `ollama list` que aparece el modelo. Si no está activo el servidor local de Ollama, ejecutar `ollama serve`.
3. Recargar Maven para descargar las dos dependencias LangChain4j.
4. Ejecutar **ChatMain.java**. No utiliza Hibernate (ni necesita que MySQL esté iniciado).
5. Escribe una pregunta y después otra. El historial de tipo List<ChatMessage> conserva el contexto durante esa ejecución. Escribe `salir` para terminar.

Para Groq: crear una API key desde https://console.groq.com/keys, abrir Run > Edit Configurations en IntelliJ y añadir una variable de entorno llamada `GROQ_API_KEY` con su valor. En `ChatModelProvider.getChatModel()` cambiar exclusivamente:

```java
return ollama();
```

por

```java
return groq();
```

El proveedor de Groq usa la API compatible con OpenAI y el modelo `openai/gpt-oss-20b`. No poner la clave en el código ni subirla al repositorio.

## 3. Orquestador

Equivale a la etiqueta `ejercicio-3`.

1. Iniciar MySQL y el modelo (Ollama o Groq).
2. Recargar Maven para incorporar Jackson.
3. Ejecutar `OrquestadorMain.java`.
4. Probar los casos de la siguiente tabla.

| Usuario | JSON que debe producir el LLM | Resultado esperado |
| --- | --- | --- |
| dame los datos de Ana | {"tool":"buscar_alumno","parametros":{"nombre":"Ana"}} | Ana y sus notas |
| muéstrame todos | {"tool":"listar_alumnos","parametros":{}} | Los cuatro alumnos y sus notas |
| ¿Qué tiempo hace? | {"tool":"ninguna","parametros":{}} | Solo se atienden consultas sobre alumnos. |
| dame los datos de Marta | {"tool":"buscar_alumno","parametros":{"nombre":"Marta"}} | No se han encontrado alumnos (si Marta no existe) |
| salir | No se llama al LLM | Termina el programa |

### Flujo del orquestador

- Se envían al LLM las instrucciones y el mensaje del usuario. La petición exige salida JSON.
- El LLM clasifica la intención, pero no puede acceder a la BD directamente.
- Jackson convierte el JSON en un objeto Solicitud mediante `readValue`.
- El switch de Java permite solo las dos herramientas enunciadas; "ninguna" es una señal de fuera de ámbito, no una tercera herramienta ejecutable.
- AlumnoService accede al repositorio y devuelve las entidades a Java.
- El orquestador devuelve en formato de texto las notas reales de los alumnos, sin pedirle al LLM que invente datos.
- Un JSON inválido o sin los campos esperados recibe un aviso. El modo JSON no garantiza que el modelo elija siempre la intención correcta; la lista de herramientas permitidas sigue en Java.

## Git

El ZIP contiene un repositorio **local** nuevo, sin remoto, con las etiquetas ya creadas:

```bash
git log --oneline --decorate
git tag
```

Para ver los archivos de una fase sin modificar nada:

```bash
git show ejercicio-1
git diff ejercicio-1 ejercicio-2
git diff ejercicio-2 ejercicio-3
```

Para trabajar tú en un repositorio propio, tras terminar y probar cada ejercicio utiliza respectivamente:

```bash
git add .
git commit -m "Ejercicio 1: capa de datos con Hibernate"
git tag ejercicio-1
```

```bash
git add .
git commit -m "Ejercicio 2: chat por consola con LangChain4j"
git tag ejercicio-2
```

```bash
git add .
git commit -m "Ejercicio 3: servicio orquestador de consultas de alumnos"
git tag ejercicio-3
```

Si tu repositorio tiene un remoto configurado y la rama se llama main:

```bash
git push -u origin main
git push origin --tags
```

## Material de clase utilizado

- T5 ORM Hibernate: configuración, SessionFactory, entidades, relaciones bidireccionales, FetchType, CascadeType, HQL y transacciones.
- HelloHibernateG1: estructura de paquetes, SessionFactoryProvider, EquipoRepository y EquipoService como referencia.
- T3 Persistencia en archivos: Jackson y ObjectMapper.readValue.
- T3 Interfaces Naturales e IA: Ollama local, function calling, decisiones del agente orquestador.
- T2 Java moderno: colecciones y programación Java.
- La API concreta de LangChain4j no está desarrollada en el temario (se usa Ollama4j como ejemplo). Se utiliza únicamente para satisfacer el enunciado, siguiendo la documentación: https://docs.langchain4j.dev/integrations/language-models/ollama/ y https://docs.langchain4j.dev/integrations/language-models/openai-compatible/.

## Estado de comprobación

Se ha comprobado el contenido de los archivos y el historial de Git. No se ha podido ejecutar Maven, MySQL ni Ollama en el entorno de creación: las salidas anteriores son ejemplos esperados, no resultados de una ejecución real. Debes probar las tres clases en IntelliJ y verificar las etiquetas antes de la entrega.
