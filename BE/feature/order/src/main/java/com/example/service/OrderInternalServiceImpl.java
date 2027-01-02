package com.example.service;

import com.example.common.interfaces.order.OrderInternalService;
import com.example.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderInternalServiceImpl implements OrderInternalService {

    private final OrderRepository orderRepository;

    @Override
    public boolean existsByUserId(String userId) {
        return orderRepository.existsByUserId(userId);
    }
}
