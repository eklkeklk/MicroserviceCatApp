package services;

import org.springframework.beans.factory.annotation.Autowired;
import webClient.OwnerDtoClient;
import webClient.OwnerWebClient;
import dataAccess.dto.OwnerDtoGateway;
import exceptions.CatNotFoundException;
import exceptions.OwnerNotFoundException;
import messaging.OwnerDtoMessage;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import owners.OwnerFilter;

import java.sql.Date;
import java.util.List;

@Service
public class GatewayOwnerServiceImpl implements GatewayOwnerService {

    private final RabbitTemplate rabbitTemplate;
    private final OwnerWebClient ownerWebClient;

    @Autowired
    public GatewayOwnerServiceImpl(RabbitTemplate rabbitTemplate, OwnerWebClient ownerWebClient) {
        this.rabbitTemplate = rabbitTemplate;
        this.ownerWebClient = ownerWebClient;
    }

    @Override
    public OwnerDtoGateway createOwner(OwnerDtoMessage ownerDto) {
        OwnerDtoGateway ownerDtoGateway = new OwnerDtoGateway();
        ownerDtoGateway.setId(ownerDto.getId());
        ownerDtoGateway.setName(ownerDto.getName());
        ownerDtoGateway.setDateOfBirth(ownerDto.getDateOfBirth());

        rabbitTemplate.convertAndSend(
                "ownerAddQueue",
                ownerDto
        );
        return ownerDtoGateway;
    }

    @Override
    public OwnerDtoGateway getOwnerById(Long id) throws OwnerNotFoundException {
        OwnerDtoClient owner = ownerWebClient.findOwnerById(id);
        OwnerDtoGateway ownerDtoGateway = new OwnerDtoGateway();
        ownerDtoGateway.setId(owner.getId());
        ownerDtoGateway.setName(owner.getName());
        ownerDtoGateway.setDateOfBirth(owner.getDateOfBirth());

        return ownerDtoGateway;
    }

    @Override
    public void removeOwner(Long id) {
        rabbitTemplate.convertAndSend(
                "ownerDeleteQueue",
                id
        );
    }

    @Override
    public void removeAllOwners() {
        rabbitTemplate.convertAndSend(
                "deleteAllOwnersQueue",
                ""
        );
    }

    @Override
    public List<OwnerDtoGateway> findAllOwners() {
        List<OwnerDtoClient> ownerDtos = ownerWebClient.findAllOwners();
        return convertToGatewayDtoList(ownerDtos);
    }

    @Override
    public void addCat(Long ownerId, Long catId) throws OwnerNotFoundException {
        OwnerDtoClient owner = ownerWebClient.findOwnerById(ownerId);

        if (owner == null) {
            throw new OwnerNotFoundException("Owner not found with id: " + ownerId);
        }

        rabbitTemplate.convertAndSend(
                "ownerAddCatQueue",
                new Long[]{ownerId, catId}
        );
    }

    @Override
    public void removeCat(Long ownerId, Long catId) throws OwnerNotFoundException {
        OwnerDtoClient owner = ownerWebClient.findOwnerById(ownerId);

        if (owner == null) {
            throw new OwnerNotFoundException("Owner not found with id: " + ownerId);
        }

        rabbitTemplate.convertAndSend(
                "ownerDeleteCatQueue",
                new Long[]{ownerId, catId}
        );
    }

    @Override
    public void updateOwner(OwnerDtoMessage ownerDto) throws OwnerNotFoundException, CatNotFoundException {
        rabbitTemplate.convertAndSend(
                "ownerUpdateQueue",
                ownerDto
        );
    }

    @Override
    public List<OwnerDtoGateway> findOwners(OwnerFilter filter, Pageable pageable) {
        List<OwnerDtoClient> allOwners = ownerWebClient.findOwnersWithFilter(filter, pageable).stream().toList();
        return convertToGatewayDtoList(allOwners);
    }

    @Override
    public List<OwnerDtoGateway> findByDateOfBirth(Date date) {
        return findOwners(new OwnerFilter(date), null);
    }

    private List<OwnerDtoGateway> convertToGatewayDtoList(List<OwnerDtoClient> ownerDtos) {
        return ownerDtos.stream()
                .map(this::convertToGatewayDto)
                .toList();
    }

    private OwnerDtoGateway convertToGatewayDto(OwnerDtoClient ownerDto) {
        OwnerDtoGateway dto = new OwnerDtoGateway();
        dto.setId(ownerDto.getId());
        dto.setName(ownerDto.getName());
        dto.setDateOfBirth(ownerDto.getDateOfBirth());
        return dto;
    }
}