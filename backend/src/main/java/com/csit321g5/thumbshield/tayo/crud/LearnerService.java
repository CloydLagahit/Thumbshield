package com.csit321g5.thumbshield.tayo.crud;

import com.csit321g5.thumbshield.common.entity.Learner;
import com.csit321g5.thumbshield.common.repository.LearnerRepository;
import com.csit321g5.thumbshield.common.service.CrudService;
import com.csit321g5.thumbshield.common.service.PasswordService;
import org.springframework.stereotype.Service;
@Service public class LearnerService extends CrudService<Learner,Long> {
 private final PasswordService passwords;
 public LearnerService(LearnerRepository repository, PasswordService passwords){super(repository);this.passwords=passwords;}
 /** Raw passwords sent to the CRUD route are hashed before they reach the database. */
 @Override public Learner save(Learner value){
  value.setPasswordHash(passwords.hashIfRaw(value.getPasswordHash()));
  return super.save(value);
 }
}
