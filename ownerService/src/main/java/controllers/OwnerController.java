package controllers;

import dataAccess.dto.OwnerDto;
import exceptions.CatNotFoundException;
import exceptions.OwnerNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import owners.OwnerFilter;
import services.OwnerService;

import java.sql.Date;
import java.util.List;

@RestController
@RequestMapping("/owners")
public class OwnerController {

    private final OwnerService ownerService;

    @Autowired
    public OwnerController(OwnerService ownerService) {
        this.ownerService = ownerService;
    }

    @PostMapping
    public OwnerDto addOwner(@Validated @RequestBody OwnerDto ownerDto) {
        return ownerService.createOwner(ownerDto);
    }

    @GetMapping("/{id}")
    public OwnerDto findOwnerById(@PathVariable(name = "id") Long id) throws OwnerNotFoundException {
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
    public void updateOwner(@Validated @RequestBody OwnerDto ownerDto) throws OwnerNotFoundException, CatNotFoundException {
        if (ownerDto != null) {
            ownerService.updateOwner(ownerDto);
        }
    }

    @GetMapping
    public List<OwnerDto> getAllOwners(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date date,
            @RequestParam(required = false, defaultValue = "20") Integer size,
            @RequestParam(required = false, defaultValue = "0") Integer page,
            @PageableDefault(sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {

        OwnerFilter filter = new OwnerFilter();
        filter.setName(name);
        filter.setDateOfBirth(date);

        return ownerService.findOwners(filter, pageable);
    }

}
