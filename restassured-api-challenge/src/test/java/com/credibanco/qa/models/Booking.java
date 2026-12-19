package com.credibanco.qa.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Booking {
  private String firstname;
  private String lastname;
  private int totalprice;
  private boolean depositpaid;
  private BookingDates bookingdates;
  private String additionalneeds;
}