package by.javaguru.education.usecases.mapper;

import by.javaguru.education.persistence.model.EducationRequest;
import by.javaguru.education.usecases.dto.EducationRequestCreateDto;
import by.javaguru.education.usecases.dto.EducationRequestResponseDto;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, builder = @Builder(disableBuilder = true))
public interface EducationRequestMapper {

    EducationRequestResponseDto toDto(EducationRequest request);

    EducationRequest toEntity(EducationRequestCreateDto dto);
}
