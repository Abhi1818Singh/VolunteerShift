package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.VolunteerShiftCreateRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftPatchRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftReplaceRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.entity.VolunteerShift;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import edu.sst.volunteershifthub.repository.VolunteerShiftRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static edu.sst.volunteershifthub.service.InputValidation.*;

@Service
public class VolunteerShiftService {

    private final VolunteerShiftRepository shiftRepository;
    private final OrganizerProfileRepository profileRepository;

    public VolunteerShiftService(VolunteerShiftRepository shiftRepository,
                                 OrganizerProfileRepository profileRepository) {
        this.shiftRepository = shiftRepository;
        this.profileRepository = profileRepository;
    }

    @Transactional
    public VolunteerShiftResponse create(VolunteerShiftCreateRequest request) {
        if (request == null) {
            throw badRequest("Request body is required");
        }
        String title = requireNonBlank(request.title(), "title");
        String description = requireNonBlank(request.description(), "description");
        Set<String> causeTags = normalizeTags(request.causeTags(), "causeTags");
        if (request.ownerId() == null) {
            throw badRequest("ownerId is required");
        }
        OrganizerProfile owner = findOwnerOrThrow(request.ownerId());

        VolunteerShift saved = shiftRepository.save(new VolunteerShift(title, description, causeTags, owner));
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> findAll() {
        return shiftRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public VolunteerShiftResponse findById(Long id) {
        return toResponse(findShiftOrThrow(id));
    }

    @Transactional
    public VolunteerShiftResponse replace(Long id, VolunteerShiftReplaceRequest request) {
        VolunteerShift existing = findShiftOrThrow(id);
        if (request == null) {
            throw badRequest("Request body is required");
        }

        String title = requireNonBlank(request.title(), "title");
        String description = requireNonBlank(request.description(), "description");
        Set<String> causeTags = normalizeTags(request.causeTags(), "causeTags");
        if (request.ownerId() == null) {
            throw badRequest("ownerId is required");
        }
        OrganizerProfile owner = findOwnerOrThrow(request.ownerId());

        existing.setTitle(title);
        existing.setDescription(description);
        existing.setCauseTags(causeTags);
        existing.setOwner(owner);

        return toResponse(shiftRepository.save(existing));
    }

    @Transactional
    public VolunteerShiftResponse patch(Long id, VolunteerShiftPatchRequest request) {
        VolunteerShift existing = findShiftOrThrow(id);
        if (request == null) {
            throw badRequest("Request body is required");
        }

        if (request.title() != null) {
            existing.setTitle(requireNonBlank(request.title(), "title"));
        }
        if (request.description() != null) {
            existing.setDescription(requireNonBlank(request.description(), "description"));
        }
        if (request.causeTags() != null) {
            existing.setCauseTags(normalizeTags(request.causeTags(), "causeTags"));
        }
        if (request.ownerId() != null) {
            existing.setOwner(findOwnerOrThrow(request.ownerId()));
        }

        return toResponse(shiftRepository.save(existing));
    }

    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> searchByTag(String tag) {
        String normalizedTag = requireNonBlank(tag, "tag");
        return shiftRepository.findDistinctByTag(normalizedTag).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> findByOwnerId(Long ownerId) {
        requirePositiveId(ownerId);
        if (!profileRepository.existsById(ownerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "OrganizerProfile not found: " + ownerId);
        }
        return shiftRepository.findByOwner_Id(ownerId).stream()
                .map(this::toResponse)
                .toList();
    }

    private VolunteerShift findShiftOrThrow(Long id) {
        requirePositiveId(id);
        return shiftRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "VolunteerShift not found: " + id));
    }

    private OrganizerProfile findOwnerOrThrow(Long ownerId) {
        requirePositiveId(ownerId);
        return profileRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "OrganizerProfile not found: " + ownerId));
    }

    private VolunteerShiftResponse toResponse(VolunteerShift shift) {
        return new VolunteerShiftResponse(
                shift.getId(),
                shift.getTitle(),
                shift.getDescription(),
                new ArrayList<>(shift.getCauseTags()),
                shift.getOwner().getId()
        );
    }
}
