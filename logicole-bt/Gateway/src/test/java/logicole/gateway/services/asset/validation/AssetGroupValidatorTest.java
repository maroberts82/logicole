package logicole.gateway.services.asset.validation;

import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.asset.management.AssetGroup;
import logicole.common.datamodels.asset.management.EQaQcInspectionMethod;
import logicole.common.datamodels.asset.management.ERiskFactor;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.InstallationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.general.exception.ValidationException;
import org.junit.Before;
import org.junit.Test;

public class AssetGroupValidatorTest {
    public static final String TEST_STRING = "test";
    private AssetGroup assetGroup;
    private AssetGroupValidator assetGroupValidator;

    @Before
    public void setup() {
        assetGroupValidator = new AssetGroupValidator();
        assetGroup = new AssetGroup();
        assetGroup.assetGroupName = TEST_STRING;
        assetGroup.managedByNodeRef = new OrganizationRef();
        assetGroup.facilityRef = new FacilityRef();
        assetGroup.nomenclatureRef = new NomenclatureRef();
        assetGroup.riskFactor = ERiskFactor.CAT_1;
        assetGroup.qcInspectionMethod = EQaQcInspectionMethod.AUTOMATIC;
        assetGroup.qaInspectionMethod = EQaQcInspectionMethod.AUTOMATIC;
        assetGroup.installationRef = new InstallationRef();
        assetGroup.installationSiteRef = new SiteRef();
    }

    @Test
    public void validateAssetGroupNoException() {
        assetGroupValidator.validate(assetGroup);
    }

    @Test (expected = ValidationException.class)
    public void validateNullNameThrowsException() {
        assetGroup.assetGroupName = null;
        assetGroupValidator.validate(assetGroup);
    }

    @Test
    public void validateNullManagedByThrowsException() {
        assetGroup.managedByNodeRef = null;
        assetGroupValidator.validate(assetGroup);
    }

    @Test
    public void validateNullFacilityThrowsException() {
        assetGroup.facilityRef = null;
        assetGroupValidator.validate(assetGroup);
    }

    @Test
    public void validateNullNomenclatureThrowsException() {
        assetGroup.nomenclatureRef = null;
        assetGroupValidator.validate(assetGroup);
    }

    @Test
    public void validateNullRiskFactorThrowsException() {
        assetGroup.riskFactor = null;
        assetGroupValidator.validate(assetGroup);
    }

    @Test
    public void validateNullQaInspectionThrowsException() {
        assetGroup.qaInspectionMethod = null;
        assetGroupValidator.validate(assetGroup);
    }

    @Test
    public void validateNullQcInspectionThrowsException() {
        assetGroup.qcInspectionMethod = null;
        assetGroupValidator.validate(assetGroup);
    }

    @Test
    public void validateNullInstallationThrowsException() {
        assetGroup.installationRef = null;
        assetGroupValidator.validate(assetGroup);
    }

    @Test
    public void validateNullInstallationSiteThrowsException() {
        assetGroup.installationSiteRef = null;
        assetGroupValidator.validate(assetGroup);
    }
}
