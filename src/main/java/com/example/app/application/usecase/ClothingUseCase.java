package com.example.app.application.usecase;
import com.example.app.domain.entity.*;
import com.example.app.domain.BusinessException;
import com.example.app.application.dto.ClothingDto;
import java.util.*;
public interface ClothingUseCase {
    List<Clothing> search(String query,String category,int sort) throws BusinessException;
    Set<String> categories() throws BusinessException;
    Clothing get(long id) throws BusinessException;
    long create(User user,ClothingDto dto) throws BusinessException;
    void update(User user,long id,ClothingDto dto) throws BusinessException;
    void delete(User user,long id) throws BusinessException;
}
