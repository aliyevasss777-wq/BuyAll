package com.example.app.application.dto;
import java.math.BigDecimal;
public record ClothingDto(String name,String category,String size,String condition,BigDecimal price,int stock,String description){}
