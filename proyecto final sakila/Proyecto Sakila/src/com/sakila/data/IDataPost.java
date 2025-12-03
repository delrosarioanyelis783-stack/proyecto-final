package com.sakila.data;

import java.util.List;

public interface IDataPost<T> {
    boolean post(T obj);
    boolean put(T obj);
    boolean delete(int id);
    T get(int id);
    List<T> get();
    List<T> search(String text); // overload
}
