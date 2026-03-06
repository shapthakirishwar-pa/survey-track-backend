package com.example.reportAndAnalytics.repository;

import com.example.reportAndAnalytics.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // Used to map User IDs to Names for non-anonymous surveys
    List<User> findByDepartment(String department);
}
