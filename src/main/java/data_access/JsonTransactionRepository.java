package data_access;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.List;
import java.util.ArrayList;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import com.google.gson.reflect.TypeToken;

import entity.Transaction;
import entity.BankConnection;
import use_case.itemize_transaction.ItemizeDataAccessInterface;
import use_case.generate_report.GenerateReportDataAccessInterface;
import use_case.generate_report.ReportPeriod;
import use_case.sync_transactions.SyncTransactionsDataAccessInterface;
import use_case.tag_transaction.TagTransactionDataAccessInterface;

public class JsonTransactionRepository implements ItemizeDataAccessInterface, GenerateReportDataAccessInterface,
       SyncTransactionsDataAccessInterface, TagTransactionDataAccessInterface {
    private static final String DIR_NAME = "bookkeeping";
    private static final String FILE_NAME = "data.json";

    private final File jsonFile;
    private final Gson gson;
    private final Map<String, Transaction> transactionsById = new HashMap<>();
    private String notice = "";
    private boolean corruptedFile = false;

    private static final String CONNECTION_FILE_NAME = "bank_connection.json";

    private final File bankConnectionFile;
    private BankConnection bankConnection;

    public JsonTransactionRepository() {
        this(Path.of(
                System.getProperty("user.home"),
                DIR_NAME,
                FILE_NAME
        ).toString());
    }

    public JsonTransactionRepository(String jsonPath) {
        this.jsonFile = new File(jsonPath);
        this.bankConnectionFile = new File(jsonFile.getAbsoluteFile().getParentFile(), CONNECTION_FILE_NAME);
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(LocalDate.class,
                        (JsonSerializer<LocalDate>) (src, typeOfSrc, context) -> new JsonPrimitive(src.toString()))
                .registerTypeAdapter(LocalDate.class,
                        (JsonDeserializer<LocalDate>) (json, typeOfT, context) -> LocalDate.parse(json.getAsString()))
                .create();


        if (!jsonFile.exists() || jsonFile.length() == 0) {
            writeToFile();
        } else {
            try (BufferedReader reader = new BufferedReader(new FileReader(jsonFile))) {
                final StringBuilder content = new StringBuilder();

                String row;
                while ((row = reader.readLine()) != null) {
                    content.append(row);
                    content.append(System.lineSeparator());
                }

                final String rawJson = content.toString().trim();
                if (!rawJson.isEmpty()) {
                    final Type mapType = new TypeToken<LinkedHashMap<String, Transaction>>() {
                    }.getType();
                    final Map<String, Transaction> loaded = gson.fromJson(rawJson, mapType);
                    if (loaded != null) {
                        transactionsById.clear();
                        transactionsById.putAll(loaded);
                    }
                }
            } catch (IOException | RuntimeException ex) {
                transactionsById.clear();
                setDamagedFileAside();
                notice = "Transaction data file is corrupted or unreadable";
            }
        }
        loadBankConnection();
    }

    private void writeToFile() {
        if (corruptedFile) {
            return;
        }
        try {
            final File parent = jsonFile.getParentFile();
            if (parent != null && !parent.exists() && !parent.mkdirs()) {
                throw new IOException("Could not create directory: " + parent.getPath());
            }

            final String jsonOutput = gson.toJson(transactionsById);

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(jsonFile))) {
                writer.write(jsonOutput);
                writer.newLine();
            }
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    /**
     * Renames a damaged data file to {@code data.json.damaged} so that later saves cannot overwrite it.
     * If the rename fails, saving is switched off so the damaged file is left alone.
     */
    private void setDamagedFileAside() {
        try {
            Files.move(jsonFile.toPath(),
                    jsonFile.toPath().resolveSibling(jsonFile.getName() + ".damaged"),
                    StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            corruptedFile = true;
        }
    }

    public String getNotice() {
        return notice;
    }

    @Override
    public void save(Transaction transaction) {
        Objects.requireNonNull(transaction, "Transaction can not be null");
        transactionsById.put(transaction.getId(), transaction);
        writeToFile();
    }

    @Override
    public Transaction get(String id) {
        return transactionsById.get(id);
    }

    @Override
    public List<Transaction> findByPeriod(ReportPeriod period) {
        if (period == null) {
            throw new IllegalArgumentException("Report period cannot be null");
        }

        final List<Transaction> list = new ArrayList<>();
        for (Transaction transaction : transactionsById.values()) {
            if (transaction != null && isWithInPeriod(transaction, period)) {
                list.add(transaction);
            }
        }
        return list;
    }

    private boolean isWithInPeriod(Transaction transaction, ReportPeriod period) {
        final LocalDate date = transaction.getDate();
        if (date == null) {
            return false;
        }
        return period.contains(date);
    }

    private void loadBankConnection() {
        if (!bankConnectionFile.exists() || bankConnectionFile.length() == 0) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(bankConnectionFile))) {
            bankConnection = gson.fromJson(reader, BankConnection.class);

        } catch (IOException | RuntimeException ex) {
            bankConnection = null;
            notice = "Bank connection file is corrupted or unreadable";
        }
    }

    private void writeBankConnectionToFile() {
        try {
            final File parent = bankConnectionFile.getParentFile();
            if (parent != null && !parent.exists() && !parent.mkdirs()) {
                throw new IOException("Could not create directory");
            }
            try (BufferedWriter writer = new BufferedWriter((new FileWriter(bankConnectionFile)))) {
                writer.write(gson.toJson(bankConnection));
                writer.newLine();
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    @Override
    public List<Transaction> findAll() {
        return new ArrayList<>(transactionsById.values());
    }
       
    @Override
    public BankConnection getBankConnection() {
        return bankConnection;
    }

    @Override
    public void saveBankConnection(BankConnection bankConnection) {
        Objects.requireNonNull(bankConnection, "Bank connection cannot be null");
        this.bankConnection = bankConnection;
        writeBankConnectionToFile();
    }

    @Override
    public Transaction findByPlaidTransactionId(String plaidTransactionId) {
        for (Transaction transaction : transactionsById.values()) {
            if (transaction != null && Objects.equals(transaction.getPlaidTransactionId(), plaidTransactionId)) {
                return transaction;
            }
        }
        return null;
    }

    @Override
    public void deleteByPlaidTransactionId(String plaidTransactionId) {
        final boolean removed = transactionsById.values().removeIf(transaction -> transaction != null
                        && Objects.equals(transaction.getPlaidTransactionId(), plaidTransactionId));
        if (removed) {
            writeToFile();
        }
    }
}



 
