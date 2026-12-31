package edu.sst.volunteershifthub.dto;
import java.util.List;
public record VolunteerShiftPageResponse(List<VolunteerShiftResponse> content, int page, int size, long totalElements, int totalPages, boolean first, boolean last) { }
