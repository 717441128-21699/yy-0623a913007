package com.medicalaesthetic.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.medicalaesthetic.domain.entity.Consultant;
import com.medicalaesthetic.domain.entity.Customer;
import com.medicalaesthetic.domain.entity.CustomerOwnership;
import com.medicalaesthetic.infrastructure.mapper.ConsultantMapper;
import com.medicalaesthetic.infrastructure.mapper.CustomerMapper;
import com.medicalaesthetic.infrastructure.mapper.CustomerOwnershipMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CustomerRepository {

    private final CustomerMapper customerMapper;
    private final CustomerOwnershipMapper customerOwnershipMapper;
    private final ConsultantMapper consultantMapper;

    public Optional<Customer> findByCustomerCode(String customerCode) {
        Customer customer = customerMapper.selectOne(
                new LambdaQueryWrapper<Customer>().eq(Customer::getCustomerCode, customerCode)
        );
        return Optional.ofNullable(customer);
    }

    public Optional<Customer> findByPhone(String phone) {
        Customer customer = customerMapper.selectOne(
                new LambdaQueryWrapper<Customer>().eq(Customer::getPhone, phone)
        );
        return Optional.ofNullable(customer);
    }

    public void saveOrUpdateCustomer(Customer customer) {
        if (customer.getId() == null) {
            customerMapper.insert(customer);
        } else {
            customerMapper.updateById(customer);
        }
    }

    public List<CustomerOwnership> findActiveOwnerships(String customerCode, LocalDateTime effectiveTime) {
        LambdaQueryWrapper<CustomerOwnership> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CustomerOwnership::getCustomerCode, customerCode)
                .eq(CustomerOwnership::getIsCurrent, 1)
                .le(CustomerOwnership::getEffectiveStartTime, effectiveTime)
                .and(w -> w.isNull(CustomerOwnership::getEffectiveEndTime)
                        .or().ge(CustomerOwnership::getEffectiveEndTime, effectiveTime));
        wrapper.orderByDesc(CustomerOwnership::getPriority, CustomerOwnership::getEffectiveStartTime);
        return customerOwnershipMapper.selectList(wrapper);
    }

    public List<CustomerOwnership> findOwnershipsByType(String customerCode, Integer ownershipType, LocalDateTime effectiveTime) {
        LambdaQueryWrapper<CustomerOwnership> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CustomerOwnership::getCustomerCode, customerCode)
                .eq(CustomerOwnership::getOwnershipType, ownershipType)
                .eq(CustomerOwnership::getIsCurrent, 1)
                .le(CustomerOwnership::getEffectiveStartTime, effectiveTime)
                .and(w -> w.isNull(CustomerOwnership::getEffectiveEndTime)
                        .or().ge(CustomerOwnership::getEffectiveEndTime, effectiveTime));
        wrapper.orderByDesc(CustomerOwnership::getPriority, CustomerOwnership::getEffectiveStartTime);
        return customerOwnershipMapper.selectList(wrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveOwnership(CustomerOwnership ownership) {
        if (ownership.getId() == null) {
            customerOwnershipMapper.insert(ownership);
        } else {
            customerOwnershipMapper.updateById(ownership);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void expireOldOwnerships(String customerCode, Integer ownershipType, LocalDateTime expireTime) {
        CustomerOwnership update = new CustomerOwnership();
        update.setIsCurrent(0);
        update.setEffectiveEndTime(expireTime);
        LambdaQueryWrapper<CustomerOwnership> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CustomerOwnership::getCustomerCode, customerCode)
                .eq(CustomerOwnership::getOwnershipType, ownershipType)
                .eq(CustomerOwnership::getIsCurrent, 1);
        customerOwnershipMapper.update(update, wrapper);
    }

    public Optional<Consultant> findConsultantByCode(String consultantCode) {
        Consultant consultant = consultantMapper.selectOne(
                new LambdaQueryWrapper<Consultant>().eq(Consultant::getConsultantCode, consultantCode)
        );
        return Optional.ofNullable(consultant);
    }

    public List<Consultant> findConsultantsByStore(String storeCode) {
        return consultantMapper.selectList(
                new LambdaQueryWrapper<Consultant>()
                        .eq(Consultant::getStoreCode, storeCode)
                        .eq(Consultant::getStatus, 1)
        );
    }

    public List<Consultant> findConsultantsByType(Integer consultantType, String storeCode) {
        LambdaQueryWrapper<Consultant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Consultant::getConsultantType, consultantType)
                .eq(Consultant::getStatus, 1);
        if (storeCode != null && !storeCode.isEmpty()) {
            wrapper.eq(Consultant::getStoreCode, storeCode);
        }
        return consultantMapper.selectList(wrapper);
    }
}
