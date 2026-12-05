package com.csit321g5.thumbshield.tayo.crud;

import com.csit321g5.thumbshield.common.entity.Course;
import com.csit321g5.thumbshield.common.repository.CourseRepository;
import com.csit321g5.thumbshield.common.service.CrudService;
import org.springframework.stereotype.Service;
@Service public class CourseService extends CrudService<Course,Long> {
 public CourseService(CourseRepository repository){super(repository);}
}
