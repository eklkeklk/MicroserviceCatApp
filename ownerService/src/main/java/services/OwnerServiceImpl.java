package services;

import dataAccess.dto.OwnerDto;
import dataAccess.models.Owner;
import dataAccess.repositories.OwnerRepository;
import exceptions.CatNotFoundException;
import exceptions.OwnerNotFoundException;
import mapping.Mapper;
import messaging.CatDtoMessage;
import messaging.OwnerDtoMessage;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import owners.OwnerFilter;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@EnableRabbit
public class OwnerServiceImpl implements OwnerService {

    private final OwnerRepository ownerRepository;

    private final RabbitTemplate rabbitTemplate;

    private final Mapper mapper = new Mapper();

    @Autowired
    public OwnerServiceImpl(OwnerRepository ownerRepository, RabbitTemplate rabbitTemplate) {
        this.ownerRepository = ownerRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @RabbitListener(queues = "ownerAddQueue")
    @Override
    @Transactional
    public OwnerDto createOwner(OwnerDto ownerDto) {
        Owner owner = mapper.OwnerAsDao(ownerDto);
        ownerRepository.save(owner);

        return ownerDto;
    }

    @Override
    public OwnerDto getOwnerById(Long id) throws OwnerNotFoundException {
        Optional<Owner> owner = ownerRepository.findById(id);
        if (owner.isEmpty()) {
            throw new OwnerNotFoundException("Owner not found");
        }

        return mapper.OwnerAsDto(owner.get());
    }

    @RabbitListener(queues = "ownerDeleteQueue")
    @Override
    public void removeOwner(Long id) {
        ownerRepository.deleteById(id);
    }

    @RabbitListener(queues = "deleteAllOwnersQueue")
    @Override
    public void removeAllOwners() {
        ownerRepository.deleteAll();
    }

    @Override
    public List<OwnerDto> findAllOwners() {
        List<Owner> owners = ownerRepository.findAll();
        List<OwnerDto> ownersDto = new ArrayList<>();
        for (Owner owner : owners) {
            ownersDto.add(mapper.OwnerAsDto(owner));
        }

        return ownersDto;
    }

    @RabbitListener(queues = "ownerUpdateQueue")
    @Override
    @Transactional
    public void updateOwner(OwnerDto ownerDto) throws OwnerNotFoundException, CatNotFoundException {
        Owner owner = ownerRepository.findById(ownerDto.getId())
                .orElseThrow(() -> new OwnerNotFoundException("Cat not found"));

        owner.setName(ownerDto.getName());
        owner.setDateOfBirth(ownerDto.getDateOfBirth());

        ownerRepository.save(owner);
    }

    @Override
    public List<OwnerDto> findOwners(OwnerFilter filter, Pageable pageable) {
        Specification<Owner> spec = Specification.where(null);

        if (filter.getName() != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("name"), filter.getName()));
        }

        if (filter.getDateOfBirth() != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("dateOfBirth"), filter.getDateOfBirth()));
        }

        return ownerRepository.findAll(spec, pageable)
                .stream()
                .map(mapper::OwnerAsDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<OwnerDto> findByDateOfBirth(Date date) {
        return ownerRepository.findByDateOfBirth(date).stream().map(mapper::OwnerAsDto).toList();
    }

    @RabbitListener(queues = "ownerVerificationQueue")
    public void handleVerification(
            @Payload OwnerDtoMessage request,
            @Header(AmqpHeaders.CORRELATION_ID) String correlationId,
            @Header(AmqpHeaders.REPLY_TO) String replyTo) {

        try {
            Owner owner = ownerRepository.findById(request.getId())
                    .orElseThrow(() -> new OwnerNotFoundException("Owner not found"));

            OwnerDtoMessage response = OwnerDtoMessage.builder()
                    .id(owner.getId())
                    .name(owner.getName())
                    .dateOfBirth(owner.getDateOfBirth())
                    .build();

            rabbitTemplate.convertAndSend(
                    replyTo,
                    response,
                    m -> {
                        m.getMessageProperties().setCorrelationId(correlationId);
                        return m;
                    }
            );
        } catch (Exception e) {
            rabbitTemplate.convertAndSend(
                    replyTo,
                    new OwnerDtoMessage(),
                    m -> {
                        m.getMessageProperties().setCorrelationId(correlationId);
                        m.getMessageProperties().setHeader("error", e.getMessage());
                        return m;
                    }
            );
        }
    }
}
