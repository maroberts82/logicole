package logicole.common.datamodels.realpropertyproject;

import logicole.common.datamodels.asset.classification.Nomenclature;
import logicole.common.datamodels.asset.management.Asset;
import logicole.common.datamodels.organization.OrganizationRef;

public class RequirementAssetWrapper {
    public Asset asset;
    public Nomenclature nomenclature;
    public OrganizationRef managedByNodeRef;
}
