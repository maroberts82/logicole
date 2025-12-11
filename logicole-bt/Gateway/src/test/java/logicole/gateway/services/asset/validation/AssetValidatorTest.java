package logicole.gateway.services.asset.validation;

import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.asset.management.Asset;
import logicole.common.datamodels.asset.management.EAssetType;
import logicole.common.datamodels.asset.management.ERiskFactor;
import logicole.common.datamodels.realproperty.InstallationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.general.exception.ValidationException;
import org.junit.Before;
import org.junit.Test;

public class AssetValidatorTest {
    public static final String TEST_STRING = "test";
    private Asset asset;
    private AssetValidator assetValidator;

    @Before
    public void setup() {
        assetValidator = new AssetValidator();
        asset = new Asset();
        asset.identifier = TEST_STRING;
        asset.nomenclatureRef = new NomenclatureRef();
        asset.locationInformation.installationRef = new InstallationRef();
        asset.locationInformation.installationSiteRef = new SiteRef();
        asset.locationInformation.facilityRef = new FacilityRef();
        asset.locationInformation.spaceRef = new SpaceRef();
        asset.locationInformation.otherLocation = TEST_STRING;
        asset.assetType = EAssetType.RPE;
        asset.additionalInformation.riskFactor = ERiskFactor.CAT_1;
    }

    @Test
    public void validateAssetNoException() {
        assetValidator.validate(asset);
    }

    @Test(expected = ValidationException.class)
    public void validateNullIdentifierThrowsException() {
        asset.identifier = null;
        assetValidator.validate(asset);
    }

    @Test(expected = ValidationException.class)
    public void validateNullNomenclatureThrowsException() {
        asset.nomenclatureRef = null;
        assetValidator.validate(asset);
    }

    @Test(expected = ValidationException.class)
    public void validateNullInstallationThrowsException() {
        asset.locationInformation.installationRef = null;
        assetValidator.validate(asset);
    }

    @Test(expected = ValidationException.class)
    public void validateNullInstallationSiteThrowsException() {
        asset.locationInformation.installationSiteRef = null;
        assetValidator.validate(asset);
    }

    @Test(expected = ValidationException.class)
    public void validateNullFacilityThrowsException() {
        asset.locationInformation.installationRef = null;
        assetValidator.validate(asset);
    }

    @Test(expected = ValidationException.class)
    public void validateNullSpaceThrowsException() {
        asset.locationInformation.spaceRef = null;
        asset.locationInformation.otherLocation = null;
        assetValidator.validate(asset);
    }

    @Test(expected = ValidationException.class)
    public void validateNullAssetTypeThrowsException() {
        asset.assetType = null;
        assetValidator.validate(asset);
    }

    @Test(expected = ValidationException.class)
    public void validateNullRiskFactorThrowsException() {
        asset.additionalInformation.riskFactor = null;
        assetValidator.validate(asset);
    }
}
