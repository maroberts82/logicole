package logicole.servers.realproperty.business;

import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.notification.ENotificationType;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.realproperty.Installation;
import logicole.common.datamodels.realproperty.InstallationEmailWrapper;
import logicole.common.datamodels.realproperty.Site;
import logicole.common.datamodels.realproperty.SiteEmailWrapper;
import logicole.common.datamodels.realproperty.lookupdata.installation.EpaRegionRef;
import logicole.common.datamodels.realproperty.lookupdata.installation.InstallationOperationalStatusRef;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.FileUtil;
import logicole.common.servers.business.RequestData;
import logicole.common.servers.rest.MicroserviceRequestUtil;
import logicole.servers.realproperty.dao.InstallationDao;
import logicole.servers.realproperty.dao.SiteDao;
import org.bson.types.ObjectId;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class InstallationManagerTest {

    private static final String EPA_REGION_CODE = "3";
    private static final String OPERATIONAL_STATUS_ID = ObjectId.get().toHexString();
    private static final String INSTALLATION_ID = ObjectId.get().toHexString();
    private static final String SITE_ID = ObjectId.get().toHexString();
    private static final String RPSUID = ObjectId.get().toHexString();
    private static final String OPERATIONAL_STATUS_REF_ID = ObjectId.get().toHexString();
    private static final String OPERATIONAL_STATUS_REF_CODE = "OpRefCode";
    private static final String OPERATIONAL_STATUS_REF_DEFINITION = "OpRefDefinition";
    private static final String EPA_REGION_REF_ID = ObjectId.get().toHexString();
    private static final String EPA_REGION_REF_CODE = "EpaRefCode";
    private static final String EPA_REGION_REF_DESCRIPTION = "EpaRefDescription";

    private static String currentUserPkiDn = "currentUserPkiDn";
    private static String currentUserId = "59723d10c657cd24542a5b5b";
    private static String currentUserCurrentOrgId = "currentOrgId";
    private static String currentUserFullName = "Test, User";

    @InjectMocks
    @Spy
    private InstallationManager installationManager;
    @Mock
    private InstallationDao installationDao;
    @Mock
    private SiteDao siteDao;
    @Mock
    private Installation installation;
    @Mock
    private Site site;
    @Mock
    private FacilityManager facilityManager;
    @Mock
    private FileUtil fileUtil;
    @Mock
    private RequestData requestData;
    @Mock
    private MicroserviceRequestUtil microserviceRequestUtil;

    private List<Installation> installationList = new ArrayList<>();
    private List<Site> siteList = new ArrayList<>();

    @Before
    public void setUp() throws Exception {
        installation = new Installation();
        installation.setId(INSTALLATION_ID);
        site = new Site();
        site.setId(SITE_ID);

        installationList.add(installation);
        siteList.add(site);
    }

    @After
    public void tearDown() throws Exception {

    }

    @Test
    public void getInstallationByIdTest() {
        when(installationDao.findById(any(String.class))).thenReturn(installation);
        Installation inst = installationManager.getInstallationById("1");
        assertEquals(inst.getId(), installation.getId());
    }

    @Test
    public void getAllInstallationsTest() {
        getCurrentUser();
        when(installationDao.findAll()).thenReturn(installationList);
        List<Installation> installations = installationManager.getAllInstallations();
        assertEquals(installations.get(0).getId(), installationList.get(0).getId());
    }

    @Test
    public void getActiveInstallationsTest() {
        when(installationDao.getActiveInstallations()).thenReturn(installationList);
        List<Installation> installations = installationManager.getActiveInstallations();
        assertEquals(installations.get(0).getId(), installationList.get(0).getId());
    }

    @Test
    public void getAllInstallationsByCodesTest() {
        List<String> codes = new ArrayList<>();
        codes.add("1");
        when(installationDao.getInstallationsByCodes(codes)).thenReturn(installationList);
        List<Installation> installations = installationManager.getAllInstallationsByCodes(codes);
        assertEquals(installations.get(0).getId(), installationList.get(0).getId());
    }

    @Test
    public void getInstallationsByOperationalStatusTest() {
        when(installationDao.getInstallationsByOperationalStatus(OPERATIONAL_STATUS_ID)).thenReturn(installationList);
        List<Installation> installations = installationManager.getInstallationsByOperationalStatus(OPERATIONAL_STATUS_ID);
        verify(installationDao, times(1)).getInstallationsByOperationalStatus(any(String.class));
        verify(installationManager, times(1)).getInstallationsByOperationalStatus(any(String.class));
    }

    @Test
    public void updateInstallationOperationalStatusRefTest() {
        installation.operationalStatusRef = new InstallationOperationalStatusRef();
        installation.operationalStatusRef.id = OPERATIONAL_STATUS_REF_ID;
        installation.operationalStatusRef.code = OPERATIONAL_STATUS_REF_CODE;
        installation.operationalStatusRef.definition = OPERATIONAL_STATUS_REF_DEFINITION;
        when(installationDao.findById(INSTALLATION_ID)).thenReturn(installation);
        when(installationDao.update(installation)).thenReturn(installation);
        Installation installationUpdate = installationManager.updateInstallationOperationalStatusRef(installation);
        verify(installationDao, times(1)).findById(any(String.class));
        verify(installationDao, times(1)).update(installation);
        assertEquals(installation.operationalStatusRef.id, OPERATIONAL_STATUS_REF_ID);
        assertEquals(installation.operationalStatusRef.code, OPERATIONAL_STATUS_REF_CODE);
        assertEquals(installation.operationalStatusRef.definition, OPERATIONAL_STATUS_REF_DEFINITION);
    }

    @Test
    public void getSiteByIdTest() {
        when(siteDao.findById(any(String.class))).thenReturn(site);
        Site s = installationManager.getSiteById("1");
        assertEquals(s.getId(), site.getId());
    }

    @Test
    public void getSiteByUidTest() {
        when(siteDao.getSiteByUID(RPSUID)).thenReturn(site);
        Site s = installationManager.getSiteByUid(RPSUID);
        assertEquals(s.getId(), site.getId());
    }

    @Test
    public void getAllSitesTest() {
        when(siteDao.findAll()).thenReturn(siteList);
        List<Site> sites = installationManager.getAllSites();
        assertEquals(sites.get(0).getId(), siteList.get(0).getId());
    }

    @Test
    public void getAllSitesByUidsTest() {
        List<String> uids = new ArrayList<>();
        when(siteDao.getSitesByUids(uids)).thenReturn(siteList);
        List<Site> sites = installationManager.getAllSitesByUids(uids);
        assertEquals(sites.get(0).getId(), siteList.get(0).getId());
    }

    @Test
    public void getActiveSitesByUidsTest() {
        List<String> uids = new ArrayList<>();
        when(siteDao.getActiveSitesByUids(uids)).thenReturn(siteList);
        List<Site> sites = installationManager.getActiveSitesByUids(uids);
        assertEquals(sites.get(0).getId(), siteList.get(0).getId());
    }

    @Test
    public void createSiteTest() {
        Site site = new Site();

        installationManager.createSite(site);

        verify(siteDao).insert(site);
    }

    @Test
    public void updateSiteTest() {
        Site site = new Site();

        installationManager.updateSite(site);

        verify(siteDao).update(site);
    }

    @Test
    public void setSiteActiveInactiveTest() throws ApplicationException {
        String SITE_ID = "1";
        when(siteDao.findById(SITE_ID)).thenReturn(site);
        when(siteDao.update(site)).thenReturn(site);
        Integer count = 0;
        String rpsuid = "2";
        site.rpsuid = rpsuid;
        when(facilityManager.activeFacilityCountBySiteId(rpsuid)).thenReturn(count);

        Site resultA = installationManager.setSiteActive(SITE_ID);
        Site resultI = installationManager.setSiteInactive(SITE_ID);
        verify(facilityManager, times(1)).activeFacilityCountBySiteId(rpsuid);
        verify(siteDao, times(2)).findById(SITE_ID);
        verify(siteDao, times(2)).update(site);
    }

    @Test(expected = ApplicationException.class)
    public void setSiteInactiveFailTest() throws ApplicationException {
        String SITE_ID = "1";
        when(siteDao.findById(SITE_ID)).thenReturn(site);
        Integer count = 1;
        String rpsuid = "2";
        site.rpsuid = rpsuid;
        when(facilityManager.activeFacilityCountBySiteId(rpsuid)).thenReturn(count);

        installationManager.setSiteInactive(SITE_ID);
    }

    @Test
    public void deleteSiteTest() {
        String id = "id";
        doNothing().when(siteDao).deleteById(id);
        boolean isDeleted = installationManager.deleteSite(id);

        verify(siteDao).deleteById(id);
        assertEquals(isDeleted, true);
    }

    @Test
    public void getSitesByEpaRegionTest() {
        when(siteDao.getSitesByEpaRegion(EPA_REGION_CODE)).thenReturn(siteList);
        List<Site> sites = installationManager.getSitesByEpaRegion(EPA_REGION_CODE);
        verify(siteDao, times(1)).getSitesByEpaRegion(any(String.class));
        verify(installationManager, times(1)).getSitesByEpaRegion(any(String.class));
    }

    @Test
    public void updateSiteEpaRegionRefTest() {
        site.epaRegionRef = new EpaRegionRef();
        site.epaRegionRef.id = EPA_REGION_REF_ID;
        site.epaRegionRef.code = EPA_REGION_REF_CODE;
        site.epaRegionRef.description = EPA_REGION_REF_DESCRIPTION;
        when(siteDao.findById(SITE_ID)).thenReturn(site);
        when(siteDao.update(site)).thenReturn(site);
        Site siteUpdate = installationManager.updateSiteEpaRegionRef(site);
        verify(siteDao, times(1)).findById(any(String.class));
        verify(siteDao, times(1)).update(site);
        assertEquals(siteUpdate.epaRegionRef.id, EPA_REGION_REF_ID);
        assertEquals(siteUpdate.epaRegionRef.code, EPA_REGION_REF_CODE);
        assertEquals(siteUpdate.epaRegionRef.description, EPA_REGION_REF_DESCRIPTION);
    }

    @Test
    public void createInstallationTest() {
        Installation installation = new Installation();

        installationManager.createInstallation(installation);

        verify(installationDao).insert(installation);
    }

    @Test
    public void updateInstallationTest() {
        Installation installation = new Installation();

        installationManager.updateInstallation(installation);

        verify(installationDao).update(installation);
    }

    @Test
    public void deleteInstallationTest() {
        String id = "id";

        when(installationDao.findById(id)).thenReturn(installation);
        installationManager.deleteInstallation(id);

        verify(installationDao).deleteById(id);
    }

    @Test
    public void setInstallationInActiveTest() {
        String id = "id";

        when(installationDao.findById(id)).thenReturn(installation);
        when(installationDao.update(installation)).thenReturn(installation);
        installationManager.setInstallationInActive(id);

        verify(installationDao).update(installation);
        assertEquals(installation.isRecordActive, false);
    }

    @Test
    public void setInstallationActiveTest() {
        String id = "id";

        when(installationDao.findById(id)).thenReturn(installation);
        when(installationDao.update(installation)).thenReturn(installation);
        installationManager.setInstallationActive(id);

        verify(installationDao).update(installation);
        assertEquals(installation.isRecordActive, true);
    }

    @Test
    public void getEmailNotificationTest() throws ApplicationException, IOException {
        getCurrentUser();
        runNotificationTest(ENotificationType.INSTALLATION_CREATE);
        runNotificationTest(ENotificationType.INSTALLATION_DELETE);
        runNotificationTest(ENotificationType.INSTALLATION_SET_INACTIVE);
        runNotificationTest(ENotificationType.INSTALLATION_SET_ACTIVE);
    }

    @Test
    public void getEmailNotificationWithCurrentUserTest() throws ApplicationException, IOException {
        getCurrentUser();
        runNotificationTest(ENotificationType.INSTALLATION_CREATE);
    }

    @Test(expected = ApplicationException.class)
    public void getEmailNotificationExceptionTest() throws ApplicationException {
        InstallationEmailWrapper installationEmailWrapper = new InstallationEmailWrapper();
        installationEmailWrapper.notificationType = ENotificationType.INSTALLATION_CREATE;
        installationEmailWrapper.installation = null;
        installationEmailWrapper.name = "name";
        installationManager.getEmailNotification(installationEmailWrapper);
    }

    @Test(expected = ApplicationException.class)
    public void getEmailNotificationExceptionTest2() throws ApplicationException {
        InstallationEmailWrapper installationEmailWrapper = new InstallationEmailWrapper();
        installationEmailWrapper.notificationType = null;
        installationEmailWrapper.installation = null;
        installationEmailWrapper.name = "name";
        installationManager.getEmailNotification(installationEmailWrapper);
    }

    private void runNotificationTest(ENotificationType type) throws IOException, ApplicationException {
        installation = new Installation();
        installation.name = "name, name2";
        installation.createdDate = new Date();
        installation.closedDate = new Date();

        InstallationEmailWrapper installationEmailWrapper = new InstallationEmailWrapper();
        installationEmailWrapper.notificationType = type;
        installationEmailWrapper.installation = installation;
        installationEmailWrapper.name = "name";
        installationEmailWrapper.emails.add("name@mail.mil");

        FileUtil fileUtil2 = new FileUtil();
        String body = fileUtil2.getClasspathFileString(type.fileName);

        when(fileUtil.getClasspathFileString(anyString())).thenReturn(body);
        EmailMessage message = installationManager.getEmailNotification(installationEmailWrapper);

        assertFalse(message.body.contains("@"));

    }

    @Test
    public void getSiteEmailNotificationTest() throws ApplicationException, IOException {
        getCurrentUser();
        runSiteNotificationTest(ENotificationType.SITE_CREATE);
        runSiteNotificationTest(ENotificationType.SITE_SET_INACTIVE);
        runSiteNotificationTest(ENotificationType.SITE_SET_ACTIVE);
        runSiteNotificationTest(ENotificationType.SITE_DELETED);
    }

    @Test(expected = ApplicationException.class)
    public void getSiteEmailNotificationExceptionTest() throws ApplicationException {
        SiteEmailWrapper siteEmailWrapper = new SiteEmailWrapper();
        siteEmailWrapper.notificationType = ENotificationType.SITE_CREATE;
        siteEmailWrapper.site = null;
        siteEmailWrapper.name = "name";
        installationManager.getSiteEmailNotification(siteEmailWrapper);
    }

    @Test(expected = ApplicationException.class)
    public void getSiteEmailNotificationExceptionTest2() throws ApplicationException {
        SiteEmailWrapper siteEmailWrapper = new SiteEmailWrapper();
        siteEmailWrapper.notificationType = null;
        siteEmailWrapper.site = null;
        siteEmailWrapper.name = "name";
        installationManager.getSiteEmailNotification(siteEmailWrapper);
    }

    private void runSiteNotificationTest(ENotificationType type) throws IOException, ApplicationException {
        site = new Site();
        site.name = "name, name2";
        site.createdDate = new Date();
        site.releaseDate = new Date();
        site.closedDate = new Date();

        SiteEmailWrapper siteEmailWrapper = new SiteEmailWrapper();
        siteEmailWrapper.notificationType = type;
        siteEmailWrapper.site = site;
        siteEmailWrapper.name = "name";
        siteEmailWrapper.emails.add("name@mail.mil");

        FileUtil fileUtil2 = new FileUtil();
        String body = fileUtil2.getClasspathFileString(type.fileName);

        when(fileUtil.getClasspathFileString(anyString())).thenReturn(body);
        EmailMessage message = installationManager.getSiteEmailNotification(siteEmailWrapper);

        assertFalse(message.body.contains("@"));

    }


    @Test
    public void isInstallationCodeUniqueTest() {
        List<String> codes = new ArrayList<>();
        codes.add("code");
        when(installationDao.getDistinct("code")).thenReturn(codes);
        boolean isUniqueFound = installationManager.isInstallationCodeUnique("code");
        boolean isUniqueNotFound = installationManager.isInstallationCodeUnique("code1");
        assertEquals(isUniqueFound, false);
        assertEquals(isUniqueNotFound, true);
    }

    @Test
    public void isSiteCodeAndIdUniqueTest() {
        List<String> codes = new ArrayList<>();
        codes.add("code");
        List<String> ids = new ArrayList<>();
        ids.add("id");
        when(siteDao.getDistinct("code")).thenReturn(codes);
        when(siteDao.getDistinct("rpsuid")).thenReturn(ids);
        boolean isUniqueCodeFound = installationManager.isSiteCodeUnique("code");
        boolean isUniqueCodeNotFound = installationManager.isSiteCodeUnique("code1");
        boolean isUniqueIdFound = installationManager.isSiteIdUnique("id");
        boolean isUniqueIdNotFound = installationManager.isSiteIdUnique("id1");
        assertEquals(isUniqueCodeFound, false);
        assertEquals(isUniqueCodeNotFound, true);
        assertEquals(isUniqueIdFound, false);
        assertEquals(isUniqueIdNotFound, true);
    }

    @Test
    public void getInstallationByOrganizationRefIdTest() {
        when(installationDao.getInstallationByOrganizationRefId(any(String.class))).thenReturn(installation);
        Installation inst = installationManager.getInstallationByOrganizationRefId("1");
        assertEquals(inst.getId(), installation.getId());
    }

    @Test
    public void setBaseDaoTest() {
        installationManager.setBaseDao();
    }

    private void getCurrentUser() {
        String pkiDn = currentUserPkiDn;
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.fullName = currentUserFullName;
        currentUserBtRef.id = currentUserId;
        currentUserBtRef.pkiDn = pkiDn;
        currentUserBtRef.currentOrgId = OrganizationConstants.DEV_ORG_ID;
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

    }
}
