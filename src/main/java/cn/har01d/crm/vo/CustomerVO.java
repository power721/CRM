package cn.har01d.crm.vo;

import cn.har01d.crm.entity.Customer;

import java.time.LocalDateTime;

public record CustomerVO(
        Long id,
        String name,
        String email,
        String phone,
        String company,
        Customer.CustomerStatus status,
        String industry,
        String address,
        String notes,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static CustomerVO from(Customer c) {
        return new CustomerVO(c.getId(), c.getName(), c.getEmail(), c.getPhone(),
                c.getCompany(), c.getStatus(), c.getIndustry(), c.getAddress(),
                c.getNotes(), c.getCreatedAt(), c.getUpdatedAt());
    }
}
