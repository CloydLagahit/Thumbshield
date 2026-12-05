package com.csit321g5.thumbshield.tayo.crud;

import com.csit321g5.thumbshield.common.entity.RetrievalQuestion;
import com.csit321g5.thumbshield.common.repository.RetrievalQuestionRepository;
import com.csit321g5.thumbshield.common.service.CrudService;
import org.springframework.stereotype.Service;
@Service public class RetrievalQuestionService extends CrudService<RetrievalQuestion,Long> {
 public RetrievalQuestionService(RetrievalQuestionRepository repository){super(repository);}
}
