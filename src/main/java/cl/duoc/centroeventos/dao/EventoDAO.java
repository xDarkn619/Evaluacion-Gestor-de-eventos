package cl.duoc.centroeventos.dao;

import cl.duoc.centroeventos.model.Evento;

import java.util.List;


public interface EventoDAO {

    List<Evento> obtenerTodos() throws PersistenciaException;

    void insertar(Evento evento) throws PersistenciaException;

    void actualizar(Evento evento) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}
