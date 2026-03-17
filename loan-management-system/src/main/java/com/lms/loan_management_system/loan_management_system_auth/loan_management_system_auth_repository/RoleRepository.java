package com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_enity.Role;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(String name);
}