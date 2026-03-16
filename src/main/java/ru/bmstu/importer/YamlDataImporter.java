package ru.bmstu.importer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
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
public class YamlDataImporter extends DataImporter {

    private final ObjectMapper yamlMapper;

    public YamlDataImporter(OperationFacade operationFacade,
                            BankAccountFacade bankAccountFacade,
                            CategoryFacade categoryFacade) {
        super(operationFacade, bankAccountFacade, categoryFacade);
        this.yamlMapper = new ObjectMapper(new YAMLFactory());
        this.yamlMapper.findAndRegisterModules();
    }

    @Override
    protected List<RawOperationData> parseFile(String filePath) throws Exception {
        List<OperationDto> dtos = yamlMapper.readValue(
                Path.of(filePath).toFile(),
                yamlMapper.getTypeFactory().constructCollectionType(List.class, OperationDto.class)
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
        yamlMapper.writeValue(Path.of(filePath).toFile(), operations);
    }
}