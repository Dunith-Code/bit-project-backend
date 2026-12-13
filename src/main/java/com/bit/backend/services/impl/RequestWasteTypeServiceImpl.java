package com.bit.backend.services.impl;

import com.bit.backend.dtos.RequestWasteTypeDto;
import com.bit.backend.entities.CollectionRequestEntity;
import com.bit.backend.entities.RequestWasteTypeEntity;
import com.bit.backend.entities.WasteTypeEntity;
import com.bit.backend.exceptions.AppException;
import com.bit.backend.mappers.RequestWasteTypeMapper;
import com.bit.backend.repositories.CollectionRequestRepository;
import com.bit.backend.repositories.CollectorWasteTypeRepository;
import com.bit.backend.repositories.RequestWasteTypeRepository;
import com.bit.backend.repositories.WasteTypeRepository;
import com.bit.backend.services.RequestWasteTypeServiceI;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
// rules for the waste types on a request
@Service
public class RequestWasteTypeServiceImpl implements RequestWasteTypeServiceI {

    private static final int MAX_BAGS = 1000;

    private final RequestWasteTypeRepository linkRepository;
    private final CollectionRequestRepository requestRepository;
    private final WasteTypeRepository wasteTypeRepository;
    private final RequestWasteTypeMapper linkMapper;

    public RequestWasteTypeServiceImpl(RequestWasteTypeRepository linkRepository,
                                       CollectionRequestRepository requestRepository,
                                       WasteTypeRepository wasteTypeRepository,
                                       RequestWasteTypeMapper linkMapper) {
        this.linkRepository = linkRepository;
        this.requestRepository = requestRepository;
        this.wasteTypeRepository = wasteTypeRepository;
        this.linkMapper = linkMapper;
    }

    /** Waste types of one request
     * sorted by name
     */
    @Override
    public List<RequestWasteTypeDto> getWasteTypesOfRequest(long requestId) {
        findRequest(requestId);                                // 404 if it does not exist
        return linkMapper.toDtoList(
                linkRepository.findByRequest_Id(requestId, Sort.by("wasteType.typeName")));
    }

    /** Add
     * request must be New, waste type must exist, no duplicates, bags 1 to 1000
     */
    @Override
    @Transactional
    public RequestWasteTypeDto addWasteType(long requestId, Long wasteTypeId, Integer approxBags) {
        if (wasteTypeId == null) {
            throw new AppException("Waste type is required", HttpStatus.BAD_REQUEST);
        }
        CollectionRequestEntity request = findRequest(requestId);
        requireNew(request);
        WasteTypeEntity wasteType = wasteTypeRepository.findById(wasteTypeId)
                .orElseThrow(() -> new AppException("Waste type not found", HttpStatus.NOT_FOUND));
        checkBags(approxBags);

        if (linkRepository.existsByRequest_IdAndWasteType_Id(requestId, wasteTypeId)) {
            throw new AppException("This waste type is already on the request", HttpStatus.BAD_REQUEST);
        }
        RequestWasteTypeEntity link = new RequestWasteTypeEntity();
        link.setRequest(request);
        link.setWasteType(wasteType);
        link.setApproxBags(approxBags);
        return linkMapper.toDto(linkRepository.save(link));
    }

    // Change the rough bag count of a waste type on a New request
    @Override
    @Transactional
    public RequestWasteTypeDto updateApproxBags(long requestId, long wasteTypeId, Integer approxBags) {
        requireNew(findRequest(requestId));
        checkBags(approxBags);
        RequestWasteTypeEntity link = findLink(requestId, wasteTypeId);
        link.setApproxBags(approxBags);
        return linkMapper.toDto(linkRepository.save(link));
    }

    // Remove a waste type from a New request
    @Override
    @Transactional
    public RequestWasteTypeDto removeWasteType(long requestId, long wasteTypeId) {
        requireNew(findRequest(requestId));
        RequestWasteTypeEntity link = findLink(requestId, wasteTypeId);
        RequestWasteTypeDto dto = linkMapper.toDto(link);      // copy to return
        linkRepository.delete(link);
        return dto;
    }

    // helpers

    private CollectionRequestEntity findRequest(long requestId) {
        return requestRepository.findById(requestId)
                .orElseThrow(() -> new AppException("Request not found", HttpStatus.NOT_FOUND));
    }

    private RequestWasteTypeEntity findLink(long requestId, long wasteTypeId) {
        return linkRepository.findByRequest_IdAndWasteType_Id(requestId, wasteTypeId)
                .orElseThrow(() -> new AppException("That waste type is not on the request",
                        HttpStatus.NOT_FOUND));
    }

    // Waste types are locked once the request is no longer New
    private void requireNew(CollectionRequestEntity request) {
        if (!"New".equalsIgnoreCase(request.getStatus().getName())) {
            throw new AppException("Waste types can only be changed while the request is New",
                    HttpStatus.BAD_REQUEST);
        }
    }

    /** Bags are optional,
     * if given they must be 1 to 1000
     */
    private void checkBags(Integer approxBags) {
        if (approxBags != null && (approxBags < 1 || approxBags > MAX_BAGS)) {
            throw new AppException("Number of bags must be between 1 and " + MAX_BAGS,
                    HttpStatus.BAD_REQUEST);
        }
    }


}
