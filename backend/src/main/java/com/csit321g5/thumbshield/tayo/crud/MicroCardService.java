package com.csit321g5.thumbshield.tayo.crud;

import com.csit321g5.thumbshield.common.entity.MicroCard;
import com.csit321g5.thumbshield.common.repository.MicroCardRepository;
import com.csit321g5.thumbshield.common.service.CrudService;
import org.springframework.stereotype.Service;
@Service public class MicroCardService extends CrudService<MicroCard,Long> {
 public MicroCardService(MicroCardRepository repository){super(repository);}
}
