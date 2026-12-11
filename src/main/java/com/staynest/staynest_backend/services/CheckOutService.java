package com.staynest.staynest_backend.services;

import com.staynest.staynest_backend.entity.Booking;

public interface CheckOutService {

    String getCheckOutSession(Booking booking, String successUrl , String failureUrl);
}
