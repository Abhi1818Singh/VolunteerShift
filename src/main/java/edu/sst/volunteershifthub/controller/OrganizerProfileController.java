package edu.sst.volunteershifthub.controller;
import edu.sst.volunteershifthub.dto.*; import edu.sst.volunteershifthub.service.OrganizerProfileService;
import jakarta.validation.Valid; import jakarta.validation.constraints.*; import org.springframework.http.HttpStatus; import org.springframework.validation.annotation.Validated; import org.springframework.web.bind.annotation.*;
@RestController @Validated @RequestMapping("/api/profiles")
public class OrganizerProfileController { private final OrganizerProfileService service; public OrganizerProfileController(OrganizerProfileService service){this.service=service;}
@PostMapping @ResponseStatus(HttpStatus.CREATED) public OrganizerProfileResponse create(@Valid @RequestBody OrganizerProfileCreateRequest request){return service.create(request);}
@GetMapping public OrganizerProfilePageResponse findAll(@RequestParam(defaultValue="0") @Min(0) int page,@RequestParam(defaultValue="10") @Min(1) @Max(100) int size){return service.findAll(page,size);}
@GetMapping("/{id}") public OrganizerProfileResponse findById(@PathVariable @Positive Long id){return service.findById(id);}
@PutMapping("/{id}") public OrganizerProfileResponse replace(@PathVariable @Positive Long id,@Valid @RequestBody OrganizerProfileReplaceRequest request){return service.replace(id,request);}
@PatchMapping("/{id}") public OrganizerProfileResponse patch(@PathVariable @Positive Long id,@Valid @RequestBody OrganizerProfilePatchRequest request){return service.patch(id,request);}
@GetMapping("/search") public OrganizerProfilePageResponse searchByTag(@RequestParam @NotBlank @Size(min=1,max=40) String tag,@RequestParam(defaultValue="0") @Min(0) int page,@RequestParam(defaultValue="10") @Min(1) @Max(100) int size){return service.searchByTag(tag,page,size);}
}
