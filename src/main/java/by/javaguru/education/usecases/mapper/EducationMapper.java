package by.javaguru.education.usecases.mapper;

import by.javaguru.education.api.dto.EducationRequestDto;
import by.javaguru.education.api.dto.UpdateStatusDto;
import by.javaguru.education.persistence.model.EducationRequest;
import by.javaguru.jdmik17.common.education.EducationEvent;
import by.javaguru.jdmik17.common.saga.StatusChangeCommand;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, builder = @Builder(disableBuilder = true))
public interface EducationMapper {

    EducationRequest toEntity(EducationRequestDto dto);

    @Mapping(target = "type", source = "type")
    @Mapping(target = "requestId", source = "requestId")
    StatusChangeCommand toStatusChangeCommand(UpdateStatusDto dto, String type, Long requestId);

    @Mapping(target = "requestId", source = "request.id")
    @Mapping(target = "presentTime", source = "presentTime")
    @Mapping(target = "status", source = "status")
    EducationEvent toEducationEvent(EducationRequest request, String type, boolean presentTime, String status);
}
