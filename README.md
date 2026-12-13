# Evaluacion-Gestor-de-eventos

Examen final de la asignatura "Programacion orientada a objetos"

Hecho por: Juan Gonzalez Oñate y Kevin Quezada Moraga



Proyecto orientado a la administración de un Centro de Eventos. Permite registrar, editar, listar, filtrar y eliminar eventos, calcular el cobro estimado de cada uno y ver un resumen con

totales, desgloses y próximos eventos. Guardado con una base de datos MySQL.



Este proyecto esta formulado con JDK 22, JavaFX 21, MySQL y Maven.



Para Iniciarlo:



1. Abra en su dispositivo el archivo que contiene el programa (o clone el repositorio si tiene acceso), a través IntelliJ IDEA.
2. Ejecutar en MySQL el script donde se almacena la base de datos y la tabla: "scripts/centroeventos\_mysql.sql".
3. Revisar en ConexionDB que lo datos coincidan: usuario, contraseña (si existe) y la URL 
4. Ejecutar Launcher.java para iniciar el programa.





Estructura



* model: -interfaz: 

&#x09;	"Cobrable"

&#x09;   -Clases: 

&#x09;	"Espacio" 

&#x09;	"Evento"

&#x09;	"Matrimonio"

&#x09;	"FiestaComercial".

* conexion: 

&#x20;          -Conexión JDBC a MySQL.

* dao: 

&#x09;   -acceso a datos (patrón DAO).

* controller: 

&#x20; 	   -Controladores de las vistas (Registro, Listado, Resumen).

* resources/.../view/: -vistas FXML:

&#x09;			"listado-view.fxml"

&#x09;			"registro-view.fxml"

&#x09;			"resumen-view.fxml"

&#x09;		 -CSS:

&#x09;			"centroeventos.css"

* script: script SQL de la base de datos.



