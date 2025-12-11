package logicole.servers.equipment.business;

import logicole.common.datamodels.equipment.request.EquipmentRequest;
import logicole.common.datamodels.equipment.request.RequestInformation;
import logicole.common.datamodels.equipment.request.RequestedEquipment;
import logicole.common.datamodels.equipment.request.Submitter;
import logicole.common.datamodels.equipment.workflow.WorkflowBuilder;
import logicole.common.datamodels.equipment.workflow.process.WorkflowLevelProcessing;
import logicole.common.datamodels.equipment.workflow.process.WorkflowProcessing;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.general.configuration.ConfigurationManager;


import logicole.common.general.constants.StringConstants;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.FileUtil;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import javax.mail.MessagingException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;


@RunWith(MockitoJUnitRunner.class)
public class EquipmentRequestNotificationManagerTest {
    @InjectMocks
    @Spy EquipmentRequestNotificationManager ernMgrSpy;
    
    @Mock ConfigurationManager configurationManager;
    
    @Mock EquipmentRequest ner;
    
    @Mock RequestInformation requestInformation;
    
    @Mock UserProfile userProfile;
    
    @Mock ILogger logger;
    
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }
    
    @Test
    public void getAppHostTest() {
        String appBaseUrl = "appBaseUrl";
        
        when(configurationManager.getAppBaseUrl()).thenReturn(appBaseUrl);
        
        String result = ernMgrSpy.getAppHost();
        
        assertEquals(appBaseUrl, result);
    }
    
    @Test
    public void setAppHostTest() {
        String appHost = "appHost";
        
        ernMgrSpy.setAppHost(appHost);
        
        assertEquals(appHost, ernMgrSpy.appHost);
    }
    
    @Test
    public void buildManyTest() throws MessagingException, ValidationException {
        String emailTemplate = "EmailTemplate";
        String firstName = "Bullwinkle";
        String lastName = "Moose";
        String subject = "This is the subject.";
        String userEmail = "useremail@test.com";
        
        List<String> toList = new ArrayList<>();
        toList.add(userEmail);
        userProfile.email = userEmail;
        userProfile.firstName = firstName;
        userProfile.lastName = lastName;
        Map<String, UserProfile> profileHash = new HashMap<>();
        profileHash.put(userEmail, userProfile);
    
        List<EmailMessage> results = ernMgrSpy.buildMany(emailTemplate, subject, profileHash);
        
        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals(subject, results.get(0).subject);
        assertEquals(emailTemplate, results.get(0).body);
        assertEquals(toList, results.get(0).to);
    }
    
    @Test
    public void getTemplateTest() throws ApplicationException, IOException {
        String templateName = "templateName";
        String templateString = "templateString";
        FileUtil fileUtil = mock(FileUtil.class);
        ernMgrSpy.fileUtil = fileUtil;
        when(fileUtil.getClasspathFileString(templateName)).thenReturn(templateString);
        
        String result = ernMgrSpy.getTemplate(templateName);
        
        assertEquals(templateString, result);
    }
    
    @Test(expected = ApplicationException.class)
    public void getTemplateTestIOException() throws ApplicationException, IOException {
        String templateName = "templateName";
        String templateString = "templateString";
        FileUtil fileUtil = mock(FileUtil.class);
        ernMgrSpy.fileUtil = fileUtil;
        when(fileUtil.getClasspathFileString(templateName)).thenThrow(IOException.class);
        
        String result = ernMgrSpy.getTemplate(templateName);
        
        assertEquals(templateString, result);
    }
    
    @Test
    public void getSubmitterProfileTest() {
        String email = "bullwinkle.j.moose.ctr@mail.mil";
        String firstName = "Bullwinkle";
        String lastName = "Moose";
        
        ner.requestInformation = mock(RequestInformation.class);
        ner.requestInformation.submitter = mock(Submitter.class);
        
        ner.requestInformation.submitter.email = email;
        ner.requestInformation.submitter.firstName = firstName;
        ner.requestInformation.submitter.lastName = lastName;
        
        UserProfile result = ernMgrSpy.getSubmitterProfile(ner);
        
        assertEquals(email, result.email);
        assertEquals(firstName, result.firstName);
        assertEquals(lastName, result.lastName);
    }
    
    @Test
    public void getEquipDescriptionTest() {
        String description = "Equipment Description";
        
        ner.requestInformation = mock(RequestInformation.class);
        ner.requestInformation.equipment = mock(RequestedEquipment.class);
        
        ner.requestInformation.equipment.description = description;
        
        String result = ernMgrSpy.getEquipDescription(ner);
        
        assertNotNull(result);
    }
    
    @Test
    public void getEquipDescriptionTestEmpty() {
        ner.requestInformation = mock(RequestInformation.class);
        ner.requestInformation.equipment = mock(RequestedEquipment.class);
        
        ner.requestInformation.equipment.description = "";
        
        String result = ernMgrSpy.getEquipDescription(ner);
        
        assertEquals("", result);
    }
    
    @Test
    public void getEquipDescriptionTestNull() {
        ner.requestInformation = mock(RequestInformation.class);
        ner.requestInformation.equipment = mock(RequestedEquipment.class);
        
        ner.requestInformation.equipment.description = null;
        
        String result = ernMgrSpy.getEquipDescription(ner);
        
        assertEquals("", result);
    }
    
    @Test
    public void getNomenclatureTest() {
        String nomenclature = "This is the nomenclature";
        
        ner.requestInformation = mock(RequestInformation.class);
        ner.requestInformation.equipment = mock(RequestedEquipment.class);
    
        ner.requestInformation.equipment.nomenclature = nomenclature;
    
        String result = ernMgrSpy.getNomenclature(ner);
    
        assertNotNull(result);
    }
    
    @Test
    public void getNomenclatureTestEmpty() {
        String nomenclature = "";
        
        ner.requestInformation = mock(RequestInformation.class);
        ner.requestInformation.equipment = mock(RequestedEquipment.class);
        
        ner.requestInformation.equipment.nomenclature = nomenclature;
        
        String result = ernMgrSpy.getNomenclature(ner);
        
        assertEquals("", result);
    }
    
    @Test
    public void getNomenclatureTestNull() {
        String nomenclature = null;
        
        ner.requestInformation = mock(RequestInformation.class);
        ner.requestInformation.equipment = mock(RequestedEquipment.class);
        
        ner.requestInformation.equipment.nomenclature = nomenclature;
        
        String result = ernMgrSpy.getNomenclature(ner);
        
        assertEquals("", result);
    }
    
    @Test
    public void getTotalCostTest() {
        float totalCost = 1.23f;
        String totalCostAsString = "\\$1.23";
    
        ner.totalRequisitionCost = totalCost;
        
        String result = ernMgrSpy.getTotalCost(ner);
        
        assertEquals(totalCostAsString, result);
    }
    
    @Test
    public void getTotalCostTestNull() {
        String totalCostAsString = "$0.00";
        
        ner.totalRequisitionCost = null;
        
        String result = ernMgrSpy.getTotalCost(ner);
        
        assertEquals(totalCostAsString, result);
    }
    
    @Test
    public void notifySubmitterTest() throws ApplicationException, ValidationException, MessagingException {
        String email = "email address";
        String newStatus = "newStatus";
        List<EmailMessage> messages = new ArrayList<>();
//        HashMap<String, UserProfile> submitterProfileHash = new HashMap<>();
        
        WorkflowBuilder workflowBuilder = mock(WorkflowBuilder.class);
        workflowBuilder.request = ner;
        workflowBuilder.wfProcessing = mock(WorkflowProcessing.class);
        
        doReturn(userProfile).when(ernMgrSpy).getSubmitterProfile(ner);
        doReturn(messages).when(ernMgrSpy).notifyOfStatusChange(anyMap(), any(EquipmentRequest.class), any(WorkflowProcessing.class), anyString());
        
        messages = ernMgrSpy.notifySubmitter(workflowBuilder, newStatus);
        
        assertEquals(StringConstants.OK, workflowBuilder.request.notificationStatus);
        assertEquals(0, messages.size());
    }
    
    @Test
    public void notifySubmitterTestValidationException() throws ApplicationException, ValidationException, MessagingException {
        String email = "email address";
        String newStatus = "newStatus";
        List<EmailMessage> messages = new ArrayList<>();
        
        WorkflowBuilder workflowBuilder = mock(WorkflowBuilder.class);
        workflowBuilder.request = ner;
        workflowBuilder.wfProcessing = mock(WorkflowProcessing.class);
        
        doReturn(userProfile).when(ernMgrSpy).getSubmitterProfile(ner);
        doThrow(ValidationException.class).when(ernMgrSpy).notifyOfStatusChange(anyMap(), any(EquipmentRequest.class), any(WorkflowProcessing.class), anyString());
        doNothing().when(logger).error(StringConstants.UNABLE_TO_SEND_EMAIL);
        
        messages = ernMgrSpy.notifySubmitter(workflowBuilder, newStatus);
        
        assertEquals(StringConstants.FAILED, workflowBuilder.request.notificationStatus);
        assertNull(messages);
    }
    
    @Test
    public void notifySubmitterTestMessagingException() throws ApplicationException, ValidationException, MessagingException {
        String email = "email address";
        String newStatus = "newStatus";
        List<EmailMessage> messages = new ArrayList<>();
        
        WorkflowBuilder workflowBuilder = mock(WorkflowBuilder.class);
        workflowBuilder.request = ner;
        workflowBuilder.wfProcessing = mock(WorkflowProcessing.class);
        
        doReturn(userProfile).when(ernMgrSpy).getSubmitterProfile(ner);
        doThrow(MessagingException.class).when(ernMgrSpy).notifyOfStatusChange(anyMap(), any(EquipmentRequest.class), any(WorkflowProcessing.class), anyString());
        doNothing().when(logger).error(StringConstants.UNABLE_TO_SEND_EMAIL);
        
        messages = ernMgrSpy.notifySubmitter(workflowBuilder, newStatus);
        
        assertEquals(StringConstants.FAILED, workflowBuilder.request.notificationStatus);
        assertNull(messages);
    }
    
}
