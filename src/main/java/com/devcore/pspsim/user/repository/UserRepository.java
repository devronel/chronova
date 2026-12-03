package com.devcore.pspsim.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.devcore.pspsim.user.model.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

}
