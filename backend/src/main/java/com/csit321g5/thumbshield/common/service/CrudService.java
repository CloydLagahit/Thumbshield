package com.csit321g5.thumbshield.common.service;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public class CrudService<T,ID> {
 protected final JpaRepository<T,ID> repository;
 public CrudService(JpaRepository<T,ID> repository){this.repository=repository;}
 public List<T> findAll(){return repository.findAll();}
 public Optional<T> findById(ID id){return repository.findById(id);}
 public T save(T value){return repository.save(value);}
 public void delete(ID id){repository.deleteById(id);}
}
