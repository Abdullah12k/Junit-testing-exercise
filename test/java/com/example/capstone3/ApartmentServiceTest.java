package com.example.capstone3;

import com.example.capstone3.Api.ApiException;
import com.example.capstone3.DTO.In.ApartmentDTOIn;
import com.example.capstone3.DTO.Out.ApartmentDTOOut;
import com.example.capstone3.Enums.ApartmentStatus;
import com.example.capstone3.Models.Apartment;
import com.example.capstone3.Models.Building;
import com.example.capstone3.Models.Owner;
import com.example.capstone3.Repository.ApartmentRepository;
import com.example.capstone3.Repository.BuildingRepository;
import com.example.capstone3.Repository.ContractRepository;
import com.example.capstone3.Repository.OwnerRepository;
import com.example.capstone3.Repository.ReservationRepository;
import com.example.capstone3.Service.AiService;
import com.example.capstone3.Service.ApartmentService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ApartmentServiceTest {

    @InjectMocks
    ApartmentService apartmentService;

    @Mock
    ApartmentRepository apartmentRepository;

    @Mock
    BuildingRepository buildingRepository;

    @Mock
    OwnerRepository ownerRepository;


    Owner owner;
    Building building;
    Apartment apartment;
    ApartmentDTOIn apartmentDTOIn;

    @BeforeEach
    void setUp() {
        owner = new Owner();
        owner.setId(1);
        owner.setFullName("Abdullah");

        building = new Building();
        building.setId(1);
        building.setOwner(owner);
        building.setDistrict("Al Nakheel");

        apartment = new Apartment();
        apartment.setId(1);
        apartment.setOwner(owner);
        apartment.setBuilding(building);
        apartment.setApartmentNumber("101");
        apartment.setMonthlyRent(2500.0);
        apartment.setNegotiable(false);
        apartment.setBedrooms(2);
        apartment.setBathrooms(2);
        apartment.setArea(120.0);
        apartment.setFloorNumber(1);
        apartment.setStatus(ApartmentStatus.AVAILABLE);
        apartment.setFurnished(true);

        apartmentDTOIn = new ApartmentDTOIn();
        apartmentDTOIn.setApartmentNumber("202");
        apartmentDTOIn.setMonthlyRent(3200.0);
        apartmentDTOIn.setNegotiable(false);
        apartmentDTOIn.setBedrooms(3);
        apartmentDTOIn.setBathrooms(2);
        apartmentDTOIn.setArea(150.0);
        apartmentDTOIn.setFloorNumber(2);
        apartmentDTOIn.setFurnished(true);
        apartmentDTOIn.setAllowedTenantType("Family");
        apartmentDTOIn.setWaterIncluded(true);
        apartmentDTOIn.setInternetIncluded(true);
        apartmentDTOIn.setElectricityIncluded(false);
    }

    @Test
    public void getApartmentByIdTest() {
        when(apartmentRepository.findApartmentById(apartment.getId())).thenReturn(apartment);

        ApartmentDTOOut result = apartmentService.getApartment(apartment.getId());

        Assertions.assertEquals(apartment.getId(), result.getId());
        Assertions.assertEquals("101", result.getApartmentNumber());
        verify(apartmentRepository, times(1)).findApartmentById(apartment.getId());
    }

    @Test
    public void addApartmentTest() {
        when(ownerRepository.findOwnerById(owner.getId())).thenReturn(owner);
        when(buildingRepository.findBuildingById(building.getId())).thenReturn(building);
        when(apartmentRepository.existsByBuilding_IdAndApartmentNumberIgnoreCase(building.getId(),
                "202")).thenReturn(false);

        apartmentService.addApartment(owner.getId(), building.getId(), apartmentDTOIn);

        ArgumentCaptor<Apartment> apartmentCaptor = ArgumentCaptor.forClass(Apartment.class);
        verify(apartmentRepository, times(1)).save(apartmentCaptor.capture());
        Assertions.assertEquals(ApartmentStatus.AVAILABLE, apartmentCaptor.getValue().getStatus());
        Assertions.assertEquals(owner, apartmentCaptor.getValue().getOwner());
    }

    @Test
    public void updateApartmentTest() {
        when(apartmentRepository.findApartmentById(apartment.getId())).thenReturn(apartment);
        when(apartmentRepository.existsByBuilding_IdAndApartmentNumberIgnoreCaseAndIdNot(building.getId(), "202", apartment.getId()))
                .thenReturn(false);

        apartmentService.updateApartment(apartment.getId(), apartmentDTOIn);

        Assertions.assertEquals("202", apartment.getApartmentNumber());
        Assertions.assertEquals(3200.0, apartment.getMonthlyRent());
        verify(apartmentRepository, times(1)).save(apartment);
    }

    @Test
    public void deleteApartmentTest() {
        when(apartmentRepository.findApartmentById(apartment.getId())).thenReturn(apartment);

        apartmentService.deleteApartment(apartment.getId());

        verify(apartmentRepository, times(1)).findApartmentById(apartment.getId());
        verify(apartmentRepository, times(1)).deleteById(apartment.getId());
    }

    @Test
    public void addDuplicateApartmentNumberTest() {
        when(ownerRepository.findOwnerById(owner.getId())).thenReturn(owner);
        when(buildingRepository.findBuildingById(building.getId())).thenReturn(building);
        when(apartmentRepository.existsByBuilding_IdAndApartmentNumberIgnoreCase(building.getId(), "202"))
                .thenReturn(true);

        ApiException exception = Assertions.assertThrows(ApiException.class, () -> apartmentService.addApartment(
                        owner.getId(), building.getId(), apartmentDTOIn));

        Assertions.assertEquals("Apartment number already exists in this building", exception.getMessage());
        verify(apartmentRepository, never()).save(any(Apartment.class));
    }

}
