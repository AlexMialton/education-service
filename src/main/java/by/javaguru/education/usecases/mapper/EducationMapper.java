package by.javaguru.education.usecases.mapper;

import by.javaguru.education.api.dto.EducationRequestDto;
import by.javaguru.education.persistence.model.EducationRequest;
import by.javaguru.jdmik17.common.accounting.BudgetAllocationCommand;
import by.javaguru.jdmik17.common.education.EducationCreateRequestEvent;
import by.javaguru.jdmik17.common.notification.NotificationCommand;
import by.javaguru.jdmik17.common.profiler.ProfilerUpdateEducationCommand;
import by.javaguru.jdmik17.common.resources.ResourcesCheckCommand;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, builder = @Builder(disableBuilder = true))
public interface EducationMapper {

    @Mapping(target = "status", source = "status")
    EducationCreateRequestEvent toCreateEvent(EducationRequest entity);

    EducationRequest toEntity(EducationRequestDto dto);

    @Mapping(target = "type", source = "type")
    @Mapping(target = "requestId", source = "request.id")
    ResourcesCheckCommand toResourcesCommand(EducationRequest request, String type);

    @Mapping(target = "type", source = "type")
    @Mapping(target = "requestId", source = "request.id")
    NotificationCommand toNotificationCommand(EducationRequest request, String type);

    @Mapping(target = "type", source = "type")
    @Mapping(target = "requestId", source = "request.id")
    BudgetAllocationCommand toAccountingCommand(EducationRequest request, String type);

    @Mapping(target = "type", source = "type")
    @Mapping(target = "requestId", source = "request.id")
    @Mapping(target = "presentTime", source = "presentTime")
    ProfilerUpdateEducationCommand toProfilerCommand(EducationRequest request, String type, boolean presentTime);
}
