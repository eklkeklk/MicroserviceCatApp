package controllers;

import dataAccess.dto.CatDtoGateway;
import dataAccess.dto.OwnerDtoGateway;
import exceptions.CatNotFoundException;
import exceptions.OwnerNotFoundException;
import messaging.OwnerDtoMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import owners.OwnerFilter;
import services.GatewayCatService;
import services.GatewayOwnerService;

import java.sql.Date;
import java.util.List;

@RestController
@RequestMapping("/owners")
public class GatewayOwnerController {

    private final GatewayOwnerService ownerService;

    private final GatewayCatService catService;

    @Autowired
    public GatewayOwnerController(GatewayOwnerService ownerService, GatewayCatService catService) {
        this.ownerService = ownerService;
        this.catService = catService;
    }

    @PostMapping
    public OwnerDtoGateway addOwner(@Validated @RequestBody OwnerDtoMessage ownerDto) {
        return ownerService.createOwner(ownerDto);
    }

    @GetMapping("/{id}")
    public OwnerDtoGateway findOwnerById(@PathVariable(name = "id") Long id) throws OwnerNotFoundException {
        return ownerService.getOwnerById(id);
    }

    @DeleteMapping("/{id}")
    public void deleteOwner(@PathVariable Long id) {
        if (id != null) {
            ownerService.removeOwner(id);
        }
    }

    @DeleteMapping("/all")
    public void deleteAllOwners() {
        ownerService.removeAllOwners();
    }

    @PutMapping("/{id}")
    public void updateOwner(@Validated @RequestBody OwnerDtoMessage ownerDto) throws OwnerNotFoundException, CatNotFoundException {
        if (ownerDto != null) {
            ownerService.updateOwner(ownerDto);
        }
    }

    @GetMapping("/cats")
    @PreAuthorize("isAuthenticated()")
    public List<CatDtoGateway> findAllOwnersCats(Long id) {
        return catService.findAllOwnersCats(id);
    }

    @GetMapping
    public List<OwnerDtoGateway> getAllOwners(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date date,
            @RequestParam(required = false, defaultValue = "20") Integer size,
            @RequestParam(required = false, defaultValue = "0") Integer page,
            @RequestParam(required = false, defaultValue = "name,asc") String sortType) {

        OwnerFilter filter = new OwnerFilter();
        filter.setName(name);
        filter.setDateOfBirth(date);

        Sort.Direction direction = sortType.contains("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        String property = sortType.split(",")[0];

        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, property));

        return ownerService.findOwners(filter, pageable);
    }

}
