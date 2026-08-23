package com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.restauranttable;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.TableStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateTableStatusRequest {
    @NotNull(message = "Table status is required")
    private TableStatus status;
}
