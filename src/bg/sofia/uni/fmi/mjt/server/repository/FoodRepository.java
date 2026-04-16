package bg.sofia.uni.fmi.mjt.server.repository;

import bg.sofia.uni.fmi.mjt.api.response.Food;
import bg.sofia.uni.fmi.mjt.exception.RequesterException;

import java.util.List;

public interface FoodRepository {
    Food findById(int id) throws RequesterException;

    List<Food> findByKeywords(String query) throws RequesterException;

    Food findByBarcode(String barcode) throws RequesterException;
}
