package webClient;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import owners.OwnerFilter;

import java.util.List;

public interface OwnerWebClient {

    OwnerDtoClient findOwnerById(Long id);

    List<OwnerDtoClient> findAllOwners();

    Page<OwnerDtoClient> findOwnersWithFilter(OwnerFilter filter, Pageable pageable);

}
