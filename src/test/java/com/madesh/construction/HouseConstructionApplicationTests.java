package com.madesh.construction;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HouseConstructionApplicationTests {
    @Test
    void applicationNameIsAvailable() {
        assertTrue(HouseConstructionApplication.class.getSimpleName().contains("HouseConstruction"));
    }
}
