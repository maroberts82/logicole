package logicole.common.datamodels.abi;

import java.io.Serializable;
import java.util.Objects;

public class ProductDocument implements Serializable {
    private static final long serialVersionUID = 1L;

    public String documentType;
    public String documentName;
    public String fileName;
    public String documentURL;

    public ProductDocument() {
    }

    public ProductDocument(ProductDocument source) {
        this.documentType = source.documentType;
        this.documentName = source.documentName;
        this.fileName = source.fileName;
        this.documentURL = source.documentURL;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProductDocument that = (ProductDocument) o;
        return Objects.equals(documentType, that.documentType) &&
                Objects.equals(documentName, that.documentName) &&
                Objects.equals(fileName, that.fileName) &&
                Objects.equals(documentURL, that.documentURL);
    }

    @Override
    public int hashCode() {
        return Objects.hash(documentType, documentName, fileName, documentURL);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(100);
        sb.append("{ ");
        sb.append("documentType='");
        sb.append(documentType);
        sb.append("', documentName='");
        sb.append(documentName);
        sb.append("', fileName='");
        sb.append(fileName);
        sb.append("', documentURL='");
        sb.append(documentURL);
        sb.append("' }");
        return sb.toString();
    }
}
