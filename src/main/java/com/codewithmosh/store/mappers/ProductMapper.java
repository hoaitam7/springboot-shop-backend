package com.codewithmosh.store.mappers;

import com.codewithmosh.store.dtos.ProductDTO;
import com.codewithmosh.store.entities.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ProductMapper
{
    @Mapping(target="categoryId", source = "category.id")
    @Mapping(target = "img", source = "img")
    ProductDTO toDTO(Product product);
    Product toEntity(ProductDTO productDTO);
    @Mapping(target ="category", ignore = true)
    @Mapping(target = "id", ignore = true)
    void update(ProductDTO productDTO, @MappingTarget Product product);
}
