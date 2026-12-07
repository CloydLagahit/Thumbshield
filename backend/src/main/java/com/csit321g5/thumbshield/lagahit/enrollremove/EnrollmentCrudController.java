package com.csit321g5.thumbshield.lagahit.enrollremove;

import com.csit321g5.thumbshield.common.entity.Enrollment;
import com.csit321g5.thumbshield.common.entity.EnrollmentId;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentCrudController {
 private final EnrollmentCrudService service;
 public EnrollmentCrudController(EnrollmentCrudService service){this.service=service;}
 @GetMapping public List<Enrollment> all(){return service.findAll();}
 @GetMapping("/{learnerId}/{courseId}")
 public ResponseEntity<Enrollment> one(@PathVariable Long learnerId,@PathVariable Long courseId){
  return service.findById(new EnrollmentId(learnerId,courseId)).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
 }
 @PostMapping public ResponseEntity<Enrollment> create(@RequestBody Enrollment body){return ResponseEntity.status(HttpStatus.CREATED).body(service.save(body));}
 @PutMapping("/{learnerId}/{courseId}")
 public ResponseEntity<Enrollment> update(@PathVariable Long learnerId,@PathVariable Long courseId,@RequestBody Enrollment body){
  EnrollmentId id=new EnrollmentId(learnerId,courseId);
  if(service.findById(id).isEmpty())return ResponseEntity.notFound().build();
  body.setId(id); return ResponseEntity.ok(service.save(body));
 }
 @DeleteMapping("/{learnerId}/{courseId}")
 public ResponseEntity<Void> delete(@PathVariable Long learnerId,@PathVariable Long courseId){
  EnrollmentId id=new EnrollmentId(learnerId,courseId);
  if(service.findById(id).isEmpty())return ResponseEntity.notFound().build();
  service.delete(id); return ResponseEntity.noContent().build();
 }
}
