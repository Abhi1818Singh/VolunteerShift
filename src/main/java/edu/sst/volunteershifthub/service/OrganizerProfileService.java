package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.OrganizerProfileCreateRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfilePatchRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileReplaceRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileResponse;
import edu.sst.volunteershifthub.dto.OrganizerProfilePageResponse;
import org.springframework.data.domain.*;
import edu.sst.volunteershifthub.exception.*;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static edu.sst.volunteershifthub.service.InputValidation.*;

@Service
public class OrganizerProfileService {

    private final OrganizerProfileRepository repository;

    public OrganizerProfileService(OrganizerProfileRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public OrganizerProfileResponse create(OrganizerProfileCreateRequest request) {
        if (request == null) {
            throw badRequest("Request body is required");
        }
        String name = requireNonBlank(request.organizationName(), "organizationName");
        String email = requireValidEmail(request.email());
        String mission = requireNonBlank(request.mission(), "mission");
        Set<String> causes = normalizeTags(request.causes(), "causes");

        ensureEmailAvailable(email, null);

        OrganizerProfile saved = saveProfile(new OrganizerProfile(name, email, mission, causes));
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public OrganizerProfilePageResponse findAll(int page, int size) {
        return page(repository.findAll(PageRequest.of(page,size,Sort.by("id").ascending())));
    }

    @Transactional(readOnly = true)
    public OrganizerProfileResponse findById(Long id) {
        return toResponse(getEntityOrThrow(id));
    }

    @Transactional
    public OrganizerProfileResponse replace(Long id, OrganizerProfileReplaceRequest request) {
        OrganizerProfile existing = getEntityOrThrow(id);
        if (request == null) {
            throw badRequest("Request body is required");
        }

        String name = requireNonBlank(request.organizationName(), "organizationName");
        String email = requireValidEmail(request.email());
        String mission = requireNonBlank(request.mission(), "mission");
        Set<String> causes = normalizeTags(request.causes(), "causes");

        ensureEmailAvailable(email, existing.getId());

        existing.setOrganizationName(name);
        existing.setEmail(email);
        existing.setMission(mission);
        existing.setCauses(causes);

        return toResponse(saveProfile(existing));
    }

    @Transactional
    public OrganizerProfileResponse patch(Long id, OrganizerProfilePatchRequest request) {
        OrganizerProfile existing = getEntityOrThrow(id);
        if (request == null) {
            throw badRequest("Request body is required");
        }

        if (request.organizationName() != null) {
            existing.setOrganizationName(requireNonBlank(request.organizationName(), "organizationName"));
        }
        if (request.email() != null) {
            String email = requireValidEmail(request.email());
            ensureEmailAvailable(email, existing.getId());
            existing.setEmail(email);
        }
        if (request.mission() != null) {
            existing.setMission(requireNonBlank(request.mission(), "mission"));
        }
        if (request.causes() != null) {
            existing.setCauses(normalizeTags(request.causes(), "causes"));
        }

        return toResponse(saveProfile(existing));
    }

    @Transactional(readOnly = true)
    public OrganizerProfilePageResponse searchByTag(String tag,int page,int size) {
        String normalizedTag = requireNonBlank(tag, "tag");
        return page(repository.findDistinctByTag(normalizedTag,PageRequest.of(page,size,Sort.by("id").ascending())));
    }
    private OrganizerProfilePageResponse page(Page<OrganizerProfile> p){return new OrganizerProfilePageResponse(p.getContent().stream().map(this::toResponse).toList(),p.getNumber(),p.getSize(),p.getTotalElements(),p.getTotalPages(),p.isFirst()||p.getTotalElements()==0,p.isLast()||p.getTotalElements()==0);}

    @Transactional(readOnly = true)
    public OrganizerProfile getEntityOrThrow(Long id) {
        requirePositiveId(id);
        return repository.findById(id)
                .orElseThrow(() -> new OrganizerProfileNotFoundException("OrganizerProfile not found: " + id));
    }

    private OrganizerProfile saveProfile(OrganizerProfile profile) {
        try {
            // Flush inside the transaction so a concurrent duplicate also returns 409.
            return repository.saveAndFlush(profile);
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateOrganizerProfileEmailException("Contact email is already in use");
        }
    }

    private void ensureEmailAvailable(String email, Long currentId) {
        repository.findByEmailIgnoreCase(email).ifPresent(found -> {
            if (currentId == null || !found.getId().equals(currentId)) {
                throw new DuplicateOrganizerProfileEmailException("Contact email is already in use: " + email);
            }
        });
    }

    private OrganizerProfileResponse toResponse(OrganizerProfile profile) {
        return new OrganizerProfileResponse(
                profile.getId(),
                profile.getOrganizationName(),
                profile.getEmail(),
                profile.getMission(),
                new ArrayList<>(profile.getCauses())
        );
    }
}
