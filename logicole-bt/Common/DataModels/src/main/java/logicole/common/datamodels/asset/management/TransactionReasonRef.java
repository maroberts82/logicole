package logicole.common.datamodels.asset.management;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class TransactionReasonRef extends ReferenceObject {
    public String reasonCode;
    public String reasonText;
    public String transactionCode;
    public boolean isReversible;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        TransactionReasonRef that = (TransactionReasonRef) o;
        return isReversible == that.isReversible && Objects.equals(reasonCode, that.reasonCode) && Objects.equals(reasonText, that.reasonText) && Objects.equals(transactionCode, that.transactionCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), reasonCode, reasonText, transactionCode, isReversible);
    }
}
