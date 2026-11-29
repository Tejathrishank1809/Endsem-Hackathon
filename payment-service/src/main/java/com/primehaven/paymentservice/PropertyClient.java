
package com.primehaven.paymentservice;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "PROPERTY-SERVICE")
public interface PropertyClient {

    @GetMapping("/api/properties/{id}")
    PropertyResponse getProperty(@PathVariable("id") Long id);
}
