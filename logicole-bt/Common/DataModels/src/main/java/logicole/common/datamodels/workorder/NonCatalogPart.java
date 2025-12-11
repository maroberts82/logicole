package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import org.bson.codecs.pojo.annotations.BsonProperty;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public class NonCatalogPart {
    @BsonProperty
    public String id;
    public String partNumber;
    public String partDescription;
    public EProvidedBy providedBy;
    public String source;
    public MonetaryValue unitCost;
    public BigDecimal quantityUsed;

    public NonCatalogPart() {
        // no-arg construcor needed for serialization
    }

    public NonCatalogPart(String id,
                          String partNumber,
                          String partDescription,
                          NonCatalogPart.EProvidedBy providedBy,
                          String source,
                          MonetaryValue unitCost,
                          BigDecimal quantityUsed) {
        this.id = id;
        this.partNumber = partNumber;
        this.partDescription = partDescription;
        this.providedBy = providedBy;
        this.source = source;
        this.unitCost = unitCost;
        this.quantityUsed = quantityUsed;
    }

    public enum EProvidedBy {
        CONTRACTOR_OGA_COVERED("Contractor/OGA - Covered"),
        CONTRACTOR_OGA_NOT_COVERED("Contractor/OGA - Not Covered"),
        OTHER("Other");

        public final String displayText;

        EProvidedBy(String displayText) {
            this.displayText = displayText;
        }

        public String toString() {
            return displayText;
        }
    }

}
