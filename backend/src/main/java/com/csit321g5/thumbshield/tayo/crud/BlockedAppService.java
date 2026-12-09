package com.csit321g5.thumbshield.tayo.crud;

import com.csit321g5.thumbshield.common.entity.BlockedApp;
import com.csit321g5.thumbshield.common.repository.BlockedAppRepository;
import com.csit321g5.thumbshield.common.service.CrudService;
import org.springframework.stereotype.Service;
@Service public class BlockedAppService extends CrudService<BlockedApp,Long> {
 public BlockedAppService(BlockedAppRepository repository){super(repository);}
}
