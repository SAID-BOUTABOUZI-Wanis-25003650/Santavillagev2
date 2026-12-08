package fr.univamu.iut.santavillage.model.resident;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Random;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class ResidentFactoryTest {

    @ParameterizedTest
    @EnumSource(ResidentType.class)
    void createdResidentHasRequestedType(ResidentType type) {
        Resident resident = ResidentFactory.create(type, "Test", Sex.FEMALE, 3);
        assertEquals(type, ResidentType.of(resident));
        assertEquals(type.isHumanoid(), resident.isHumanoid());
    }

    @ParameterizedTest
    @EnumSource(ResidentType.class)
    void randomResidentHasRequestedType(ResidentType type) {
        ResidentFactory factory = new ResidentFactory(new Random(42));
        Resident resident = factory.createRandom(type, Sex.MALE);
        assertEquals(type, ResidentType.of(resident));
        assertEquals(Sex.MALE, resident.getSex());
    }

    @Test
    void typeIsMandatory() {
        assertThrows(NullPointerException.class, () -> ResidentFactory.create(null, "x", Sex.MALE, 1));
    }

    @Test
    void sexOpposite() {
        assertEquals(Sex.FEMALE, Sex.MALE.opposite());
        assertEquals(Sex.MALE, Sex.FEMALE.opposite());
    }
}
