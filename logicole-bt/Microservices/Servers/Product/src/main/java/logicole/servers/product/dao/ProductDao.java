package logicole.servers.product.dao;

import logicole.common.datamodels.abi.PackagingDetail;
import logicole.common.datamodels.product.Product;
import logicole.common.servers.persistence.query.Query;
import org.bson.Document;

import java.util.*;
import javax.enterprise.context.Dependent;

@Dependent
public class ProductDao extends BaseProductDao<Product> {

    private static final int LIMIT = 250;

    public ProductDao() {
        super(Product.class, "product", true);
    }

    public Product getProduct(Document filter) {
        return findFirst(filter);
    }

    public List<Product> getProductList(Document filter) {
        return find(filter).limit(LIMIT).into(new ArrayList<>());
    }

    public Product getProductByEnterpriseProductIdentifier(String enterpriseProductIdentifier) {
        Document filter = Document.parse("{enterpriseProductIdentifier:'" + enterpriseProductIdentifier + "'}");
        return findFirst(filter);
    }

    public PackagingDetail getEnterprisePackaging(String enterpriseProductIdentifier, Integer packageQuantity) {
        Product product = this.getProductByEnterpriseProductIdentifier(enterpriseProductIdentifier);
        return getEnterprisePackagingFromProduct(product, packageQuantity);

    }

    public PackagingDetail getEnterprisePackagingFromProduct(Product product, Integer packageQuantity){
        List<PackagingDetail> packagingDetailList = product.packaging;
        return packagingDetailList.stream().min(Comparator.comparing(i -> Math.abs(i.packageQuantity - packageQuantity))).orElseThrow(() -> new NoSuchElementException("No value present"));
    }

    public Product findByEnterpriseProductIdentifier(String enterpriseProdId) {
        Query<Product> query = getQuery();
        query.criteria("enterpriseProductIdentifier").equal(enterpriseProdId);
        return query.get();
    }

}
