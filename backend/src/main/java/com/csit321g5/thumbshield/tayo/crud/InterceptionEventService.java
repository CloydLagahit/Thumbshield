package com.csit321g5.thumbshield.tayo.crud;

import com.csit321g5.thumbshield.common.entity.InterceptionEvent;
import com.csit321g5.thumbshield.common.repository.InterceptionEventRepository;
import com.csit321g5.thumbshield.common.service.CrudService;
import org.springframework.stereotype.Service;
@Service public class InterceptionEventService extends CrudService<InterceptionEvent,Long> {
 public InterceptionEventService(InterceptionEventRepository repository){super(repository);}
}
