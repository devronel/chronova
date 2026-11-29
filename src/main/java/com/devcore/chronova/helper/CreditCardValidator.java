package com.devcore.chronova.helper;

import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class CreditCardValidator {

  public static boolean isValidLuhn(String input) {
    
    String digits = input.replaceAll("[\\s-]", "");
    if (!digits.matches("\\d{12,19}")) return false;
    int sum = 0;
    boolean dbl = false;
    
    for (int i = digits.length() - 1; i >= 0; i--) {
      int d = digits.charAt(i) - '0';
      if (dbl) {
        d *= 2;
        if (d > 9) d -= 9;
      }
      sum += d;
      dbl = !dbl;
    }

    return sum % 10 == 0;

  }


  public static boolean isValidExpirationDate(String expiryDate) {

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/uu");
    
    try {
      YearMonth cardExpiry = YearMonth.parse(expiryDate, formatter);
      
      YearMonth currentMonth = YearMonth.now(ZoneId.systemDefault());
      
      return !cardExpiry.isBefore(currentMonth);
        
    } catch (DateTimeParseException e) {
      return false;
    }
}
}
