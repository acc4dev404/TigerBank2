package ru.bmstu.importer;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import ru.bmstu.domain.Operation;
import ru.bmstu.domain.OperationType;
import ru.bmstu.dto.OperationDto;
import ru.bmstu.facade.BankAccountFacade;
import ru.bmstu.facade.CategoryFacade;
import ru.bmstu.facade.OperationFacade;

import java.nio.file.Path;
import java.util.List;

@Component
public class JsonDataImporter extends DataImporter {

    private final ObjectMapper objectMapper;

    public JsonDataImporter(OperationFacade operationFacade,
                            BankAccountFacade bankAccountFacade,
                            CategoryFacade categoryFacade,
                            ObjectMapper objectMapper) {
        super(operationFacade, bankAccountFacade, categoryFacade);
        this.objectMapper = objectMapper;
    }

    @Override
    protected List<RawOperationData> parseFile(String filePath) throws Exception {
        List<OperationDto> dtos = objectMapper.readValue(
                Path.of(filePath).toFile(),
                objectMapper.getTypeFactory().constructCollectionType(List.class, OperationDto.class)
        );

        return dtos.stream()
                .map(dto -> new RawOperationData(
                        dto.getType(),
                        dto.getAccountId(),
                        dto.getCategoryId(),
                        dto.getAmount(),
                        dto.getDate(),
                        dto.getDescription()
                ))
                .toList();
    }

    @Override
    protected void writeToFile(List<Operation> operations, String filePath) throws Exception {
        objectMapper.writeValue(Path.of(filePath).toFile(), operations);
    }
}