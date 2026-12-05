package com.csit321g5.thumbshield.lagahit.enrollremove;

import com.csit321g5.thumbshield.common.entity.Enrollment;
import com.csit321g5.thumbshield.common.entity.EnrollmentId;
import com.csit321g5.thumbshield.common.repository.EnrollmentRepository;
import com.csit321g5.thumbshield.common.service.CrudService;
import org.springframework.stereotype.Service;

@Service
public class EnrollmentCrudService extends CrudService<Enrollment, EnrollmentId> {
    public EnrollmentCrudService(EnrollmentRepository repository) {
        super(repository);
    }
}