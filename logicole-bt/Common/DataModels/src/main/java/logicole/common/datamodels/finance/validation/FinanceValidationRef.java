package logicole.common.datamodels.finance.validation;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class FinanceValidationRef extends ReferenceObject {
    public String name;
    public String processorName;
    public EFinanceValidationType validationType;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        FinanceValidationRef that = (FinanceValidationRef) o;
        return Objects.equals(name, that.name) && Objects.equals(processorName, that.processorName) && validationType == that.validationType;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name, processorName, validationType);
    }
}
