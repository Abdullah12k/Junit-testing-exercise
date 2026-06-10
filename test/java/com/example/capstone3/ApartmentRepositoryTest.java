package com.example.capstone3;

import com.example.capstone3.Enums.ApartmentStatus;
import com.example.capstone3.Models.Apartment;
import com.example.capstone3.Models.Building;
import com.example.capstone3.Models.Owner;
import com.example.capstone3.Repository.ApartmentRepository;
import com.example.capstone3.Repository.BuildingRepository;
import com.example.capstone3.Repository.OwnerRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class ApartmentRepositoryTest {

    @Autowired
    ApartmentRepository apartmentRepository;

    @Autowired
    OwnerRepository ownerRepository;

    @Autowired
    BuildingRepository buildingRepository;

    Owner owner;
    Building building;
    Apartment apartment;

    @BeforeEach
    void setUp() {
        owner = new Owner();
        owner.setFullName("Abdullah");
        owner.setEmail("abdullah@test.com");
        owner.setPhoneNumber("0500000001");
        owner.setCommercialRegistrationNumber("1234567890");
        ownerRepository.save(owner);

        building = new Building();
        building.setOwner(owner);
        building.setName("Al Nakheel Building");
        building.setCity("Riyadh");
        building.setDistrict("Al Nakheel");
        building.setStreet("King Fahd Road");
        building.setLatitude(24.7136);
        building.setLongitude(46.6753);
        buildingRepository.save(building);

        apartment = new Apartment();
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
    }

    @Test
    public void findApartmentByIdTest() {
        apartmentRepository.save(apartment);

        Apartment result = apartmentRepository.findApartmentById(apartment.getId());

        Assertions.assertThat(result).isEqualTo(apartment);
    }

    @Test
    public void findApartmentsByOwnerIdTest() {
        apartmentRepository.save(apartment);

        List<Apartment> result = apartmentRepository.findApartmentsByOwnerId(owner.getId());

        Assertions.assertThat(result).hasSize(1);
        Assertions.assertThat(result.get(0).getOwner().getId()).isEqualTo(owner.getId());
    }

    @Test
    public void findApartmentsByStatusTest() {
        apartmentRepository.save(apartment);

        List<Apartment> result = apartmentRepository.findByStatus(ApartmentStatus.AVAILABLE);

        Assertions.assertThat(result).hasSize(1);
        Assertions.assertThat(result.get(0).getStatus()).isEqualTo(ApartmentStatus.AVAILABLE);
    }

    @Test
    public void apartmentNumberExistsIgnoringCaseTest() {
        apartmentRepository.save(apartment);

        boolean result = apartmentRepository.existsByBuilding_IdAndApartmentNumberIgnoreCase(
                building.getId(), "101");

        Assertions.assertThat(result).isTrue();
    }

    @Test
    public void apartmentNumberExistsExcludingCurrentApartmentTest() {
        apartmentRepository.save(apartment);

        boolean result = apartmentRepository.existsByBuilding_IdAndApartmentNumberIgnoreCaseAndIdNot(
                building.getId(), "101", apartment.getId());

        Assertions.assertThat(result).isFalse();
    }

}
