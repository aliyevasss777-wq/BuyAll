package com.example.app.domain.repository;
import com.example.app.domain.entity.Clothing;
import com.example.app.domain.BusinessException;
import java.util.*;
public interface ClothingRepository {
    List<Clothing> findAll() throws BusinessException;
    Optional<Clothing> findById(long id) throws BusinessException;
    long create(Clothing clothing) throws BusinessException;
    void update(Clothing clothing) throws BusinessException;
    void delete(long id) throws BusinessException;
}
