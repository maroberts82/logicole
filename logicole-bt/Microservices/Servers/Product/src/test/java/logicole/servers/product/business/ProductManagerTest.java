package logicole.servers.product.business;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.product.Packaging;
import logicole.common.datamodels.product.SiteCatalogRecord;
import logicole.common.datamodels.product.Source;
import logicole.common.general.util.JSONUtil;
import logicole.servers.product.dao.SiteCatalogDao;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class ProductManagerTest {

    @Mock
    private SiteCatalogDao siteCatalogDao;

    @InjectMocks
    private ProductManager productManager;

    @Test
    public void getSiteCatalogByEnterpriseIdTest() throws IOException {
        List<SiteCatalogRecord> list = new ArrayList<>();
        String siteId = "1";
        String enterpriseProductId = "2";

        SiteCatalogRecord rec = new SiteCatalogRecord();
        list.add(rec);

        rec.sources = new ArrayList<>();
        rec.logSosSerial = 1;

        Source src1 = new Source();
        src1.sosSerial = 2;
        src1.packaging = new ArrayList<>();
        rec.sources.add(src1);
        Source src2 = new Source();
        src2.sosSerial = 1;
        src2.ipPackSerial = 3;
        src2.packaging = new ArrayList<>();
        Packaging p21 = new Packaging();
        p21.ipPackSerial = 4;
        src2.packaging.add(p21);
        Packaging p22 = new Packaging();
        p22.ipPackSerial = 3;
        p22.ipPackCd = "pack3";
        p22.ipPackQty = 1;
        p22.burdenedPriceAmt = new MonetaryValue(15.21);
        src2.packaging.add(p22);
        rec.sources.add(src2);


        when(siteCatalogDao.getByEnterpriseProductId(siteId, enterpriseProductId)).thenReturn(list);

        List<SiteCatalogRecord> result = productManager.getSiteCatalogByEnterpriseId(siteId, enterpriseProductId);

        verify(siteCatalogDao).getByEnterpriseProductId(siteId, enterpriseProductId);

        JSONUtil util = new JSONUtil();
        System.out.println(util.serialize(result));
    }
}
