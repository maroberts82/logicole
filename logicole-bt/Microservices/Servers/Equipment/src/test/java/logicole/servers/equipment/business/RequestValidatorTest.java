package logicole.servers.equipment.business;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

import logicole.common.datamodels.equipment.request.*;
import logicole.common.general.exception.ValidationException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class RequestValidatorTest {
    
    @InjectMocks
    @Spy
    private RequestValidator rvSpy;
    
    private EquipmentRequest equipmentRequest;
    private RequestInformation requestInformation;
    private List<String> errors = new ArrayList<>();

    @Before
    public void setup() {
        equipmentRequest = new EquipmentRequest();
        requestInformation = new RequestInformation();
    }

    @Test
    public void validateTestNoError() throws ValidationException {

        equipmentRequest.requestInformation = requestInformation;
        doNothing().when(rvSpy).validateRequestInformation(any(RequestInformation.class), anyList());

        rvSpy.validate(equipmentRequest);
    }
    
    @Test(expected = ValidationException.class)
    public void validateTestException() throws ValidationException {
        rvSpy.validate(equipmentRequest);
    }
    
    @Test
    public void validateRequestInformationTest() {
        
        doNothing().when(rvSpy).validateEquipment(any(RequestedEquipment.class), anyList());
        doNothing().when(rvSpy).validateExtraItems(anyList(), anyList());
        doNothing().when(rvSpy).validateSuggestedSources(anyList(), anyList());
        doNothing().when(rvSpy).validateRequestTypeCode(any(RequestInformation.class), anyList());
        doNothing().when(rvSpy).validateDelivery(any(RequestInformation.class), anyList());
        doNothing().when(rvSpy).validateTraining(anyList(), anyList());
        
        rvSpy.validateRequestInformation(requestInformation, errors);
        
        assertEquals(9, errors.size());
    }
    
    @Test
    public void validateTrainingTest() {
        TrainingItem trainingItem = mock(TrainingItem.class);
        trainingItem.trainees = null;
        trainingItem.people = 0;
        List<TrainingItem> trainingItems = new ArrayList<>();
        trainingItems.add(trainingItem);
        
        rvSpy.validateTraining(trainingItems, errors);
        
        assertEquals(2, errors.size());
    }
    
    @Test
    public void validateDeliveryTestNoError() {
        requestInformation.requestedDeliveryDate = new Date();
        requestInformation.requestedDeliveryDateReason = "Reason";
        
        rvSpy.validateDelivery(requestInformation, errors);
        
        assertEquals(0, errors.size());
    }
    
    @Test
    public void validateDeliveryTestError() {
        requestInformation.requestedDeliveryDate = new Date();
        requestInformation.requestedDeliveryDateReason = null;
        
        rvSpy.validateDelivery(requestInformation, errors);
        
        assertEquals(1, errors.size());
    }
    
    @Test
    public void validateRequestTypeCodeTestNoError() {
        EquipmentRequestType requestType = mock(EquipmentRequestType.class);
        List<ReplacementItem> replacedItems = new ArrayList<>();
        ReplacementItem replacementItem = mock(ReplacementItem.class);
        replacedItems.add(replacementItem);
        requestType.code = "X";
        
        rvSpy.validateRequestTypeCode(requestInformation, errors);
        
        assertEquals(0, errors.size());
    }
    
    @Test
    public void validateRequestTypeCodeTestError() {
        EquipmentRequestType requestType = mock(EquipmentRequestType.class);
        requestType.code = "N";
        requestInformation.requestType = requestType;
        requestInformation.replacedItems = null;
        
        rvSpy.validateRequestTypeCode(requestInformation, errors);
        
        assertEquals(1, errors.size());
    }
    
    @Test
    public void validateSuggestedSourcesTestNoError() {
        List<SuggestedSource> suggestedSources = new ArrayList<>();
        SuggestedSource suggestedSource = mock(SuggestedSource.class);
        suggestedSource.sourceName = "Source Name";
        suggestedSource.primarySource = true;
        suggestedSources.add(suggestedSource);
        
        rvSpy.validateSuggestedSources(suggestedSources, errors);
        
        assertEquals(0, errors.size());
    }
    
    @Test
    public void validateSuggestedSourcesTestNoSourceName() {
        List<SuggestedSource> suggestedSources = new ArrayList<>();
        SuggestedSource suggestedSource = mock(SuggestedSource.class);
        suggestedSource.sourceName = null;
        suggestedSource.primarySource = true;
        suggestedSources.add(suggestedSource);
        
        rvSpy.validateSuggestedSources(suggestedSources, errors);
        
        assertEquals(1, errors.size());
    }
    
    @Test
    public void validateSuggestedSourcesTestNoPrimary() {
        List<SuggestedSource> suggestedSources = new ArrayList<>();
        SuggestedSource suggestedSource = mock(SuggestedSource.class);
        suggestedSource.sourceName = "Source Name";
        suggestedSource.primarySource = false;
        suggestedSources.add(suggestedSource);
        
        rvSpy.validateSuggestedSources(suggestedSources, errors);
        
        assertEquals(1, errors.size());
    }
    
    @Test
    public void validateSuggestedSourcesTestNoNameOrPrimary() {
        List<SuggestedSource> suggestedSources = new ArrayList<>();
        SuggestedSource suggestedSource = mock(SuggestedSource.class);
        suggestedSource.sourceName = null;
        suggestedSource.primarySource = false;
        suggestedSources.add(suggestedSource);
        
        rvSpy.validateSuggestedSources(suggestedSources, errors);
        
        assertEquals(2, errors.size());
    }
    
    @Test
    public void validateExtraItemsTestNoErrors() {
        List<ExtraItem> extraItems = new ArrayList<>();
        ExtraItem extraItem = mock(ExtraItem.class);
        extraItem.type = "O";
        extraItems.add(extraItem);
        
        rvSpy.validateExtraItems(extraItems, errors);
        
        assertEquals(0, errors.size());
    }
    
    @Test
    public void validateExtraItemsTestErrors() {
        List<ExtraItem> extraItems = new ArrayList<>();
        ExtraItem extraItem = mock(ExtraItem.class);
        extraItem.type = null;
        extraItems.add(extraItem);
        
        rvSpy.validateExtraItems(extraItems, errors);
        
        assertEquals(1, errors.size());
    }
    
    @Test
    public void validateEquipmentTestNoErrors() {
        RequestedEquipment requestedEquipment = mock(RequestedEquipment.class);
        requestedEquipment.manufacturer = "Manufacturer";
        requestedEquipment.unitCost = new Float(0.00);
        requestedEquipment.catalogId = "Catalog Id";
        requestedEquipment.description = "Description";
        requestedEquipment.nomenclature = "Nomenclature";
        requestedEquipment.characteristics = "Custom Characteristics";
        
        rvSpy.validateEquipment(requestedEquipment, errors);
        
        assertEquals(0, errors.size());
    }
    
    @Test
    public void validateEquipmentTestErrors() {
        RequestedEquipment requestedEquipment = mock(RequestedEquipment.class);
        requestedEquipment.manufacturer = null;
        requestedEquipment.unitCost = null;
        requestedEquipment.catalogId = null;
        requestedEquipment.description = null;
        requestedEquipment.nomenclature = null;
        requestedEquipment.mecRef = null;
        requestedEquipment.characteristics = null;
        
        rvSpy.validateEquipment(requestedEquipment, errors);
        
        assertEquals(5, errors.size());
    }
    
}
