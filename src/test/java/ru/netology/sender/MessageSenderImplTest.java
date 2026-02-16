package ru.netology.sender;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import ru.netology.entity.Country;
import ru.netology.entity.Location;
import ru.netology.geo.GeoService;
import ru.netology.i18n.LocalizationService;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;


@DisplayName("Тесты MessageSenderImpl")
public class MessageSenderImplTest {

    @DisplayName("Поверить, что MessageSenderImpl всегда отправляет только русский текст, если ip относится к российскому сегменту адресов.")
    @ParameterizedTest(name = "IP: {0} -> {2}")
    @MethodSource("russianIpProvider")
    void givenRussianIp_whenSend_thenReturnsRussianText(String ip, Location location, String expected) {
        GeoService geoService = Mockito.mock(GeoService.class);
        LocalizationService localizationService = Mockito.mock(LocalizationService.class);
        MessageSenderImpl messageSender = new MessageSenderImpl(geoService, localizationService);

        when(geoService.byIp(ip)).thenReturn(location);
        when(localizationService.locale(Country.RUSSIA)).thenReturn(expected);

        Map<String, String> headers = new HashMap<>();
        headers.put(MessageSenderImpl.IP_ADDRESS_HEADER, ip);

        String actualMessage = messageSender.send(headers);

        assertEquals(expected, actualMessage);
        verify(geoService, times(1)).byIp(ip);
        verify(localizationService, times(2)).locale(Country.RUSSIA);
        verifyNoMoreInteractions(geoService, localizationService);
    }

    private static Stream<Arguments> russianIpProvider() {
        return Stream.of(
                Arguments.of(
                        "172.123.45.67",
                        new Location("Moscow", Country.RUSSIA, null, 0),
                        "Добро пожаловать"
                ),
                Arguments.of(
                        "172.0.32.11",
                        new Location("Moscow", Country.RUSSIA, "Lenina", 15),
                        "Добро пожаловать"
                )
        );
    }


    @DisplayName("Поверить, что MessageSenderImpl всегда отправляет только английский текст, если ip относится к американскому сегменту адресов.")
    @ParameterizedTest(name = "IP: {0} -> {2}")
    @MethodSource("americanIpProvider")
    void givenAmericanIp_whenSend_thenReturnsEnglishText(String ip, Location location, String expected) {
        GeoService geoService = Mockito.mock(GeoService.class);
        LocalizationService localizationService = Mockito.mock(LocalizationService.class);
        MessageSenderImpl messageSender = new MessageSenderImpl(geoService, localizationService);

        when(geoService.byIp(ip)).thenReturn(location);
        when(localizationService.locale(Country.USA)).thenReturn(expected);

        Map<String, String> headers = new HashMap<>();
        headers.put(MessageSenderImpl.IP_ADDRESS_HEADER, ip);
        String actualMessage = messageSender.send(headers);

        assertEquals(expected, actualMessage);
        verify(geoService, times(1)).byIp(ip);
        verify(localizationService, times(2)).locale(Country.USA);
        verifyNoMoreInteractions(geoService, localizationService);
    }

    private static Stream<Arguments> americanIpProvider() {
        return Stream.of(
                Arguments.of(
                        "96.45.67.89",
                        new Location("New York", Country.USA, null, 0),
                        "Welcome"
                ),
                Arguments.of(
                        "96.44.183.149",
                        new Location("New York", Country.USA, " 10th Avenue", 32),
                        "Welcome"
                )
        );
    }
}