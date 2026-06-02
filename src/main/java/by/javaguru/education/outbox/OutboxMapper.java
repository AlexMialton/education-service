package by.javaguru.education.outbox;

import by.javaguru.education.outbox.model.Outbox;
import by.javaguru.jdmik17.common.outbox.OutboxCommand;
import java.time.Instant;
import org.mapstruct.*;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, builder = @Builder(disableBuilder = true))
public interface OutboxMapper {

    @Mapping(target = "typeTo", source = "outbox.targetServiceType")
    @Mapping(target = "typeFrom", source = "outbox.sourceServiceType")
    @Mapping(target = "createdAt", source = "createdAt")
    OutboxCommand toOutboxCommand(Outbox outbox, String typeTo, String typeFrom, Instant createdAt);
}
