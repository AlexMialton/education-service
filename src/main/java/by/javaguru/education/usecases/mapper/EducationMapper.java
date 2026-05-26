package by.javaguru.education.usecases.mapper;

import by.javaguru.education.api.dto.EducationRequestDto;
import by.javaguru.education.persistence.model.EducationRequest;
import by.javaguru.jdmik17.common.education.EducationRequestCreatedEvent;
import by.javaguru.jdmik17.common.profiler.EducationRequestSuccessfulEvent;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, builder = @Builder(disableBuilder = true))
public interface EducationMapper {

    @Mapping(target = "status", source = "status")
    @Mapping(target = "type", source = "type")
    EducationRequestCreatedEvent toEducationRequestCreatedEvent(EducationRequest entity, String type, String status);

    EducationRequest toEntity(EducationRequestDto dto);

    @Mapping(target = "type", source = "type")
    @Mapping(target = "requestId", source = "request.id")
    @Mapping(target = "presentTime", source = "presentTime")
    EducationRequestSuccessfulEvent toEducationRequestSuccessfulEvent(
            EducationRequest request, String type, boolean presentTime);
}
