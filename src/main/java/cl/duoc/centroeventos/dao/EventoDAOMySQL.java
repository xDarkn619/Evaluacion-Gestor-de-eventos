package cl.duoc.centroeventos.dao;

import cl.duoc.centroeventos.conexion.ConexionBD;
import cl.duoc.centroeventos.model.Espacio;
import cl.duoc.centroeventos.model.Evento;
import cl.duoc.centroeventos.model.FiestaComercial;
import cl.duoc.centroeventos.model.Matrimonio;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class EventoDAOMySQL implements EventoDAO {

    private static final int TIPO_MATRIMONIO = 1;
    private static final int TIPO_FIESTA_COMERCIAL = 2;

    @Override
    public List<Evento> obtenerTodos() throws PersistenciaException {
        String sqlEventos = "SELECT id, id_tipo, cliente, fecha, hora_inicio, hora_fin, "
                + "invitados, incluye_dj "
                + "FROM evento ORDER BY fecha, hora_inicio, id";
        String sqlEspacios = "SELECT id_evento, id_espacio FROM evento_espacio ORDER BY id_espacio";

        try (Connection cn = ConexionBD.getConnection()) {

            Map<Integer, List<Espacio>> espaciosPorEvento = new HashMap<>();
            try (PreparedStatement ps = cn.prepareStatement(sqlEspacios);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    espaciosPorEvento
                            .computeIfAbsent(rs.getInt("id_evento"), k -> new ArrayList<>())
                            .add(Espacio.porId(rs.getInt("id_espacio")));
                }
            }

            List<Evento> eventos = new ArrayList<>();
            try (PreparedStatement ps = cn.prepareStatement(sqlEventos);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    int tipo = rs.getInt("id_tipo");
                    String cliente = rs.getString("cliente");
                    LocalDate fecha = rs.getDate("fecha").toLocalDate();
                    LocalTime horaInicio = rs.getTime("hora_inicio").toLocalTime();
                    LocalTime horaFin = rs.getTime("hora_fin").toLocalTime();
                    int invitados = rs.getInt("invitados");
                    List<Espacio> espacios = espaciosPorEvento.getOrDefault(id, List.of());

                    Evento evento;
                    if (tipo == TIPO_MATRIMONIO) {
                        evento = new Matrimonio(cliente, fecha, horaInicio, horaFin,
                                invitados, espacios);
                    } else if (tipo == TIPO_FIESTA_COMERCIAL) {
                        evento = new FiestaComercial(cliente, fecha, horaInicio, horaFin,
                                invitados, espacios, rs.getBoolean("incluye_dj"));
                    } else {
                        throw new PersistenciaException("Tipo de evento desconocido: " + tipo);
                    }
                    evento.setId(id);
                    eventos.add(evento);
                }
            }
            return eventos;
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No fue posible consultar los eventos: "
                    + e.getMessage(), e);
        }
    }

    private void cargarParametros(PreparedStatement ps, Evento e) throws SQLException {
        if (e instanceof Matrimonio) {
            ps.setInt(1, TIPO_MATRIMONIO);
            ps.setNull(7, Types.BOOLEAN);
        } else if (e instanceof FiestaComercial fiesta) {
            ps.setInt(1, TIPO_FIESTA_COMERCIAL);
            ps.setBoolean(7, fiesta.isIncluyeDj());
        } else {
            throw new SQLException("Tipo de evento no soportado");
        }
        ps.setString(2, e.getCliente());
        ps.setDate(3, Date.valueOf(e.getFecha()));
        ps.setTime(4, Time.valueOf(e.getHoraInicio()));
        ps.setTime(5, Time.valueOf(e.getHoraFin()));
        ps.setInt(6, e.getInvitados());
    }

    private void guardarEspacios(Connection cn, int idEvento, List<Espacio> espacios)
            throws SQLException {
        String sql = "INSERT INTO evento_espacio (id_evento, id_espacio) VALUES (?, ?)";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            for (Espacio espacio : espacios) {
                ps.setInt(1, idEvento);
                ps.setInt(2, espacio.getId());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    @Override
    public void insertar(Evento evento) throws PersistenciaException {
        String sql = "INSERT INTO evento "
                + "(id_tipo, cliente, fecha, hora_inicio, hora_fin, invitados, incluye_dj) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection cn = ConexionBD.getConnection()) {
            cn.setAutoCommit(false);
            try {
                int idNuevo;
                try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    cargarParametros(ps, evento);
                    ps.executeUpdate();
                    try (ResultSet claves = ps.getGeneratedKeys()) {
                        if (!claves.next()) {
                            throw new SQLException("La base de datos no entregó el identificador.");
                        }
                        idNuevo = claves.getInt(1);
                    }
                }
                guardarEspacios(cn, idNuevo, evento.getEspacios());
                cn.commit();
                evento.setId(idNuevo);
            } catch (SQLException e) {
                cn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible insertar el evento: "
                    + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Evento evento) throws PersistenciaException {
        if (evento.getId() <= 0) {
            throw new PersistenciaException("Identificador inválido para actualizar.");
        }
        String sql = "UPDATE evento SET id_tipo=?, cliente=?, fecha=?, hora_inicio=?, "
                + "hora_fin=?, invitados=?, incluye_dj=? WHERE id=?";
        try (Connection cn = ConexionBD.getConnection()) {
            cn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    cargarParametros(ps, evento);
                    ps.setInt(8, evento.getId());
                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("No existe un evento con identificador "
                                + evento.getId() + ".");
                    }
                }
                try (PreparedStatement ps = cn.prepareStatement(
                        "DELETE FROM evento_espacio WHERE id_evento=?")) {
                    ps.setInt(1, evento.getId());
                    ps.executeUpdate();
                }
                guardarEspacios(cn, evento.getId(), evento.getEspacios());
                cn.commit();
            } catch (SQLException e) {
                cn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar el evento: "
                    + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        if (id <= 0) {
            throw new PersistenciaException("Identificador inválido para eliminar.");
        }

        String sql = "DELETE FROM evento WHERE id=?";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el evento: "
                    + e.getMessage(), e);
        }
    }
}
