package com.devcore.chronova.checkout.controller;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.Instant;
import java.util.Currency;
import java.util.Locale;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import com.devcore.chronova.exception.ResourceNotFoundException;
import com.devcore.chronova.payment.enums.PaymentStatus;
import com.devcore.chronova.payment.model.Payment;
import com.devcore.chronova.payment.repository.PaymentRepository;

@Controller
@RequestMapping("/checkout")
public class CheckoutPageController {

  private final PaymentRepository paymentRepository;

  public CheckoutPageController(PaymentRepository paymentRepository){
    this.paymentRepository = paymentRepository;
  }

  @GetMapping("/{id}")
  public String home(@PathVariable("id") String id, Model model){

    Payment payment = paymentRepository.findByPublicId(id)
      .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

    String code = (payment.getCurrency() != null && !payment.getCurrency().isBlank()) 
        ? payment.getCurrency().toUpperCase() 
        : "PHP";

    long amountInCentavos = payment.getAmount();
    BigDecimal actualAmount = BigDecimal.valueOf(amountInCentavos, 2);
    NumberFormat formatter = NumberFormat.getCurrencyInstance(Locale.of("en", "PH"));
    formatter.setCurrency(Currency.getInstance(code));

    model.addAttribute("publicId", payment.getPublicId());
    model.addAttribute("amount", formatter.format(actualAmount));
    model.addAttribute("merchantName", payment.getMerchant().getName());
    model.addAttribute("reference", payment.getReference());
    model.addAttribute("description", payment.getDescription());
    model.addAttribute("isPaid", payment.getStatus() == PaymentStatus.SUCCEEDED);
    model.addAttribute("isExpired", payment.getStatus() == PaymentStatus.EXPIRED);
    model.addAttribute("isFailed", payment.getStatus() == PaymentStatus.FAILED);

    return "checkout";
  }

}
