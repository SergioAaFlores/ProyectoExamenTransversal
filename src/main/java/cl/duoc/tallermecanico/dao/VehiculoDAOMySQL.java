package cl.duoc.tallermecanico.dao;

import cl.duoc.tallermecanico.conexion.ConexionBD;
import cl.duoc.tallermecanico.model.Vehiculo;
import cl.duoc.tallermecanico.model.VehiculoCombustion;
import cl.duoc.tallermecanico.model.VehiculoElectrico;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class VehiculoDAOMySQL implements VehiculoDAO {

    @Override
    public List<Vehiculo> obtenerTodos() throws PersistenciaException {
        String sql = "SELECT id, tipo_vehiculo, patente, marca, modelo, vin, anio_fabricacion, "
                + "autonomia, bateria_certificada, garantia_extendida, cilindrada, tipo_combustible "
                + "FROM vehiculo ORDER BY id";

        List<Vehiculo> vehiculos = new ArrayList<>();

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String tipo = rs.getString("tipo_vehiculo");
                Vehiculo vehiculo;

                if (VehiculoElectrico.TIPO.equals(tipo)) {
                    vehiculo = new VehiculoElectrico(
                            rs.getString("patente"),
                            rs.getString("marca"),
                            rs.getString("modelo"),
                            rs.getString("vin"),
                            rs.getInt("anio_fabricacion"),
                            rs.getInt("autonomia"),
                            rs.getBoolean("bateria_certificada"),
                            rs.getBoolean("garantia_extendida"));
                } else if (VehiculoCombustion.TIPO.equals(tipo)) {
                    vehiculo = new VehiculoCombustion(
                            rs.getString("patente"),
                            rs.getString("marca"),
                            rs.getString("modelo"),
                            rs.getString("vin"),
                            rs.getInt("anio_fabricacion"),
                            rs.getInt("cilindrada"),
                            rs.getString("tipo_combustible"));
                } else {
                    throw new PersistenciaException("Tipo de vehículo desconocido en la base de datos: " + tipo);
                }

                vehiculo.setId(rs.getInt("id"));
                vehiculos.add(vehiculo);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener los vehículos: " + e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            throw new PersistenciaException("Registro con datos inválidos en BD: " + e.getMessage(), e);
        }
        return vehiculos;
    }

    @Override
    public void insertar(Vehiculo vehiculo) throws PersistenciaException {
        String sql = "INSERT INTO vehiculo (tipo_vehiculo, patente, marca, modelo, vin, anio_fabricacion, "
                + "autonomia, bateria_certificada, garantia_extendida, cilindrada, tipo_combustible) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, vehiculo.getTipo());
            ps.setString(2, vehiculo.getPatente());
            ps.setString(3, vehiculo.getMarca());
            ps.setString(4, vehiculo.getModelo());
            ps.setString(5, vehiculo.getVin());
            ps.setInt(6, vehiculo.getAnioFabricacion());

            if (vehiculo instanceof VehiculoElectrico electrico) {
                ps.setInt(7, electrico.getAutonomia());
                ps.setBoolean(8, electrico.isBateriaCertificada());
                ps.setBoolean(9, electrico.isGarantiaExtendida());
                ps.setNull(10, Types.INTEGER);
                ps.setNull(11, Types.VARCHAR);
            } else if (vehiculo instanceof VehiculoCombustion combustion) {
                ps.setNull(7, Types.INTEGER);
                ps.setNull(8, Types.BOOLEAN);
                ps.setNull(9, Types.BOOLEAN);
                ps.setInt(10, combustion.getCilindrada());
                ps.setString(11, combustion.getTipoCombustible());
            } else {
                throw new PersistenciaException("Tipo de vehículo no soportado.");
            }

            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    vehiculo.setId(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible insertar el vehículo: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Vehiculo vehiculo) throws PersistenciaException {
        String sql = "UPDATE vehiculo SET tipo_vehiculo = ?, patente = ?, marca = ?, modelo = ?, vin = ?, "
                + "anio_fabricacion = ?, autonomia = ?, bateria_certificada = ?, garantia_extendida = ?, "
                + "cilindrada = ?, tipo_combustible = ? WHERE id = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, vehiculo.getTipo());
            ps.setString(2, vehiculo.getPatente());
            ps.setString(3, vehiculo.getMarca());
            ps.setString(4, vehiculo.getModelo());
            ps.setString(5, vehiculo.getVin());
            ps.setInt(6, vehiculo.getAnioFabricacion());

            if (vehiculo instanceof VehiculoElectrico electrico) {
                ps.setInt(7, electrico.getAutonomia());
                ps.setBoolean(8, electrico.isBateriaCertificada());
                ps.setBoolean(9, electrico.isGarantiaExtendida());
                ps.setNull(10, Types.INTEGER);
                ps.setNull(11, Types.VARCHAR);
            } else if (vehiculo instanceof VehiculoCombustion combustion) {
                ps.setNull(7, Types.INTEGER);
                ps.setNull(8, Types.BOOLEAN);
                ps.setNull(9, Types.BOOLEAN);
                ps.setInt(10, combustion.getCilindrada());
                ps.setString(11, combustion.getTipoCombustible());
            } else {
                throw new PersistenciaException("Tipo de vehículo no soportado.");
            }

            ps.setInt(12, vehiculo.getId());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No existe un vehículo con id " + vehiculo.getId() + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar el vehículo: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM vehiculo WHERE id = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No existe un vehículo con id " + id + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el vehículo: " + e.getMessage(), e);
        }
    }
}
