package com.devcore.chronova.checkout.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.devcore.chronova.checkout.dto.CheckoutPayRequest;
import com.devcore.chronova.checkout.service.CheckoutService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/checkout")
public class CheckoutController {

  private final CheckoutService checkoutService;

  public CheckoutController(CheckoutService checkoutService){
    this.checkoutService = checkoutService;
  }

  @PostMapping("/{id}/pay")
  public ResponseEntity<Void> pay(
    @PathVariable("id") String id, 
    @Valid @RequestBody CheckoutPayRequest request
  ){
    checkoutService.pay(id, request);
    return ResponseEntity.noContent().build();
  }


  @PostMapping("/{id}/failed")
  public ResponseEntity<Void> failed(
    @PathVariable("id") String id){
    checkoutService.failed(id);
    return ResponseEntity.noContent().build();
  }

}
