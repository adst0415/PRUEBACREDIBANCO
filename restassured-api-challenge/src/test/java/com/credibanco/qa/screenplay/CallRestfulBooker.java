package com.credibanco.qa.screenplay;

import com.credibanco.qa.api.BookingApi;
import com.credibanco.qa.core.AuthTokenManager;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class CallRestfulBooker {
  private final BookingApi bookingApi;
  private final AuthTokenManager tokenManager;
}