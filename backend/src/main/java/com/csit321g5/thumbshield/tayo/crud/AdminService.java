package com.csit321g5.thumbshield.tayo.crud;

import com.csit321g5.thumbshield.common.entity.Admin;
import com.csit321g5.thumbshield.common.repository.AdminRepository;
import com.csit321g5.thumbshield.common.service.CrudService;
import com.csit321g5.thumbshield.common.service.PasswordService;
import org.springframework.stereotype.Service;
@Service public class AdminService extends CrudService<Admin,Long> {
 private final PasswordService passwords;
 public AdminService(AdminRepository repository, PasswordService passwords){super(repository);this.passwords=passwords;}
 /** Raw passwords sent to the CRUD route are hashed before they reach the database. */
 @Override public Admin save(Admin value){
  value.setPasswordHash(passwords.hashIfRaw(value.getPasswordHash()));
  return super.save(value);
 }
}
