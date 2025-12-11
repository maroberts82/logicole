package logicole.common.datamodels.communications.iuidregistry;

import javax.xml.bind.annotation.XmlRegistry;

@XmlRegistry
public class IUIDRegistryFactory {

    public UpdateItem createUpdateItem() {
        return new UpdateItem();
    }

    public UidDocument createUidDocument() {
        return new UidDocument();
    }

    public UidDocument.NonUIIByContract createUidDocumentNonUIIByContract() {
        return new UidDocument.NonUIIByContract();
    }

    public UidDocument.NonUIIByContract.NonUIIByContractDetails createUidDocumentNonUIIByContractNonUIIByContractDetails() {
        return new UidDocument.NonUIIByContract.NonUIIByContractDetails();
    }

    public UidDocument.NonUIIByContract.NonUIIByContractDetails.NonUIIDetails createUidDocumentNonUIIByContractNonUIIByContractDetailsNonUIIDetails() {
        return new UidDocument.NonUIIByContract.NonUIIByContractDetails.NonUIIDetails();
    }

    public UidDocument.NonUIIByContract.NonUIIByContractDetails.NonUIIDetails.SentOrReceivedDetails createUidDocumentNonUIIByContractNonUIIByContractDetailsNonUIIDetailsSentOrReceivedDetails() {
        return new UidDocument.NonUIIByContract.NonUIIByContractDetails.NonUIIDetails.SentOrReceivedDetails();
    }

    public UidDocument.NonUIIByContract.NonUIIByContractDetails.ItemCharacteristics createUidDocumentNonUIIByContractNonUIIByContractDetailsItemCharacteristics() {
        return new UidDocument.NonUIIByContract.NonUIIByContractDetails.ItemCharacteristics();
    }

    public UidDocument.NonUIIByDocument createUidDocumentNonUIIByDocument() {
        return new UidDocument.NonUIIByDocument();
    }

    public UidDocument.NonUIIByDocument.NonUIIByDocumentDetails createUidDocumentNonUIIByDocumentNonUIIByDocumentDetails() {
        return new UidDocument.NonUIIByDocument.NonUIIByDocumentDetails();
    }

    public UidDocument.NonUIIByDocument.NonUIIByDocumentDetails.NonUIIDetails createUidDocumentNonUIIByDocumentNonUIIByDocumentDetailsNonUIIDetails() {
        return new UidDocument.NonUIIByDocument.NonUIIByDocumentDetails.NonUIIDetails();
    }

    public ContactType createContactType() {
        return new ContactType();
    }

    public ContactType.SystemIdentifier createContactTypeSystemIdentifier() {
        return new ContactType.SystemIdentifier();
    }

    public ContactType.SystemIdentifier.GovernmentSystem createContactTypeSystemIdentifierGovernmentSystem() {
        return new ContactType.SystemIdentifier.GovernmentSystem();
    }

    public UpdateItem.LifeCycleEvent createUpdateItemLifeCycleEvent() {
        return new UpdateItem.LifeCycleEvent();
    }

    public UpdateItem.LifeCycleEvent.Recipient createUpdateItemLifeCycleEventRecipient() {
        return new UpdateItem.LifeCycleEvent.Recipient();
    }

    public UpdateItem.LifeCycleEvent.Location createUpdateItemLifeCycleEventLocation() {
        return new UpdateItem.LifeCycleEvent.Location();
    }

    public ItemOwnerType createItemOwnerType() {
        return new ItemOwnerType();
    }

    public DoDEntity createDoDEntity() { return new DoDEntity(); }

    public EffectiveDateType createEffectiveDateType() {
        return new EffectiveDateType();
    }

    public CustodyType createCustodyType() {
        return new CustodyType();
    }

    public NewEmbedded createNewEmbedded() {
        return new NewEmbedded();
    }

    public EmbeddedInfo createEmbeddedInfo() {
        return new EmbeddedInfo();
    }

    public EmbeddedList createEmbeddedList() {
        return new EmbeddedList();
    }

    public Mark createMark() {
        return new Mark();
    }

    public MarkType createMarkType() {
        return new MarkType();
    }

    public TypeDesignationType createTypeDesignationType() {
        return new TypeDesignationType();
    }

    public AddItem createAddItem() {
        return new AddItem();
    }

    public EndProduct createEndProduct() {
        return new EndProduct();
    }

    public ContractInfo createContractInfo() {
        return new ContractInfo();
    }

    public UidList createUidList() {
        return new UidList();
    }

    public ConditionType createConditionType() {
        return new ConditionType();
    }

    public SpecialToolingOrTestEquipmentType createSpecialToolingOrTestEquipmentType() {
        return new SpecialToolingOrTestEquipmentType();
    }

