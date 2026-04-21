package by.javaguru.education.usecases.mapper;

import by.javaguru.education.persistence.model.EducationRequest;
import by.javaguru.education.usecases.dto.EducationRequestDto;
import by.javaguru.education.usecases.dto.EducationResponseDto;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, builder = @Builder(disableBuilder = true))
public interface EducationMapper {

    EducationResponseDto toDto(EducationRequest request);

    EducationRequest toEntity(EducationRequestDto dto);
}
