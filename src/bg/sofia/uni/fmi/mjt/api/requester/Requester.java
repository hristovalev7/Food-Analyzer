package bg.sofia.uni.fmi.mjt.api.requester;

import bg.sofia.uni.fmi.mjt.api.response.Food;
import bg.sofia.uni.fmi.mjt.exception.RequesterException;

import java.util.List;

public interface Requester {
    Food findById(int id) throws RequesterException;

    List<Food> findByKeywords(String query) throws RequesterException;
}
