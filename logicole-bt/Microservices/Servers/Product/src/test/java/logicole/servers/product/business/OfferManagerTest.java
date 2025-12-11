package logicole.servers.product.business;

import static org.junit.Assert.*;

import logicole.common.datamodels.product.Offer;
import logicole.common.general.util.ObjectMapper;
import logicole.servers.product.dao.OfferDao;
import logicole.servers.product.datamodel.EpiAggResult;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

@RunWith(MockitoJUnitRunner.class)
public class OfferManagerTest {

    @Mock
    private OfferDao offerDao;

    private ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks
    private OfferManager offerManager;

    @Test
    public void removeDuplicatesTest() {

    }

    @Test
    public void objectMapperTest() {
        Document doc = Document.parse(
                " {\"_id\" : {" +
                "   \"epi\" : \"10002143480\"" +
                "   \"orgId\" : \"W33DME\"" +
                "   \"custId\" : \"YMEPHC\"" +
                "   \"packageUnit\" : \"SZ\"" +
                "   \"packageQuantity\" : 1" +
                "   \"sellerType\" : \"LOG\" }" +
                " \"docCount\" : 3 } }"
                );

        List<Document> docs = new ArrayList<>();
        docs.add(doc);
        List<EpiAggResult> aggResults = objectMapper.getList(EpiAggResult[].class, docs);
        assertEquals("10002143480", aggResults.get(0)._id.epi);
    }

    @Test
    public void getIdsToDeleteTest() {

        List<Offer> offers = new ArrayList<>();
        Offer o1 = new Offer();
        ObjectId id1 = new ObjectId();
        o1.setId(id1.toHexString());
        o1.isEhrCatalogItem = false;

        Offer o2 = new Offer();
        ObjectId id2 = new ObjectId();
        o2.setId(id2.toHexString());
        o2.isEhrCatalogItem = true;

        Offer o3 = new Offer();
        ObjectId id3 = new ObjectId();
        o3.setId(id3.toHexString());
        o3.isEhrCatalogItem = true;

        offers.add(o1);
        offers.add(o2);
        offers.add(o3);

        Collection<? extends ObjectId> result = offerManager.getIdsToDelete(offers);

        assertNotNull(result);
        assertEquals(2, result.size());
        Iterator<? extends ObjectId> iter = result.iterator();
        assertEquals(id1, iter.next());
        assertEquals(id3, iter.next());

    }
}
