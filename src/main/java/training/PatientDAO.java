package training;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * MODEL / JDBC — talks to MySQL (Create, Read, Update, Delete).
 * OpenClinic equivalent: AdminPerson.getAllPatients(...) and similar SQL methods.
 *
 * JDBC objects used here:
 *   Connection         = phone line to the database
 *   PreparedStatement  = SQL question with ? placeholders (safer)
 *   ResultSet          = rows returned by SELECT
 */
public class PatientDAO {

    /** READ — all patients (like patient list after search). */
    public List<Patient> findAll() throws SQLException {
        String sql = "SELECT id, first_name, last_name, gender, birth_date, phone "
                + "FROM patients ORDER BY last_name, first_name";
        List<Patient> list = new ArrayList<Patient>();

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = Db.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } finally {
            close(rs, ps, conn);
        }
    }

    /** READ — one patient by id (edit screen). */
    public Patient findById(int id) throws SQLException {
        String sql = "SELECT id, first_name, last_name, gender, birth_date, phone "
                + "FROM patients WHERE id = ?";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = Db.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
            return null;
        } finally {
            close(rs, ps, conn);
        }
    }

    /** CREATE — insert a new patient. */
    public void insert(Patient patient) throws SQLException {
        String sql = "INSERT INTO patients (first_name, last_name, gender, birth_date, phone) "
                + "VALUES (?, ?, ?, ?, ?)";

        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = Db.getConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            bind(ps, patient);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                patient.setId(keys.getInt(1));
            }
            keys.close();
        } finally {
            close(null, ps, conn);
        }
    }

    /** UPDATE — change an existing patient. */
    public void update(Patient patient) throws SQLException {
        String sql = "UPDATE patients SET first_name = ?, last_name = ?, gender = ?, "
                + "birth_date = ?, phone = ? WHERE id = ?";

        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = Db.getConnection();
            ps = conn.prepareStatement(sql);
            bind(ps, patient);
            ps.setInt(6, patient.getId());
            ps.executeUpdate();
        } finally {
            close(null, ps, conn);
        }
    }

    /** DELETE — remove a patient by id. */
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM patients WHERE id = ?";

        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = Db.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();
        } finally {
            close(null, ps, conn);
        }
    }

    private void bind(PreparedStatement ps, Patient patient) throws SQLException {
        ps.setString(1, patient.getFirstName());
        ps.setString(2, patient.getLastName());
        ps.setString(3, patient.getGender());
        if (patient.getBirthDate() != null) {
            ps.setDate(4, patient.getBirthDate());
        } else {
            ps.setDate(4, null);
        }
        ps.setString(5, patient.getPhone());
    }

    private Patient mapRow(ResultSet rs) throws SQLException {
        Patient p = new Patient();
        p.setId(rs.getInt("id"));
        p.setFirstName(rs.getString("first_name"));
        p.setLastName(rs.getString("last_name"));
        p.setGender(rs.getString("gender"));
        Date birth = rs.getDate("birth_date");
        p.setBirthDate(birth);
        p.setPhone(rs.getString("phone"));
        return p;
    }

    private void close(ResultSet rs, PreparedStatement ps, Connection conn) {
        try {
            if (rs != null) {
                rs.close();
            }
        } catch (SQLException ignored) {
        }
        try {
            if (ps != null) {
                ps.close();
            }
        } catch (SQLException ignored) {
        }
        try {
            if (conn != null) {
                conn.close();
            }
        } catch (SQLException ignored) {
        }
    }
}
