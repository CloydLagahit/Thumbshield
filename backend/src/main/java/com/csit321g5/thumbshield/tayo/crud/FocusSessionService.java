package com.csit321g5.thumbshield.tayo.crud;

import com.csit321g5.thumbshield.common.entity.FocusSession;
import com.csit321g5.thumbshield.common.repository.FocusSessionRepository;
import com.csit321g5.thumbshield.common.service.CrudService;
import org.springframework.stereotype.Service;
@Service public class FocusSessionService extends CrudService<FocusSession,Long> {
 public FocusSessionService(FocusSessionRepository repository){super(repository);}
}
