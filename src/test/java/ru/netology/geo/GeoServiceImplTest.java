package ru.netology.geo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ru.netology.entity.Country;
import ru.netology.entity.Location;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class GeoServiceImplTest {

    private final GeoService geoService = new GeoServiceImpl();

    @DisplayName("Проверить работу метода public Location byIp(String ip)")
    @ParameterizedTest(name = "IP: {0} -> {1}")
    @MethodSource("provideIpAndExpectedLocation")
    void byIp_ShouldReturnExpectedLocation(String ip, Location expected) {
        Location actual = geoService.byIp(ip);

        if (expected == null) {
            assertNull(actual);
        } else {
            assertNotNull(actual);
            assertEquals(expected.getCity(), actual.getCity());
            assertEquals(expected.getCountry(), actual.getCountry());
            assertEquals(expected.getStreet(), actual.getStreet());
            assertEquals(expected.getBuiling(), actual.getBuiling());
        }
    }

    private static Stream<Arguments> provideIpAndExpectedLocation() {
        return Stream.of(

                Arguments.of(GeoServiceImpl.LOCALHOST, new Location(null, null, null, 0)),

                Arguments.of(GeoServiceImpl.MOSCOW_IP, new Location("Moscow", Country.RUSSIA, "Lenina", 15)),

                Arguments.of(GeoServiceImpl.NEW_YORK_IP, new Location("New York", Country.USA, " 10th Avenue", 32)),

                Arguments.of("172.123.45.67", new Location("Moscow", Country.RUSSIA, null, 0)),

                Arguments.of("96.45.67.89", new Location("New York", Country.USA, null, 0)),

                Arguments.of("10.0.0.1", null)
        );
    }
    @Test
    @DisplayName("Метод byCoordinates выбрасывает исключение, так как не реализован")
    void byCoordinates_throwsRuntimeException() {

        GeoServiceImpl geoService = new GeoServiceImpl();

        assertThrows(RuntimeException.class, () -> geoService.byCoordinates(55.75, 37.62));
    }
}