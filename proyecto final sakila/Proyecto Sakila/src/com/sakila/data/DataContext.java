package com.sakila.data;

import java.sql.*;
import java.util.*;

public abstract class DataContext<T> implements IDataPost<T> {

    protected abstract T mapResult(ResultSet rs) throws Exception;

    protected abstract String getTableName();

    @Override
    public List<T> get() {
        List<T> list = new ArrayList<>();
        String sql = "SELECT * FROM " + getTableName();

        try (Connection con = DataConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) list.add(mapResult(rs));

        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    @Override
    public T get(int id) {
        try (Connection con = DataConnection.getConnection()) {
            String sql = "SELECT * FROM " + getTableName() + " WHERE " + getTableName() + "_id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapResult(rs);

        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }
}
