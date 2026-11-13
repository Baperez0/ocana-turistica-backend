package com.ocana.turistica.service;

import com.ocana.turistica.dto.SearchResultDTO;
import com.ocana.turistica.model.TouristSpot;
import com.ocana.turistica.model.enums.SpotStatus;
import com.ocana.turistica.repository.HotelRepository;
import com.ocana.turistica.repository.RestaurantRepository;
import com.ocana.turistica.repository.TouristSpotRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SearchServiceTest {

    @Mock
    private TouristSpotRepository touristSpotRepository;

    @Mock
    private HotelRepository hotelRepository;

    @Mock
    private RestaurantRepository restaurantRepository;

    @InjectMocks
    private SearchService searchService;

    @Test
    void tipoAllDevuelveLaSegundaPaginaDeSitios() {
        List<TouristSpot> spots = new ArrayList<>();
        for (int i = 1; i <= 25; i++) {
            TouristSpot spot = new TouristSpot();
            spot.setId(UUID.randomUUID());
            spot.setName("Sitio " + i);
            spot.setLatitude(7.0);
            spot.setLongitude(-73.0);
            spots.add(spot);
        }

        when(touristSpotRepository.searchByNameOrDescription(anyString(), any(SpotStatus.class), any(Pageable.class)))
            .thenAnswer(inv -> recortar(spots, inv.getArgument(2)));
        when(hotelRepository.search(anyString(), any(Pageable.class)))
            .thenAnswer(inv -> recortar(new ArrayList<com.ocana.turistica.model.Hotel>(), inv.getArgument(1)));
        when(restaurantRepository.search(anyString(), any(Pageable.class)))
            .thenAnswer(inv -> recortar(new ArrayList<com.ocana.turistica.model.Restaurant>(), inv.getArgument(1)));

        // Pagina 0-based 1 con tamaño 10: los sitios 11 a 20
        Page<SearchResultDTO> resultado = searchService.search("ocana", "all", PageRequest.of(1, 10));

        assertEquals(10, resultado.getContent().size());
        assertEquals(25, resultado.getTotalElements());
        assertEquals("Sitio 11", resultado.getContent().get(0).getName());
        assertEquals("Sitio 20", resultado.getContent().get(9).getName());
    }

    private static <T> Page<T> recortar(List<T> todos, Pageable pageable) {
        int desde = (int) pageable.getOffset();
        int hasta = Math.min(desde + pageable.getPageSize(), todos.size());
        return new PageImpl<>(todos.subList(desde, hasta), pageable, todos.size());
    }
}
