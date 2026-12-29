package com.booking.dto;

import com.booking.domain.OrderStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class OrderResponseTest {
    static Stream<Arguments> getStatusMappings()
    {
        return Stream.of(
                Arguments.of(OrderStatus.ACCEPTED,"ACCEPTED"),
                Arguments.of(OrderStatus.COOKING, "COOKING"),
                Arguments.of(OrderStatus.READY, "READY"),
                Arguments.of(OrderStatus.COMPLETED, "COMPLETED"),
                Arguments.of(OrderStatus.CANCELLED, "CANCELLED"));
    }
    @ParameterizedTest(name = "{0} -> {1}")
    @MethodSource("getStatusMappings")
    void mapStatus_returnExpectedString(OrderStatus status, String expected) {
        // when
        String actual = OrderResponse.mapStatus(status);

        // then
        assertEquals(expected, actual);
    }

    @Test
    void statusMapping_containsAllOrderStatuses() {
        // given
        long mappingCount = getStatusMappings().count();

        // then
        int enumCount = OrderStatus.values().length;

        // when
        assertEquals(mappingCount, enumCount);
    }
}
