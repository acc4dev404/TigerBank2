package ru.bmstu.importer;

import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import org.springframework.stereotype.Component;
import ru.bmstu.domain.Operation;
import ru.bmstu.domain.OperationType;
import ru.bmstu.facade.BankAccountFacade;
import ru.bmstu.facade.CategoryFacade;
import ru.bmstu.facade.OperationFacade;

import java.io.FileReader;
import java.io.FileWriter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
public class CsvDataImporter extends DataImporter {

    public CsvDataImporter(OperationFacade operationFacade,
                           BankAccountFacade bankAccountFacade,
                           CategoryFacade categoryFacade) {
        super(operationFacade, bankAccountFacade, categoryFacade);
    }

    @Override
    protected List<RawOperationData> parseFile(String filePath) throws Exception {
        List<RawOperationData> operations = new ArrayList<>();

        try (CSVReader reader = new CSVReader(new FileReader(filePath))) {
            String[] line;
            reader.readNext(); // пропускаем заголовки

            while ((line = reader.readNext()) != null) {
                operations.add(new RawOperationData(
                        OperationType.valueOf(line[1]),
                        UUID.fromString(line[2]),
                        line[3].isEmpty() ? null : UUID.fromString(line[3]),
                        new BigDecimal(line[4]),
                        LocalDate.parse(line[5]),
                        line[6]
                ));
            }
        }

        return operations;
    }

    @Override
    protected void writeToFile(List<Operation> operations, String filePath) throws Exception {
        try (CSVWriter writer = new CSVWriter(new FileWriter(filePath))) {
            writer.writeNext(new String[]{
                    "id", "type", "accountId", "categoryId",
                    "amount", "date", "description"
            });

            for (Operation op : operations) {
                writer.writeNext(new String[]{
                        op.getId().toString(),
                        op.getType().name(),
                        op.getAccountId().toString(),
                        op.getCategoryId() != null ? op.getCategoryId().toString() : "",
                        op.getAmount().toString(),
                        op.getDate().toString(),
                        op.getDescription()
                });
            }
        }
    }
}