package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.ZoneId;

@ApplicationScoped
public class WarehouseRepository implements WarehouseStore, PanacheRepository<DbWarehouse> {

  @Override
  public void create(Warehouse warehouse) {
    DbWarehouse entity = toEntity(warehouse);
    persist(entity);
  }

  @Override
  public void update(Warehouse warehouse) {
    DbWarehouse entity = find("businessUnitCode", warehouse.businessUnitCode).firstResult();
    if (entity != null) {
      entity.capacity = warehouse.capacity;
      entity.stock = warehouse.stock;
      entity.location = warehouse.location;
      if (warehouse.archivedAt != null) {
        entity.archivedAt = warehouse.archivedAt.toLocalDateTime();
      }
    }
  }

  @Override
  public void remove(Warehouse warehouse) {
    delete("businessUnitCode", warehouse.businessUnitCode);
  }

  @Override
  public Warehouse findByBusinessUnitCode(String buCode) {
    DbWarehouse entity = find("businessUnitCode", buCode).firstResult();
    return entity != null ? toDomain(entity) : null;
  }

  @Override
  public boolean exists(String businessUnitCode) {
    return count("businessUnitCode", businessUnitCode) > 0;
  }

  @Override
  public long countByLocation(String location) {
    return count("location", location);
  }

  @Override
  public int sumCapacityByLocation(String location) {
    return getEntityManager()
            .createQuery("SELECT coalesce(sum(w.capacity), 0) FROM DbWarehouse w WHERE w.location = :loc", Long.class)
            .setParameter("loc", location)
            .getSingleResult()
            .intValue();
  }

  private DbWarehouse toEntity(Warehouse domain) {
    DbWarehouse entity = new DbWarehouse();
    entity.businessUnitCode = domain.businessUnitCode;
    entity.location = domain.location;
    entity.capacity = domain.capacity;
    entity.stock = domain.stock;
    if (domain.creationAt != null)
      entity.createdAt = domain.creationAt.toLocalDateTime();
    if (domain.archivedAt != null)
      entity.archivedAt = domain.archivedAt.toLocalDateTime();
    return entity;
  }

  private Warehouse toDomain(DbWarehouse entity) {
    Warehouse domain = new Warehouse();
    domain.businessUnitCode = entity.businessUnitCode;
    domain.location = entity.location;
    domain.capacity = entity.capacity;
    domain.stock = entity.stock;
    if (entity.createdAt != null)
      domain.creationAt = entity.createdAt.atZone(ZoneId.systemDefault());
    if (entity.archivedAt != null)
      domain.archivedAt = entity.archivedAt.atZone(ZoneId.systemDefault());
    return domain;
  }
}