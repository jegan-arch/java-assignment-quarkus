package com.fulfilment.application.monolith.warehouses.domain.ports;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;

public interface WarehouseStore {
  void create(Warehouse warehouse);
  void update(Warehouse warehouse);
  void remove(Warehouse warehouse);
  Warehouse findByBusinessUnitCode(String buCode);
  boolean exists(String businessUnitCode);
  long countByLocation(String location);
  int sumCapacityByLocation(String location);
}