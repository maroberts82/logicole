package logicole.common.datamodels.communications.translationrequests;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

public class TranslationInput {
    public List<String> translationRecords;

    public TranslationInput() {
        this.translationRecords = new ArrayList<>();
    }

    @Override
    public String toString() {
        AtomicReference<String> records = new AtomicReference<>();
        records.set("");
        this.translationRecords.forEach(translationRecord -> {
            records.set(records.get().concat(translationRecord + System.lineSeparator()));
        });

        return records.get();
    }

    @JsonIgnore
    public String getFirstRecord() {
        if (!this.translationRecords.isEmpty()) {
            return this.translationRecords.get(0);
        } else {
            return "";
        }
    }
}
