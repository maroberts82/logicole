package logicole.servers.equipment.business;

import static org.mockito.Mockito.*;

import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.equipment.request.*;
import logicole.common.datamodels.organization.Organization;
import logicole.common.general.constants.StringConstants;
import org.bson.types.ObjectId;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class EquipmentRequestManagerTest extends EquipmentRequestManagerBaseTest {

    @InjectMocks
    @Spy
    protected EquipmentRequestManager emm;

    @Test
    public void getDevicesTest() {
        List<Device> list = new ArrayList<>();
        when(deviceDao.findCodeAndText()).thenReturn(list);

        emm.getDevices();

        verify(deviceDao).findCodeAndText();

    }

    @Test
    public void getEquipmentRequestReasonsTest() {
        List<EquipmentRequestReason> list = new ArrayList<>();
        when(equipmentRequestReasonDao.findAll()).thenReturn(list);

        emm.getEquipmentRequestReasons();

        verify(equipmentRequestReasonDao).findAll();
    }

    @Test
    public void getEquipmentManufacturersTest() {
        List<EquipmentManufacturer> list = new ArrayList<>();
        when(equipmentManufacturerDao.findCodeAndText()).thenReturn(list);

        emm.getEquipmentManufacturers();

        verify(equipmentManufacturerDao).findCodeAndText();
    }

    @Test
    public void getEquipmentMountingTypesTest() {
        List<EquipmentMountingType> list = new ArrayList<>();
        when(equipmentMountingTypeDao.findAll()).thenReturn(list);

        emm.getEquipmentMountingTypes();

        verify(equipmentMountingTypeDao).findAll();
    }

    @Test
    public void getEquipmentOptionCategories() {
        List<EquipmentOptionCategory> list = new ArrayList<>();
        when(equipmentOptionCategoryDao.findAll()).thenReturn(list);

        emm.getEquipmentOptionCategories();

        verify(equipmentOptionCategoryDao).findAll();
    }

    @Test
    public void getEquipmentTraineeTypesTest() {
        List<EquipmentTraineeType> list = new ArrayList<>();
        when(equipmentTraineeTypeDao.findAll()).thenReturn(list);

        emm.getEquipmentTraineeTypes();

        verify(equipmentTraineeTypeDao).findAll();
    }

    @Test
    public void getTraineeLocationTypesTest() {
        List<TraineeLocationType> list = new ArrayList<>();
        when(traineeLocationTypeDao.findAll()).thenReturn(list);

        emm.getTraineeLocationTypes();

        verify(traineeLocationTypeDao).findAll();
    }

    @Test
    public void getNerCustomerTest() {
        String siteDodaac = "custId";
        Organization organization = mock(Organization.class);
        organization.nodeIdentifier = siteDodaac;

        emm.getNerCustomers(organization.nodeIdentifier);

        verify(siteNerCustomerDao).getCustomersBySiteDodaac(siteDodaac);
    }

    @Test
    public void removeAttachmentTest() {
        FileData fileData = new FileData();
        fileData.fileId = "fileId";

        List<Attachment> attachments = new ArrayList<>();

        EquipmentRequest equipmentRequest = mock(EquipmentRequest.class);
        equipmentRequest.setId("1234");
        equipmentRequest.attachments = attachments;

        when(emm.getEquipmentRequest(equipmentRequest.getId())).thenReturn(equipmentRequest);

        emm.removeAttachment(equipmentRequest.getId(), fileData.id);

        Assert.assertEquals(0, equipmentRequest.attachments.size());
    }

    @Test
    public void saveRequestTest() {
        EquipmentRequestManager mgr = spy(emm);
        EquipmentRequest request = new EquipmentRequest();
        doReturn("FullName").when(mgr).getFullName();

        doNothing().when(mgr).generateRequestSequenceNumber(any(EquipmentRequest.class));

        mgr.saveRequest(request);

        verify(mgr).generateRequestSequenceNumber(any(EquipmentRequest.class));
        verify(equipmentRequestDao).insert(request);
    }

    @Test
    public void saveRequestExtraItemsTest() {
        EquipmentRequestManager mgr = spy(emm);
        EquipmentRequest req = new EquipmentRequest();
        String id = ObjectId.get().toHexString();

        req.setId(id);
        req.notificationStatus = StringConstants.OK;

        EquipmentRequest reqIn = mock(EquipmentRequest.class);
        RequestInformation riIn = mock(RequestInformation.class);
        reqIn.requestInformation = riIn;
        EquipmentRequest equipmentRequest = mock(EquipmentRequest.class);
        RequestInformation requestInformation = new RequestInformation();
        equipmentRequest.requestInformation = requestInformation;
        req.requestInformation = requestInformation;
        when(equipmentRequestDao.findById(id)).thenReturn(equipmentRequest);

        doNothing().when(mgr).setCommonRequestData(any(EquipmentRequest.class), any(EquipmentRequest.class), anyString());

        mgr.saveRequestExtraItems(req);

        verify(equipmentRequestDao).findById(id);
        verify(mgr).setCommonRequestData(any(EquipmentRequest.class), any(EquipmentRequest.class), anyString());
        verify(equipmentRequestDao).update(equipmentRequest);
    }

    @Test
    public void saveRequestInfoTest() {
        EquipmentRequestManager mgr = spy(emm);
        EquipmentRequest request = new EquipmentRequest();
        String id = ObjectId.get().toHexString();

        request.setId(id);
        request.notificationStatus = StringConstants.OK;

        EquipmentRequest reqIn = mock(EquipmentRequest.class);
        RequestInformation riIn = mock(RequestInformation.class);
        reqIn.requestInformation = riIn;

        EquipmentRequest equipmentRequest = mock(EquipmentRequest.class);
        when(equipmentRequestDao.findById(id)).thenReturn(equipmentRequest);
        RequestInformation requestInformation = new RequestInformation();
        equipmentRequest.requestInformation = requestInformation;
        request.requestInformation = requestInformation;

        doNothing().when(mgr).setCommonRequestData(any(EquipmentRequest.class), any(EquipmentRequest.class), anyString());

        mgr.saveRequestInfo(request);

        verify(mgr).setCommonRequestData(any(EquipmentRequest.class), any(EquipmentRequest.class), anyString());
        verify(equipmentRequestDao).update(equipmentRequest);
    }

    @Test
    public void saveRequestSourceOfSupplyTest() {
        EquipmentRequestManager mgr = spy(emm);
        EquipmentRequest req = new EquipmentRequest();
        String id = ObjectId.get().toHexString();

        req.setId(id);
        req.notificationStatus = StringConstants.OK;

        EquipmentRequest reqIn = mock(EquipmentRequest.class);
        RequestInformation riIn = mock(RequestInformation.class);
        reqIn.requestInformation = riIn;

        EquipmentRequest equipmentRequest = mock(EquipmentRequest.class);
        RequestInformation requestInformation = new RequestInformation();
        equipmentRequest.requestInformation = requestInformation;
        req.requestInformation = requestInformation;
        when(equipmentRequestDao.findById(id)).thenReturn(equipmentRequest);

        doNothing().when(mgr).setCommonRequestData(any(EquipmentRequest.class), any(EquipmentRequest.class), anyString());

        mgr.saveRequestSourceOfSupply(req);

        verify(equipmentRequestDao).findById(id);
        verify(mgr).setCommonRequestData(any(EquipmentRequest.class), any(EquipmentRequest.class), anyString());
        verify(equipmentRequestDao).update(equipmentRequest);
    }

    @Test
    public void saveRequestTrainingTest() {
        EquipmentRequestManager mgr = spy(emm);
        EquipmentRequest req = new EquipmentRequest();
        String id = ObjectId.get().toHexString();

        req.setId(id);
        req.notificationStatus = StringConstants.OK;

        EquipmentRequest reqIn = mock(EquipmentRequest.class);
        RequestInformation riIn = mock(RequestInformation.class);
        reqIn.requestInformation = riIn;

        EquipmentRequest equipmentRequest = mock(EquipmentRequest.class);
        RequestInformation requestInformation = new RequestInformation();
        equipmentRequest.requestInformation = requestInformation;
        req.requestInformation = requestInformation;
        when(equipmentRequestDao.findById(id)).thenReturn(equipmentRequest);

        doNothing().when(mgr).setCommonRequestData(any(EquipmentRequest.class), any(EquipmentRequest.class), anyString());

        mgr.saveRequestTraining(req);

        verify(equipmentRequestDao).findById(id);
        verify(mgr).setCommonRequestData(any(EquipmentRequest.class), any(EquipmentRequest.class), anyString());
        verify(equipmentRequestDao).update(equipmentRequest);
    }

    @Test
    public void saveSafetyTest() {
        EquipmentRequestManager mgr = spy(emm);
        EquipmentRequest request = new EquipmentRequest();
        String id = ObjectId.get().toHexString();
        request.setId(id);

        EquipmentRequest equipmentRequest = mock(EquipmentRequest.class);
        when(equipmentRequestDao.findById(id)).thenReturn(equipmentRequest);
        doNothing().when(mgr).setCommonRequestData(any(EquipmentRequest.class), any(EquipmentRequest.class), anyString());

        mgr.saveSafety(request);


        verify(mgr).setCommonRequestData(any(EquipmentRequest.class), any(EquipmentRequest.class), anyString());
        verify(equipmentRequestDao).update(equipmentRequest);

    }


    @Test
    public void saveTechnologyTest() {
        EquipmentRequestManager mgr = spy(emm);
        EquipmentRequest request = new EquipmentRequest();
        String id = ObjectId.get().toHexString();

        request.setId(id);

        EquipmentRequest equipmentRequest = mock(EquipmentRequest.class);
        when(equipmentRequestDao.findById(id)).thenReturn(equipmentRequest);
        doNothing().when(mgr).setCommonRequestData(any(EquipmentRequest.class), any(EquipmentRequest.class), anyString());

        mgr.saveRequestTechnology(request);

        verify(mgr).setCommonRequestData(any(EquipmentRequest.class), any(EquipmentRequest.class), anyString());
        verify(equipmentRequestDao).update(equipmentRequest);
    }


    @Test
    public void getEquipmentRequestTypesTest() {
        List<EquipmentRequestType> values = new ArrayList<>();
        when(equipmentRequestTypeDao.findAll()).thenReturn(values);

        emm.getEquipmentRequestTypes();

        verify(equipmentRequestTypeDao).findAll();
    }

    @Test
    public void getCriticalCodesArmyTest() {
        List<RequestCriticality> doList = new ArrayList<>();
        String serviceAgencyCode = "DA";

        emm.getCriticalCodes(serviceAgencyCode);

        verify(criticalCodeDao).findByServiceAgencyCode(serviceAgencyCode);
    }

    @Test
    public void saveFacilitiesTest() {
        EquipmentRequestManager mgr = spy(emm);
        EquipmentRequest request = new EquipmentRequest();
        String id = ObjectId.get().toHexString();

        request.setId(id);

        EquipmentRequest equipmentRequest = mock(EquipmentRequest.class);
        when(equipmentRequestDao.findById(id)).thenReturn(equipmentRequest);
        doNothing().when(mgr).setCommonRequestData(any(EquipmentRequest.class), any(EquipmentRequest.class), anyString());

        mgr.saveFacilities(request);

        verify(mgr).setCommonRequestData(any(EquipmentRequest.class), any(EquipmentRequest.class), anyString());
        verify(equipmentRequestDao).update(equipmentRequest);
    }

    @Test
    public void getLiteratureTypesTest() {
        List<LiteratureType> doList = new ArrayList<>();
        when(literatureTypeDao.findAll()).thenReturn(doList);

        emm.getLiteratureTypes();

        verify(literatureTypeDao).findAll();
    }
}
