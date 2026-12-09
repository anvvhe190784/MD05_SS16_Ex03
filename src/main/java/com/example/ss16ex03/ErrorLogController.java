package com.example.ss16ex03;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes an endpoint that triggers a runtime exception to verify single-line JSON stack_trace logging.
 */
@RestController
public class ErrorLogController {

    private static final Logger log = LoggerFactory.getLogger(ErrorLogController.class);

    @GetMapping("/api/test-error")
    public void testError() {
        log.info("Handling /api/test-error request");
        throw new IllegalStateException("Simulated payment gateway timeout");
    }
}
