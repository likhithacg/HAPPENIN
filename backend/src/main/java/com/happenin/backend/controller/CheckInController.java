
package com.happenin.backend.controller;

import com.happenin.backend.bookingdto.CheckInResponse;
import com.happenin.backend.service.CheckInService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/check-in")
@CrossOrigin(origins = "*")
public class CheckInController {

    private final CheckInService checkInService;

    public CheckInController(CheckInService checkInService) {
        this.checkInService = checkInService;
    }

    @PostMapping
    public ResponseEntity<CheckInResponse> checkIn(
            @RequestParam String ticketCode,
            @RequestParam Long scannerId
    ) {

        CheckInResponse response =
                checkInService.checkIn(ticketCode, scannerId);

        String status = response.getStatus();

        if ("UNAUTHORIZED".equals(status)) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(response);
        }

        if ("INVALID".equals(status)) {
            return ResponseEntity
                    .badRequest()
                    .body(response);
        }

        if ("ALREADY_USED".equals(status) ||
                "CANCELLED".equals(status)) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(response);
        }

        if ("CHECKED_IN".equals(status)) {
            return ResponseEntity.ok(response);
        }

        return ResponseEntity
                .badRequest()
                .body(response);
    }
}
