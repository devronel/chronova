package com.devcore.chronova.merchant.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.devcore.chronova.merchant.model.Merchant;

@Repository
public interface MerchantRepository extends JpaRepository<Merchant, Long> {

}
