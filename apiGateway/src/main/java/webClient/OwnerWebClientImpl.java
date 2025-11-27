package webClient;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import owners.OwnerFilter;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class OwnerWebClientImpl implements OwnerWebClient {

    private final WebClient ownerClient;

    @Autowired
    public OwnerWebClientImpl(@Qualifier("ownerWebClient") WebClient ownerClient) {
        this.ownerClient = ownerClient;
    }

    @Override
    public OwnerDtoClient findOwnerById(Long id) {
        return ownerClient
                .get()
                .uri("/owners/%d".formatted(id))
                .retrieve()
                .bodyToMono(OwnerDtoClient.class)
                .block();
    }

    @Override
    public List<OwnerDtoClient> findAllOwners() {
        return ownerClient
                .get()
                .uri("/owners")
                .retrieve()
                .bodyToFlux(OwnerDtoClient.class)
                .collectList()
                .block();
    }

    @Override
    public Page<OwnerDtoClient> findOwnersWithFilter(OwnerFilter filter, Pageable pageable) {
        return ownerClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/owners")
                        .queryParamIfPresent("name", Optional.ofNullable(filter.getName()))
                        .queryParamIfPresent("dateOfBirth", Optional.ofNullable(filter.getDateOfBirth()))
                        .queryParam("page", pageable.getPageNumber())
                        .queryParam("size", pageable.getPageSize())
                        .queryParam("sort", formatSort(pageable.getSort()))
                        .build())
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<PageImpl<OwnerDtoClient>>() {})
                .block();
    }

    private String formatSort(Sort sort) {
        return sort.stream()
                .map(order -> order.getProperty() + "," + order.getDirection())
                .collect(Collectors.joining(","));
    }

}
