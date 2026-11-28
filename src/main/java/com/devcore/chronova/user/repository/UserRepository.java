package com.devcore.chronova.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.devcore.chronova.user.model.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

}
