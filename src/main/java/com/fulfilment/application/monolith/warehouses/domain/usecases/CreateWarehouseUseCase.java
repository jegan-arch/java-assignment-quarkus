package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.time.ZonedDateTime;

@ApplicationScoped
public class CreateWarehouseUseCase implements CreateWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final LocationResolver locationGateway;

  public CreateWarehouseUseCase(WarehouseStore warehouseStore, LocationResolver locationGateway) {
    this.warehouseStore = warehouseStore;
    this.locationGateway = locationGateway;
  }

  @Override
  @Transactional
  public void create(Warehouse warehouse) {
    if (warehouseStore.exists(warehouse.businessUnitCode)) {
      throw new IllegalArgumentException("Warehouse with Business Unit Code " + warehouse.businessUnitCode + " already exists.");
    }

    Location location = locationGateway.resolveByIdentifier(warehouse.location);
    if (location == null) {
        throw new IllegalArgumentException("Location " + warehouse.location + " is not valid.");
    }
    long currentWarehouseCount = warehouseStore.countByLocation(warehouse.location);
    if (currentWarehouseCount >= location.maxNumberOfWarehouses) {
      throw new IllegalArgumentException("Location " + warehouse.location + " has reached the maximum number of warehouses (" + location.maxNumberOfWarehouses + ").");
    }

    if (warehouse.stock > warehouse.capacity) {
      throw new IllegalArgumentException("Stock (" + warehouse.stock + ") cannot exceed Capacity (" + warehouse.capacity + ").");
    }

    int currentUsedCapacity = warehouseStore.sumCapacityByLocation(warehouse.location);
    if (currentUsedCapacity + warehouse.capacity > location.maxCapacity) {
      throw new IllegalArgumentException("Creating this warehouse would exceed the location's maximum capacity.");
    }

    warehouse.creationAt = ZonedDateTime.now();

    warehouseStore.create(warehouse);
  }
}