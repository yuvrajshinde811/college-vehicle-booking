package com.college.demo.controller;

import com.college.demo.entity.VehicleEntity;
import com.college.demo.exception.ResourceNotFoundException;
import com.college.demo.service.VehicleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(VehicleRestController.class)
class VehicleRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VehicleService vehicleService;

    @Test
    void getAllVehiclesReturnsJsonList() throws Exception {
        VehicleEntity v = new VehicleEntity();
        v.setVehicleId(1);
        v.setVehicleNumber("MH12CV1001");
        v.setVehicleModel("Tata Winger");
        v.setVehicleType("Van");
        v.setSeatingCapacity(12);
        v.setAvailabilityStatus("AVAILABLE");

        when(vehicleService.getAll()).thenReturn(List.of(v));

        mockMvc.perform(get("/api/vehicles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].vehicleNumber").value("MH12CV1001"));
    }

    @Test
    void getMissingVehicleReturns404() throws Exception {
        when(vehicleService.getById(999)).thenThrow(new ResourceNotFoundException("Vehicle not found with id 999"));

        mockMvc.perform(get("/api/vehicles/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void postInvalidVehicleReturns400ValidationError() throws Exception {
        String invalidJson = """
                {
                  "vehicleNumber": "",
                  "vehicleModel": "Bus",
                  "vehicleType": "Bus",
                  "seatingCapacity": 0,
                  "availabilityStatus": "AVAILABLE"
                }
                """;

        mockMvc.perform(post("/api/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void postValidVehicleReturns201() throws Exception {
        VehicleEntity saved = new VehicleEntity();
        saved.setVehicleId(5);
        saved.setVehicleNumber("MH12CV5555");
        saved.setVehicleModel("Innova Crysta");
        saved.setVehicleType("SUV");
        saved.setSeatingCapacity(7);
        saved.setAvailabilityStatus("AVAILABLE");

        when(vehicleService.create(any(VehicleEntity.class))).thenReturn(saved);

        String validJson = """
                {
                  "vehicleNumber": "MH12CV5555",
                  "vehicleModel": "Innova Crysta",
                  "vehicleType": "SUV",
                  "seatingCapacity": 7,
                  "availabilityStatus": "AVAILABLE"
                }
                """;

        mockMvc.perform(post("/api/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.vehicleId").value(5));
    }
}
