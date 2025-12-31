package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class ReplaceWarehouseUseCase implements ReplaceWarehouseOperation {

  private final WarehouseStore warehouseStore;

  public ReplaceWarehouseUseCase(WarehouseStore warehouseStore) {
    this.warehouseStore = warehouseStore;
  }

  @Override
  @Transactional
  public void replace(Warehouse newWarehouse) {
    Warehouse oldWarehouse = warehouseStore.findByBusinessUnitCode(newWarehouse.businessUnitCode);
    if (oldWarehouse == null) {
      throw new IllegalArgumentException("Cannot replace: Warehouse " + newWarehouse.businessUnitCode + " does not exist.");
    }

    if (newWarehouse.capacity < oldWarehouse.stock) {
      throw new IllegalArgumentException("New capacity (" + newWarehouse.capacity + ") is insufficient for existing stock (" + oldWarehouse.stock + ").");
    }

    if (!newWarehouse.stock.equals(oldWarehouse.stock)) {
      throw new IllegalArgumentException("New stock must match the existing stock during replacement.");
    }

    newWarehouse.creationAt = oldWarehouse.creationAt;

    warehouseStore.update(newWarehouse);
  }
}