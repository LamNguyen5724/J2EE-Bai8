package com.example.Bai6.repository;

import java.util.Optional;

import com.example.Bai6.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AccountRepository extends JpaRepository<Account, Integer> {

    @Query("SELECT a FROM Account a WHERE a.loginName = :loginName")
    Optional<Account> findByLoginName(@Param("loginName") String loginName);

}