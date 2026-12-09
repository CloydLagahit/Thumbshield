package com.csit321g5.thumbshield.tayo.crud;

import com.csit321g5.thumbshield.common.entity.Deck;
import com.csit321g5.thumbshield.common.repository.DeckRepository;
import com.csit321g5.thumbshield.common.service.CrudService;
import org.springframework.stereotype.Service;
@Service public class DeckService extends CrudService<Deck,Long> {
 public DeckService(DeckRepository repository){super(repository);}
}
