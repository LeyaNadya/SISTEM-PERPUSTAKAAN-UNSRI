package dao;

import config.DataException;
import config.KoneksiDatabase;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Pembantu bersama untuk seluruh kelas dao. Semua kueri memakai PreparedStatement. */
public abstract class BaseDao {

    protected interface Pemeta<T> {
        T petakan(ResultSet rs) throws SQLException;
    }

    protected static Connection koneksi() {
        return KoneksiDatabase.getKoneksi();
    }

    private static void ikat(PreparedStatement ps, Object[] args) throws SQLException {
        for (int i = 0; i < args.length; i++) {
            Object a = args[i];
            int n = i + 1;
            if (a == null) {
                ps.setNull(n, Types.NULL);
            } else if (a instanceof LocalDate) {
                ps.setDate(n, Date.valueOf((LocalDate) a));
            } else if (a instanceof LocalDateTime) {
                ps.setTimestamp(n, Timestamp.valueOf((LocalDateTime) a));
            } else if (a instanceof Boolean) {
                ps.setInt(n, ((Boolean) a) ? 1 : 0);
            } else {
                ps.setObject(n, a);
            }
        }
    }

    private static DataException gagal(SQLException e) {
        return new DataException("Kesalahan basis data: " + e.getMessage(), e);
    }

    protected <T> List<T> daftar(String sql, Pemeta<T> pemeta, Object... args) {
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ikat(ps, args);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> hasil = new ArrayList<>();
                while (rs.next()) {
                    hasil.add(pemeta.petakan(rs));
                }
                return hasil;
            }
        } catch (SQLException e) {
            throw gagal(e);
        }
    }

    protected <T> T satu(String sql, Pemeta<T> pemeta, Object... args) {
        List<T> hasil = daftar(sql, pemeta, args);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    protected int ubah(String sql, Object... args) {
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ikat(ps, args);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw gagal(e);
        }
    }

    /** Menjalankan INSERT dan mengembalikan kunci yang dibangkitkan. */
    protected int sisip(String sql, Object... args) {
        try (PreparedStatement ps = koneksi().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ikat(ps, args);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw gagal(e);
        }
    }

    protected int hitung(String sql, Object... args) {
        Integer n = satu(sql, rs -> rs.getInt(1), args);
        return n == null ? 0 : n;
    }

    protected double jumlah(String sql, Object... args) {
        Double n = satu(sql, rs -> rs.getDouble(1), args);
        return n == null ? 0 : n;
    }

    protected static LocalDate tgl(ResultSet rs, String kolom) throws SQLException {
        Date d = rs.getDate(kolom);
        return d == null ? null : d.toLocalDate();
    }

    protected static LocalDateTime waktu(ResultSet rs, String kolom) throws SQLException {
        Timestamp t = rs.getTimestamp(kolom);
        return t == null ? null : t.toLocalDateTime();
    }

    protected static String suka(String kata) {
        return "%" + (kata == null ? "" : kata.trim()) + "%";
    }
}
