import {BuyerShippingAddress} from './buyer-shipping-address.model';
import {OrganizationRef, Contact, PhoneNumber} from '@lc-app-models';
import {AdviceCodeRef} from '../cart/models/advice-code-ref.model';
import {DemandCodeRef} from '../cart/models/demand-code-ref.model';

export class Buyer {
    public id: any;
    public name: string;
    public description: string;
    // public createdBy: string;
    // public createdDate: number;
    // public createdDateAsDate: Date;
    // public updatedDate: number;
    // public updatedDateAsDate: Date;
    // public updatedBy: string;
    public drugEnforcementData: string;
    public acceptedDocumentType: string;
    public isAutoReceipts: boolean;
    public isVerifyOrders: boolean;
    public isIssueIndicator: boolean;
    public maxOrderLimit: number;
    public costCenter: string;
    public isCostCenterRequired: boolean;
    public isRetired: boolean;
    // public _isDeleted: boolean;
    public level: string;
    public hierarchy: string;
    public Contact: Array<Contact> = [];
    public Address: Array<BuyerShippingAddress> = [];
    public organizationRef: OrganizationRef;
    public managedByNodeRef: OrganizationRef;
    public adviceCodeRef: AdviceCodeRef;
    public demandCodeRef: DemandCodeRef;

    // constructor();
    // constructor(obj: Buyer);
    constructor(obj?: Buyer) {
        this.id = obj && obj.id || null;
        this.name = obj && obj.name || null;
        this.description = obj && obj.description || null;
        // this.createdBy = obj && obj.createdBy || null;
        // this.createdDate = obj && obj.createdDate || null;
        // this.updatedBy = obj && obj.updatedBy || null;
        // this.updatedDate = obj && obj.updatedDate || null;
        this.drugEnforcementData = obj && obj.drugEnforcementData || null;
        this.acceptedDocumentType = obj && obj.acceptedDocumentType || null;
        this.isAutoReceipts = obj && obj.isAutoReceipts || false;
        this.isVerifyOrders = obj && obj.isVerifyOrders || false;
        this.isIssueIndicator = obj && obj.isIssueIndicator || false;
        this.maxOrderLimit = obj && obj.maxOrderLimit || null;
        this.costCenter = obj && obj.costCenter || null;
        this.isCostCenterRequired = obj && obj.isCostCenterRequired || false;
        this.isRetired = obj && obj.isRetired || false;
        // this._isDeleted = obj && obj._isDeleted || false;
        this.level = obj && obj.level || null;
        this.hierarchy = obj && obj.hierarchy || null;

        this.organizationRef = new OrganizationRef();
        this.organizationRef.name = obj && obj.organizationRef.name || '';
        this.organizationRef.organizationIdentifier = obj && obj.organizationRef.organizationIdentifier || '';
        this.organizationRef.hashValue = obj && obj.organizationRef.hashValue || 0;
        this.organizationRef.id = obj && obj.organizationRef.id || '';

        this.managedByNodeRef = new OrganizationRef();
        this.managedByNodeRef.name = obj && obj.managedByNodeRef.name || '';
        this.managedByNodeRef.organizationIdentifier = obj && obj.managedByNodeRef.organizationIdentifier || '';
        this.managedByNodeRef.hashValue = obj && obj.managedByNodeRef.hashValue || 0;
        this.managedByNodeRef.id = obj && obj.managedByNodeRef.id || '';
        this.adviceCodeRef = obj && obj.adviceCodeRef || null;
        this.demandCodeRef = obj && obj.demandCodeRef || null;

        if (obj && obj.Contact) {
            this.Contact = [];
            for (let i = 0; i < obj.Contact.length; i++) {
                const newContact = new Contact();
                newContact.isDefault = obj.Contact[i].isDefault;
                newContact.firstName = obj.Contact[i].firstName;
                newContact.lastName = obj.Contact[i].lastName;
                newContact.title = obj.Contact[i].title;
                newContact.dutyTitle = obj.Contact[i].dutyTitle;
                newContact.email = obj.Contact[i].email;
                newContact.website = obj.Contact[i].website;
                newContact.phoneNumbers = this.copyPhoneNumbers(obj.Contact[i].phoneNumbers);
                this.Contact.push(newContact);
            }
        } else {
            this.Contact = [];
        }
        if (obj && obj.Address) {
            this.Address = [];
            for (let i = 0; i < obj.Address.length; i++) {
                const newAddress = new BuyerShippingAddress();
                newAddress.isPrimary = obj.Address[i].isPrimary;
                newAddress.title = obj.Address[i].title;
                newAddress.line1 = obj.Address[i].line1;
                newAddress.line2 = obj.Address[i].line2;
                newAddress.city = obj.Address[i].city;
                newAddress.state = obj.Address[i].state;
                newAddress.zip = obj.Address[i].zip;
                this.Address.push(newAddress);
            }
        } else {
            this.Address = [];
        }
    }

    private copyPhoneNumbers(phoneNumbers: Array<PhoneNumber>) {
        const copyPhoneNumbers: Array<PhoneNumber> = [];
        if (phoneNumbers) {
            for (let i = 0; i < phoneNumbers.length; i++) {
                const number: PhoneNumber = new PhoneNumber();
                number.phoneNumberType = phoneNumbers[i].phoneNumberType;
                number.value = phoneNumbers[i].value;
                copyPhoneNumbers.push(number);
            }
        }
        return copyPhoneNumbers;
    }
}
