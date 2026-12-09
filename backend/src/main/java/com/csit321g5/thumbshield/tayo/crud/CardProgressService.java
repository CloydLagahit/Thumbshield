package com.csit321g5.thumbshield.tayo.crud;

import com.csit321g5.thumbshield.common.entity.CardProgress;
import com.csit321g5.thumbshield.common.repository.CardProgressRepository;
import com.csit321g5.thumbshield.common.service.CrudService;
import org.springframework.stereotype.Service;
@Service public class CardProgressService extends CrudService<CardProgress,Long> {
 public CardProgressService(CardProgressRepository repository){super(repository);}
}
