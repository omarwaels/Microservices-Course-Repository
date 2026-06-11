package com.ecommerce.saga.payment.repository;
import com.ecommerce.saga.payment.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AccountRepository extends JpaRepository<Account, String> {}
