package com.csit321g5.thumbshield.tayo.crud;

import com.csit321g5.thumbshield.common.entity.Educator;
import com.csit321g5.thumbshield.common.repository.EducatorRepository;
import com.csit321g5.thumbshield.common.service.CrudService;
import com.csit321g5.thumbshield.common.service.PasswordService;
import org.springframework.stereotype.Service;
@Service public class EducatorService extends CrudService<Educator,Long> {
 private final PasswordService passwords;
 public EducatorService(EducatorRepository repository, PasswordService passwords){super(repository);this.passwords=passwords;}
 /** Raw passwords sent to the CRUD route are hashed before they reach the database. */
 @Override public Educator save(Educator value){
  value.setPasswordHash(passwords.hashIfRaw(value.getPasswordHash()));
  return super.save(value);
 }
}
