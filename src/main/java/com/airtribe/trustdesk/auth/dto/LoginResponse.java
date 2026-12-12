
package com.airtribe.trustdesk.auth.dto;

public record LoginResponse(
        String token,
        String tokenType,
        String message
) {
}
