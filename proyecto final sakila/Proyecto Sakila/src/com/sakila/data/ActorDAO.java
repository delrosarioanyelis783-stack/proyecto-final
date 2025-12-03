package com.sakila.data;

import com.sakila.models.Actor;
import java.sql.*;
import java.util.*;

public class ActorDAO extends DataContext<Actor> {

    @Override
    protected String getTableName() { return "actor"; }

    @Override
    protected Actor mapResult(ResultSet rs) throws Exception {
        return new Actor(
                rs.getInt("actor_id"),
                rs.getString("first_name"),
                rs.getString("last_name")
        );
    }

    @Override
    public boolean post(Actor a) {
        String sql = "INSERT INTO actor(first_name, last_name) VALUES (?, ?)";
        try (Connection con = DataConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, a.first_name);
            ps.setString(2, a.last_name);
            return ps.executeUpdate() > 0;

        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    @Override
    public boolean put(Actor a) {
        String sql = "UPDATE actor SET first_name=?, last_name=? WHERE actor_id=?";
        try (Connection con = DataConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, a.first_name);
            ps.setString(2, a.last_name);
            ps.setInt(3, a.actor_id);
            return ps.executeUpdate() > 0;

        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    @Override
    public boolean delete(int id) {
        String sql = "UPDATE actor SET last_update = last_update WHERE actor_id=?"; // soft-delete simulado
        try (Connection con = DataConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    @Override
    public List<Actor> search(String text) {
        List<Actor> list = new ArrayList<>();
        String sql = "SELECT * FROM actor WHERE first_name LIKE ? OR last_name LIKE ?";

        try (Connection con = DataConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + text + "%");
            ps.setString(2, "%" + text + "%");

            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapResult(rs));

        } catch (Exception e) { e.printStackTrace(); }

        return list;
    }
}
