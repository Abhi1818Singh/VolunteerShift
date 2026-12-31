package edu.sst.volunteershifthub.controller;
import edu.sst.volunteershifthub.dto.*; import edu.sst.volunteershifthub.service.VolunteerShiftService;
import jakarta.validation.Valid; import jakarta.validation.constraints.*; import org.springframework.http.HttpStatus; import org.springframework.validation.annotation.Validated; import org.springframework.web.bind.annotation.*;
@RestController @Validated @RequestMapping("/api/listings")
public class VolunteerShiftController { private final VolunteerShiftService service; public VolunteerShiftController(VolunteerShiftService service){this.service=service;}
@PostMapping @ResponseStatus(HttpStatus.CREATED) public VolunteerShiftResponse create(@Valid @RequestBody VolunteerShiftCreateRequest request){return service.create(request);}
@GetMapping public VolunteerShiftPageResponse findAll(@RequestParam(defaultValue="0") @Min(0) int page,@RequestParam(defaultValue="10") @Min(1) @Max(100) int size){return service.findAll(page,size);}
@GetMapping("/{id}") public VolunteerShiftResponse findById(@PathVariable @Positive Long id){return service.findById(id);}
@PutMapping("/{id}") public VolunteerShiftResponse replace(@PathVariable @Positive Long id,@Valid @RequestBody VolunteerShiftReplaceRequest request){return service.replace(id,request);}
@PatchMapping("/{id}") public VolunteerShiftResponse patch(@PathVariable @Positive Long id,@Valid @RequestBody VolunteerShiftPatchRequest request){return service.patch(id,request);}
@GetMapping("/search") public VolunteerShiftPageResponse searchByTag(@RequestParam @NotBlank @Size(min=1,max=40) String tag,@RequestParam(defaultValue="0") @Min(0) int page,@RequestParam(defaultValue="10") @Min(1) @Max(100) int size){return service.searchByTag(tag,page,size);}
 @GetMapping("/by-owner/{ownerId}") public VolunteerShiftPageResponse findByOwnerId(@PathVariable @Positive Long ownerId,@RequestParam(defaultValue="0") @Min(0) int page,@RequestParam(defaultValue="10") @Min(1) @Max(100) int size){return service.findByOwnerId(ownerId,page,size);}
}