    public UpdateItem.Rollover createUpdateItemRollover() {
        return new UpdateItem.Rollover();
    }

    public UpdateEmbedded createUpdateEmbedded() {
        return new UpdateEmbedded();
    }

    public OtherItemCharacteristicsType createOtherItemCharacteristicsType() {
        return new OtherItemCharacteristicsType();
    }

    public NonUIIAmountsType createNonUIIAmountsType() {
        return new NonUIIAmountsType();
    }

    public ContractNumberFormatType createContractNumberFormatType() {
        return new ContractNumberFormatType();
    }

    public ContractIdentifierType createContractIdentifierType() {
        return new ContractIdentifierType();
    }

    public OtherDocumentIdentifiersType createOtherDocumentIdentifiersType() {
        return new OtherDocumentIdentifiersType();
    }

    public GFPPrimeContractorIdentifierType createGFPPrimeContractorIdentifierType() {
        return new GFPPrimeContractorIdentifierType();
    }

    public AcquisitionPrimeContractorIdentifierType createAcquisitionPrimeContractorIdentifierType() {
        return new AcquisitionPrimeContractorIdentifierType();
    }

    public UidDocument.NonUIIByContract.NonUIIByContractDetails.DocumentIdentifiers createUidDocumentNonUIIByContractNonUIIByContractDetailsDocumentIdentifiers() {
        return new UidDocument.NonUIIByContract.NonUIIByContractDetails.DocumentIdentifiers();
    }

    public UidDocument.NonUIIByContract.NonUIIByContractDetails.NonUIIDetails.SentOrReceivedDetails.ShippingDetails createUidDocumentNonUIIByContractNonUIIByContractDetailsNonUIIDetailsSentOrReceivedDetailsShippingDetails() {
        return new UidDocument.NonUIIByContract.NonUIIByContractDetails.NonUIIDetails.SentOrReceivedDetails.ShippingDetails();
    }

    public UidDocument.NonUIIByContract.NonUIIByContractDetails.ItemCharacteristics.NonUIIIdentifier createUidDocumentNonUIIByContractNonUIIByContractDetailsItemCharacteristicsNonUIIIdentifier() {
        return new UidDocument.NonUIIByContract.NonUIIByContractDetails.ItemCharacteristics.NonUIIIdentifier();
    }

    public UidDocument.NonUIIByDocument.DocumentIdentifiers createUidDocumentNonUIIByDocumentDocumentIdentifiers() {
        return new UidDocument.NonUIIByDocument.DocumentIdentifiers();
    }

    public UidDocument.NonUIIByDocument.DocumentDates createUidDocumentNonUIIByDocumentDocumentDates() {
        return new UidDocument.NonUIIByDocument.DocumentDates();
    }

    public UidDocument.NonUIIByDocument.NonUIIByDocumentDetails.Addresses createUidDocumentNonUIIByDocumentNonUIIByDocumentDetailsAddresses() {
        return new UidDocument.NonUIIByDocument.NonUIIByDocumentDetails.Addresses();
    }

    public UidDocument.NonUIIByDocument.NonUIIByDocumentDetails.ItemCharacteristics createUidDocumentNonUIIByDocumentNonUIIByDocumentDetailsItemCharacteristics() {
        return new UidDocument.NonUIIByDocument.NonUIIByDocumentDetails.ItemCharacteristics();
    }

    public UidDocument.NonUIIByDocument.NonUIIByDocumentDetails.NonUIIDetails.NonUIIRelatedCodes createUidDocumentNonUIIByDocumentNonUIIByDocumentDetailsNonUIIDetailsNonUIIRelatedCodes() {
        return new UidDocument.NonUIIByDocument.NonUIIByDocumentDetails.NonUIIDetails.NonUIIRelatedCodes();
    }

    public ContactType.SystemIdentifier.ContractorSystem createContactTypeSystemIdentifierContractorSystem() {
        return new ContactType.SystemIdentifier.ContractorSystem();
    }

    public ContactType.SystemIdentifier.GovernmentSystem.SystemApplicationIdentifier createContactTypeSystemIdentifierGovernmentSystemSystemApplicationIdentifier() {
        return new ContactType.SystemIdentifier.GovernmentSystem.SystemApplicationIdentifier();
    }

    public UpdateItem.LifeCycleEvent.Recipient.Organization createUpdateItemLifeCycleEventRecipientOrganization() {
        return new UpdateItem.LifeCycleEvent.Recipient.Organization();
    }

    public UpdateItem.LifeCycleEvent.Location.Site createUpdateItemLifeCycleEventLocationSite() {
        return new UpdateItem.LifeCycleEvent.Location.Site();
    }

    public DoDEntity createItemOwnerTypeDoDEntity() {
        return new DoDEntity();
    }
}