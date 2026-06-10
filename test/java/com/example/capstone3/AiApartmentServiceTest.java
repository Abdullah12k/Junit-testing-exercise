package com.example.capstone3;

import com.example.capstone3.DTO.Out.ApartmentReviewSummaryDTOOut;
import com.example.capstone3.DTO.Out.ApartmentServicesDTOOut;
import com.example.capstone3.DTO.Out.NeighborhoodSummaryDTOOut;
import com.example.capstone3.Models.Apartment;
import com.example.capstone3.Models.Building;
import com.example.capstone3.Models.Review;
import com.example.capstone3.Repository.ApartmentRepository;
import com.example.capstone3.Repository.OwnerRepository;
import com.example.capstone3.Repository.ReviewRepository;
import com.example.capstone3.Service.AiApartmentService;
import com.example.capstone3.Service.AiService;
import com.example.capstone3.Service.OverpassLocationService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AiApartmentServiceTest {

    @InjectMocks
    AiApartmentService aiApartmentService;

    @Mock
    ApartmentRepository apartmentRepository;

    @Mock
    ReviewRepository reviewRepository;

    @Mock
    OwnerRepository ownerRepository;

    @Mock
    OverpassLocationService overpassLocationService;

    @Mock
    AiService aiService;

    Building building;
    Apartment apartment;
    Review review;

    @BeforeEach
    void setUp() {
        building = new Building();
        building.setId(1);
        building.setName("Al Nakheel Building");
        building.setCity("Riyadh");
        building.setDistrict("Al Nakheel");
        building.setStreet("King Fahd Road");
        building.setLatitude(24.7136);
        building.setLongitude(46.6753);
        building.setHasParking(true);
        building.setHasElevator(true);
        building.setHasSecurity(true);
        building.setPetsAllowed(false);

        apartment = new Apartment();
        apartment.setId(1);
        apartment.setBuilding(building);
        apartment.setApartmentNumber("101");
        apartment.setMonthlyRent(2500.0);
        apartment.setBedrooms(2);
        apartment.setBathrooms(2);
        apartment.setArea(120.0);
        apartment.setFloorNumber(1);
        apartment.setFurnished(true);
        apartment.setAllowedTenantType("Family");
        apartment.setWaterIncluded(true);
        apartment.setInternetIncluded(true);
        apartment.setElectricityIncluded(false);

        review = new Review();
        review.setId(1);
        review.setApartment(apartment);
        review.setRating(5);
        review.setComment("Clean apartment and excellent location");
    }

    @Test
    public void getReviewSummaryTest() {
        when(apartmentRepository.findApartmentById(apartment.getId())).thenReturn(apartment);
        when(reviewRepository.findReviewByApartmentId(apartment.getId())).thenReturn(List.of(review));
        when(aiService.generateText(anyString(), eq("EN"))).thenReturn("Tenants are very satisfied");
        when(aiService.cleanAiText("Tenants are very satisfied")).thenReturn("Tenants are very satisfied");

        ApartmentReviewSummaryDTOOut result = aiApartmentService.getReviewSummary(apartment.getId(), "EN");

        Assertions.assertEquals("Tenants are very satisfied", result.getSummary());
        verify(apartmentRepository, times(1)).findApartmentById(apartment.getId());
        verify(reviewRepository, times(1)).findReviewByApartmentId(apartment.getId());
        verify(aiService, times(1)).generateText(anyString(), eq("EN"));
    }

    @Test
    public void getNeighborhoodSummaryTest() {
        ApartmentServicesDTOOut amenities = new ApartmentServicesDTOOut();
        amenities.setSchoolCount(4);
        amenities.setSupermarketCount(3);
        amenities.setRestaurantCount(6);
        amenities.setHospitalCount(2);
        amenities.setPharmacyCount(5);
        amenities.setGymCount(2);

        when(apartmentRepository.findApartmentById(apartment.getId())).thenReturn(apartment);
        when(overpassLocationService.analyzeApartmentLocation(building.getLatitude(), building.getLongitude(), 3000))
                .thenReturn(amenities);
        when(aiService.generateText(anyString(), eq("EN"))).thenReturn("The neighborhood is convenient for families");
        when(aiService.cleanAiText("The neighborhood is convenient for families")).thenReturn("The neighborhood is convenient for families");

        NeighborhoodSummaryDTOOut result = aiApartmentService.getNeighborhoodSummary(apartment.getId(), "EN");

        Assertions.assertEquals("Al Nakheel", result.getDistrict());
        Assertions.assertEquals(4, result.getNearbyCounts().getSchools());
        Assertions.assertEquals(2, result.getNearbyCounts().getHospitals());
        Assertions.assertEquals("The neighborhood is convenient for families", result.getSummary());
        verify(overpassLocationService, times(1)).analyzeApartmentLocation(building.getLatitude(),
                building.getLongitude(), 3000);
        verify(aiService, times(1)).generateText(anyString(), eq("EN"));
    }
}
