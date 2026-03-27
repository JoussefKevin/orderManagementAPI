package com.group05.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.group05.dto.OrderListResponseDTO;
import com.group05.model.Order;

@Mapper(
        componentModel = "spring",
        uses = { OrderStateMapper.class, OrderItemListMapper.class },  // ← agregar
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface OrderListMapper {

    @Mapping(source = "items", target = "items")  // ← agregar
    OrderListResponseDTO toListDto(Order order);
}