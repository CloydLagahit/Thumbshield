package com.csit321g5.thumbshield.tayo.crud;

import com.csit321g5.thumbshield.common.entity.GestureLog;
import com.csit321g5.thumbshield.common.repository.GestureLogRepository;
import com.csit321g5.thumbshield.common.service.CrudService;
import org.springframework.stereotype.Service;
@Service public class GestureLogService extends CrudService<GestureLog,Long> {
 public GestureLogService(GestureLogRepository repository){super(repository);}
}
