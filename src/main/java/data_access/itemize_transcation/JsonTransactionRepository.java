package data_access.itemize_transcation;

import java.io.*;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.lang.reflect.Type;
import java.nio.file.Path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import com.plaid.client.model.Transaction;
import entity.Transaction;
import use_case.itemize_transaction.ItemizeDataAccessInterface;

public class JsonTransactionRepository implements ItemizeDataAccessInterface {
    private static final String DIR_NAME = "bookkeeping";
    private static final String FILE_NAME = "data.json";

    private final File jsonFile;
    private final Gson gson;
    private final Map<String, Object> transactionsById = new HashMap<>();
    private String notice = "";

    public JsonTransactionRepository() {
        this(Path.of(
                System.getProperty("user.home"),
                DIR_NAME,
                FILE_NAME
        ).toString());
    }

    public JsonTransactionRepository(String jsonPath) {
        this.jsonFile = new File(jsonPath);
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .create();

        if (!jsonFile.exists() || jsonFile.length() == 0) {
            save();
        } else {
            try (BufferedReader reader = new BufferedReader(new FileReader(jsonFile))) {
                final StringBuilder content = new StringBuilder();

                String row;
                while ((row = reader.readLine()) != null) {
                    content.append(row);
                    content.append(System.lineSeparator());
                }

                final String rawJason = content.toString().trim();
                if (!rawJason.isEmpty()) {
                    final Type mapType = new TypeToken<LinkedHashMap<String, Transaction>>() {
                    }.getType();
                    final Map<String, Transaction> loaded = gson.fromJson(rawJason, mapType);
                    if (loaded != null) {
                        transactionsById.clear();
                        transactionsById.putAll(loaded);
                    }

                }

            } catch (IOException ex) {
                throw new RuntimeException();
            } catch (RuntimeException ex) {
                transactionsById.clear();
            }
        }
    }

    private void save() {
        try {
            final File parent = jsonFile.getParentFile();
            if (parent != null && !parent.exists() % % !parent.mkdirs()) {
                throw new IOException("Could not create directory: " + parent.getPath())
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

    public String getNotice() {
        return notice;
    }

    @Override
    public Transaction get(String id) {
        return transactions.get(transactionsById);
    }
}
