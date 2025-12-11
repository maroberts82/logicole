import { Injectable } from '@angular/core';
import {BehaviorSubject, Observable, Subject} from 'rxjs';
import {LoggerService} from '@lc-logger-service';
import {BuyerApiService} from './buyer-api.service';
import {Buyer} from '@lc-buyer-models';
import {BuyerShippingAddress} from '@lc-buyer-models';
import {BuyerSellerAccountDTO} from '../../../../order/models/buyer-seller-account-dto.model';
import {LoginService, NotificationService} from '@lc-services/*';
import {LcDataWrapperComponent} from '@lc-common-components';
import {AuthorizedNode} from '../../../../finance/models/authorized-node.model';
import {Contact, PhoneNumber} from '@lc-app-models';
import {takeUntil, tap} from 'rxjs/operators';
import {FundingNode} from '../../../../finance/models/funding-node.model';
import {FundingNodeChild} from '../../../../finance/models/funding-node-child.model';

@Injectable(
  {providedIn: 'root'}
)
export class BuyerService {

  public selectedBuyerId: string;
  public buyerList: Array<Buyer> = [];
  public currentBuyer: Buyer = new Buyer();
  public buyerTypes: Array<any> = [
    'Internal',
    'External',
    'Reachback',
    'DCAM'
  ];
  public isAccountInfoFormEnabled = true;
  public isAccountParametersFormEnabled = true;
  public isAccountShippingAddressFormEnabled = true;
  public isAccountContactFormEnabled = true;
  public isAccountUserFormEnabled: boolean = true;
  public isAccountAuthorizedSupplierFormEnabled: boolean = true;
  public organizationAddressDisabled: boolean = false;
  public isThereADefaultAddress: boolean = false;
  public isThereADefaultContact: boolean = false;
  public isThereAPrimaryShippingAddress: boolean = false;
  public isAccountInformationFormCompleted: boolean = false;
  public isAccountParametersFormCompleted: boolean = false;
  public isAccountUserFormCompleted: boolean = false;
  public isCustomerCodesFormEnabled = true;
  public supplierListWrapperComponent: LcDataWrapperComponent;
  public states: Array<any> = [
    {text: 'Alabama', value: 'AL'},
    {text: 'Alaska', value: 'AK'},
    {text: 'American Samoa', value: 'AS'},
    {text: 'Arizona', value: 'AZ'},
    {text: 'Arkansas', value: 'AR'},
    {text: 'California', value: 'CA'},
    {text: 'Colorado', value: 'CO'},
    {text: 'Connecticut', value: 'CT'},
    {text: 'Delaware', value: 'DE'},
    {text: 'District of Columbia', value: 'DC'},
    {text: 'Florida', value: 'FL'},
    {text: 'Georgia', value: 'GA'},
    {text: 'Guam', value: 'GU'},
    {text: 'Hawaii', value: 'HI'},
    {text: 'Idaho', value: 'ID'},
    {text: 'Illinois', value: 'IL'},
    {text: 'Indiana', value: 'IN'},
    {text: 'Iowa', value: 'IA'},
    {text: 'Kansas', value: 'KS'},
    {text: 'Kentucky', value: 'KY'},
    {text: 'Louisiana', value: 'LA'},
    {text: 'Maine', value: 'ME'},
    {text: 'Maryland', value: 'MD'},
    {text: 'Massachusetts', value: 'MA'},
    {text: 'Michigan', value: 'MI'},
    {text: 'Minnesota', value: 'MN'},
    {text: 'Mississippi', value: 'MS'},
    {text: 'Missouri', value: 'MO'},
    {text: 'Montana', value: 'MT'},
    {text: 'Nebraska', value: 'NE'},
    {text: 'Nevada', value: 'NV'},
    {text: 'New Hampshire', value: 'NH'},
    {text: 'New Jersey', value: 'NJ'},
    {text: 'New Mexico', value: 'NM'},
    {text: 'New York', value: 'NY'},
    {text: 'North Carolina', value: 'NC'},
    {text: 'North Marianas Islands', value: 'MP'},
    {text: 'North Dakota', value: 'ND'},
    {text: 'Ohio', value: 'OH'},
    {text: 'Oklahoma', value: 'OK'},
    {text: 'Oregon', value: 'OR'},
    {text: 'Pennsylvania', value: 'PA'},
    {text: 'Puerto Rico', value: 'PR'},
    {text: 'Rhode Island', value: 'RI'},
    {text: 'South Carolina', value: 'SC'},
    {text: 'South Dakota', value: 'SD'},
    {text: 'Tennessee', value: 'TN'},
    {text: 'Texas', value: 'TX'},
    {text: 'Utah', value: 'UT'},
    {text: 'Vermont', value: 'VT'},
    {text: 'Virginia', value: 'VA'},
    {text: 'Virgin Islands', value: 'VI'},
    {text: 'Washington', value: 'WA'},
    {text: 'West Virginia', value: 'WV'},
    {text: 'Wisconsin', value: 'WI'},
    {text: 'Wyoming', value: 'WY'}
  ];
  public countries: Array<any> = [
    {name: 'Afghanistan', code: 'AF'},
    {name: 'Åland Islands', code: 'AX'},
    {name: 'Albania', code: 'AL'},
    {name: 'Algeria', code: 'DZ'},
    {name: 'American Samoa', code: 'AS'},
    {name: 'Andorra', code: 'AD'},
    {name: 'Angola', code: 'AO'},
    {name: 'Anguilla', code: 'AI'},
    {name: 'Antarctica', code: 'AQ'},
    {name: 'Antigua and Barbuda', code: 'AG'},
    {name: 'Argentina', code: 'AR'},
    {name: 'Armenia', code: 'AM'},
    {name: 'Aruba', code: 'AW'},
    {name: 'Australia', code: 'AU'},
    {name: 'Austria', code: 'AT'},
    {name: 'Azerbaijan', code: 'AZ'},
    {name: 'Bahamas', code: 'BS'},
    {name: 'Bahrain', code: 'BH'},
    {name: 'Bangladesh', code: 'BD'},
    {name: 'Barbados', code: 'BB'},
    {name: 'Belarus', code: 'BY'},
    {name: 'Belgium', code: 'BE'},
    {name: 'Belize', code: 'BZ'},
    {name: 'Benin', code: 'BJ'},
    {name: 'Bermuda', code: 'BM'},
    {name: 'Bhutan', code: 'BT'},
    {name: 'Bolivia', code: 'BO'},
    {name: 'Bosnia and Herzegovina', code: 'BA'},
    {name: 'Botswana', code: 'BW'},
    {name: 'Bouvet Island', code: 'BV'},
    {name: 'Brazil', code: 'BR'},
    {name: 'British Indian Ocean Territory', code: 'IO'},
    {name: 'Brunei Darussalam', code: 'BN'},
    {name: 'Bulgaria', code: 'BG'},
    {name: 'Burkina Faso', code: 'BF'},
    {name: 'Burundi', code: 'BI'},
    {name: 'Cambodia', code: 'KH'},
    {name: 'Cameroon', code: 'CM'},
    {name: 'Canada', code: 'CA'},
    {name: 'Cape Verde', code: 'CV'},
    {name: 'Cayman Islands', code: 'KY'},
    {name: 'Central African Republic', code: 'CF'},
    {name: 'Chad', code: 'TD'},
    {name: 'Chile', code: 'CL'},
    {name: 'China', code: 'CN'},
    {name: 'Christmas Island', code: 'CX'},
    {name: 'Cocos (Keeling) Islands', code: 'CC'},
    {name: 'Colombia', code: 'CO'},
    {name: 'Comoros', code: 'KM'},
    {name: 'Congo', code: 'CG'},
    {name: 'Congo, The Democratic Republic of the', code: 'CD'},
    {name: 'Cook Islands', code: 'CK'},
    {name: 'Costa Rica', code: 'CR'},
    {name: 'Cote D\'Ivoire', code: 'CI'},
    {name: 'Croatia', code: 'HR'},
    {name: 'Cuba', code: 'CU'},
    {name: 'Cyprus', code: 'CY'},
    {name: 'Czech Republic', code: 'CZ'},
    {name: 'Denmark', code: 'DK'},
    {name: 'Djibouti', code: 'DJ'},
    {name: 'Dominica', code: 'DM'},
    {name: 'Dominican Republic', code: 'DO'},
    {name: 'Ecuador', code: 'EC'},
    {name: 'Egypt', code: 'EG'},
    {name: 'El Salvador', code: 'SV'},
    {name: 'Equatorial Guinea', code: 'GQ'},
    {name: 'Eritrea', code: 'ER'},
    {name: 'Estonia', code: 'EE'},
    {name: 'Ethiopia', code: 'ET'},
    {name: 'Falkland Islands (Malvinas)', code: 'FK'},
    {name: 'Faroe Islands', code: 'FO'},
    {name: 'Fiji', code: 'FJ'},
    {name: 'Finland', code: 'FI'},
    {name: 'France', code: 'FR'},
    {name: 'French Guiana', code: 'GF'},
    {name: 'French Polynesia', code: 'PF'},
    {name: 'French Southern Territories', code: 'TF'},
    {name: 'Gabon', code: 'GA'},
    {name: 'Gambia', code: 'GM'},
    {name: 'Georgia', code: 'GE'},
    {name: 'Germany', code: 'DE'},
    {name: 'Ghana', code: 'GH'},
    {name: 'Gibraltar', code: 'GI'},
    {name: 'Greece', code: 'GR'},
    {name: 'Greenland', code: 'GL'},
    {name: 'Grenada', code: 'GD'},
    {name: 'Guadeloupe', code: 'GP'},
    {name: 'Guam', code: 'GU'},
    {name: 'Guatemala', code: 'GT'},
    {name: 'Guernsey', code: 'GG'},
    {name: 'Guinea', code: 'GN'},
    {name: 'Guinea-Bissau', code: 'GW'},
    {name: 'Guyana', code: 'GY'},
    {name: 'Haiti', code: 'HT'},
    {name: 'Heard Island and Mcdonald Islands', code: 'HM'},
    {name: 'Holy See (Vatican City State)', code: 'VA'},
    {name: 'Honduras', code: 'HN'},
    {name: 'Hong Kong', code: 'HK'},
    {name: 'Hungary', code: 'HU'},
    {name: 'Iceland', code: 'IS'},
    {name: 'India', code: 'IN'},
    {name: 'Indonesia', code: 'ID'},
    {name: 'Iran, Islamic Republic Of', code: 'IR'},
    {name: 'Iraq', code: 'IQ'},
    {name: 'Ireland', code: 'IE'},
    {name: 'Isle of Man', code: 'IM'},
    {name: 'Israel', code: 'IL'},
    {name: 'Italy', code: 'IT'},
    {name: 'Jamaica', code: 'JM'},
    {name: 'Japan', code: 'JP'},
    {name: 'Jersey', code: 'JE'},
    {name: 'Jordan', code: 'JO'},
    {name: 'Kazakhstan', code: 'KZ'},
    {name: 'Kenya', code: 'KE'},
    {name: 'Kiribati', code: 'KI'},
    {name: 'Korea, Democratic People\'S Republic of', code: 'KP'},
    {name: 'Korea, Republic of', code: 'KR'},
    {name: 'Kuwait', code: 'KW'},
    {name: 'Kyrgyzstan', code: 'KG'},
    {name: 'Lao People\'S Democratic Republic', code: 'LA'},
    {name: 'Latvia', code: 'LV'},
    {name: 'Lebanon', code: 'LB'},
    {name: 'Lesotho', code: 'LS'},
    {name: 'Liberia', code: 'LR'},
    {name: 'Libyan Arab Jamahiriya', code: 'LY'},
    {name: 'Liechtenstein', code: 'LI'},
    {name: 'Lithuania', code: 'LT'},
    {name: 'Luxembourg', code: 'LU'},
    {name: 'Macao', code: 'MO'},
    {name: 'Macedonia, The Former Yugoslav Republic of', code: 'MK'},
    {name: 'Madagascar', code: 'MG'},
    {name: 'Malawi', code: 'MW'},
    {name: 'Malaysia', code: 'MY'},
    {name: 'Maldives', code: 'MV'},
    {name: 'Mali', code: 'ML'},
    {name: 'Malta', code: 'MT'},
    {name: 'Marshall Islands', code: 'MH'},
    {name: 'Martinique', code: 'MQ'},
    {name: 'Mauritania', code: 'MR'},
    {name: 'Mauritius', code: 'MU'},
    {name: 'Mayotte', code: 'YT'},
    {name: 'Mexico', code: 'MX'},
    {name: 'Micronesia, Federated States of', code: 'FM'},
    {name: 'Moldova, Republic of', code: 'MD'},
    {name: 'Monaco', code: 'MC'},
    {name: 'Mongolia', code: 'MN'},
    {name: 'Montenegro', code: 'ME'},
    {name: 'Montserrat', code: 'MS'},
    {name: 'Morocco', code: 'MA'},
    {name: 'Mozambique', code: 'MZ'},
    {name: 'Myanmar', code: 'MM'},
    {name: 'Namibia', code: 'NA'},
    {name: 'Nauru', code: 'NR'},
    {name: 'Nepal', code: 'NP'},
    {name: 'Netherlands', code: 'NL'},
    {name: 'Netherlands Antilles', code: 'AN'},
    {name: 'New Caledonia', code: 'NC'},
    {name: 'New Zealand', code: 'NZ'},
    {name: 'Nicaragua', code: 'NI'},
    {name: 'Niger', code: 'NE'},
    {name: 'Nigeria', code: 'NG'},
    {name: 'Niue', code: 'NU'},
    {name: 'Norfolk Island', code: 'NF'},
    {name: 'Northern Mariana Islands', code: 'MP'},
    {name: 'Norway', code: 'NO'},
    {name: 'Oman', code: 'OM'},
    {name: 'Pakistan', code: 'PK'},
    {name: 'Palau', code: 'PW'},
    {name: 'Palestinian Territory, Occupied', code: 'PS'},
    {name: 'Panama', code: 'PA'},
    {name: 'Papua New Guinea', code: 'PG'},
    {name: 'Paraguay', code: 'PY'},
    {name: 'Peru', code: 'PE'},
    {name: 'Philippines', code: 'PH'},
    {name: 'Pitcairn', code: 'PN'},
    {name: 'Poland', code: 'PL'},
    {name: 'Portugal', code: 'PT'},
    {name: 'Puerto Rico', code: 'PR'},
    {name: 'Qatar', code: 'QA'},
    {name: 'Reunion', code: 'RE'},
    {name: 'Romania', code: 'RO'},
    {name: 'Russian Federation', code: 'RU'},
    {name: 'Rwanda', code: 'RW'},
    {name: 'Saint Helena', code: 'SH'},
    {name: 'Saint Kitts and Nevis', code: 'KN'},
    {name: 'Saint Lucia', code: 'LC'},
    {name: 'Saint Pierre and Miquelon', code: 'PM'},
    {name: 'Saint Vincent and the Grenadines', code: 'VC'},
    {name: 'Samoa', code: 'WS'},
    {name: 'San Marino', code: 'SM'},
    {name: 'Sao Tome and Principe', code: 'ST'},
    {name: 'Saudi Arabia', code: 'SA'},
    {name: 'Senegal', code: 'SN'},
    {name: 'Serbia', code: 'RS'},
    {name: 'Seychelles', code: 'SC'},
    {name: 'Sierra Leone', code: 'SL'},
    {name: 'Singapore', code: 'SG'},
    {name: 'Slovakia', code: 'SK'},
    {name: 'Slovenia', code: 'SI'},
    {name: 'Solomon Islands', code: 'SB'},
    {name: 'Somalia', code: 'SO'},
    {name: 'South Africa', code: 'ZA'},
    {name: 'South Georgia and the South Sandwich Islands', code: 'GS'},
    {name: 'Spain', code: 'ES'},
    {name: 'Sri Lanka', code: 'LK'},
    {name: 'Sudan', code: 'SD'},
    {name: 'Suriname', code: 'SR'},
    {name: 'Svalbard and Jan Mayen', code: 'SJ'},
    {name: 'Swaziland', code: 'SZ'},
    {name: 'Sweden', code: 'SE'},
    {name: 'Switzerland', code: 'CH'},
    {name: 'Syrian Arab Republic', code: 'SY'},
    {name: 'Taiwan, Province of China', code: 'TW'},
    {name: 'Tajikistan', code: 'TJ'},
    {name: 'Tanzania, United Republic of', code: 'TZ'},
    {name: 'Thailand', code: 'TH'},
    {name: 'Timor-Leste', code: 'TL'},
    {name: 'Togo', code: 'TG'},
    {name: 'Tokelau', code: 'TK'},
    {name: 'Tonga', code: 'TO'},
    {name: 'Trinidad and Tobago', code: 'TT'},
    {name: 'Tunisia', code: 'TN'},
    {name: 'Turkey', code: 'TR'},
    {name: 'Turkmenistan', code: 'TM'},
    {name: 'Turks and Caicos Islands', code: 'TC'},
    {name: 'Tuvalu', code: 'TV'},
    {name: 'Uganda', code: 'UG'},
    {name: 'Ukraine', code: 'UA'},
    {name: 'United Arab Emirates', code: 'AE'},
    {name: 'United Kingdom', code: 'GB'},
    {name: 'United States', code: 'US'},
    {name: 'United States Minor Outlying Islands', code: 'UM'},
    {name: 'Uruguay', code: 'UY'},
    {name: 'Uzbekistan', code: 'UZ'},
    {name: 'Vanuatu', code: 'VU'},
    {name: 'Venezuela', code: 'VE'},
    {name: 'Viet Nam', code: 'VN'},
    {name: 'Virgin Islands, British', code: 'VG'},
    {name: 'Virgin Islands, U.S.', code: 'VI'},
    {name: 'Wallis and Futuna', code: 'WF'},
    {name: 'Western Sahara', code: 'EH'},
    {name: 'Yemen', code: 'YE'},
    {name: 'Zambia', code: 'ZM'},
    {name: 'Zimbabwe', code: 'ZW'}
  ];
  public loadingCustomer = false;
  public loadingShippingAddresses = false;
  public loadingContacts = false;
  public loadingUsers = false;
  public fieldOperatingAgencies: Array<any> = [
    'Field Operating Agency 1',
    'Field Operating Agency 2'
  ];
  public fieldOperatingAgency: String;

  public drugEnforcementOptions: Array<any> = [
    '123456NQ Start: 2017 Jan 01 End: 2019 Dec 31',
    '453456PX Start: 2016 Jan 31 End: 2019 Oct 15'
  ];
  public drugEnforcementData: String;

  public acceptedDocumentTypes: Array<any> = [
    'Document Type 1',
    'Document Type 2'
  ];
  public acceptedDocumentType: String;

  public confirmingDelete: boolean = false;
  public isDeleted: boolean = false;
  public informationSectionEditable: boolean = false;
  public contactSectionEditable: boolean = false;
  public addressSectionEditable: boolean = false;
  public associatedBuyerAccountsSectionEditable: boolean = false;
  public associatedBuyerSellerAccounts: Array<BuyerSellerAccountDTO> = [];
  public isAssociatedBuyerAccountsLoading: boolean = false;
  public customerCodesInfoSectionEditable: boolean = false;
  public refreshCustomerAccountsDataRequired$ = new BehaviorSubject<boolean>(false);
  public refreshAuthorizedSuppliersDataRequired$ = new BehaviorSubject<boolean>(false);

  constructor(private logger: LoggerService, private buyerApiService: BuyerApiService,
              private notificationService: NotificationService,
              private loginService: LoginService) { }

  public resetStates() {
    this.confirmingDelete = false;
    this.isDeleted = false;
    this.informationSectionEditable = false;
    this.contactSectionEditable = false;
    this.addressSectionEditable = false;
    this.associatedBuyerAccountsSectionEditable = false;
  }
  public getMyBuyerList(){
    return this.buyerApiService.getMyBuyerList().pipe(tap(result => {
        this.buyerList = result;
        if (this.buyerList && this.buyerList.length > 0) {
          if ((this.selectedBuyerId === null || this.selectedBuyerId === undefined)) {
            this.selectedBuyerId = this.buyerList[0].id;
          }
          return;
        }
    }));
  }
  public getBuyerById(accountId: string): Observable<Buyer> {
    return this.buyerApiService.getBuyerById(accountId);
  }

  public getBuyerForCurrentOrganization(): Observable<Buyer> {
    return this.buyerApiService.getBuyerForOrganization(this.currentBuyer.organizationRef.id);
  }

  public getBuyerForOrganization(organizationId: string): Observable<Buyer> {
    return this.buyerApiService.getBuyerForOrganization(organizationId);
  }

  public getProjectCenters(): Observable<Array<FundingNode>> {
    return this.buyerApiService.getFundingNodesByOrgAndBuyer(this.currentBuyer.organizationRef.id, this.currentBuyer.id);
  }
  public getExpenseCenters(): Observable<Array<AuthorizedNode>> {
    return this.buyerApiService.getBuyerAuthorizedNodes(this.currentBuyer.organizationRef.id);
  }
  public addBuyerContact(contact?: any) {
    if (this.currentBuyer.Contact === undefined) {
      this.clearContacts();
    }
    if (this.currentBuyer.Contact.length === 0) {
      const cont = new Contact();
      cont.isDefault = true;
      if (contact) {
        cont.title = contact.title;
      }
      this.currentBuyer.Contact.push(cont);
    } else {
      this.currentBuyer.Contact.push(new Contact(contact));
    }

    this.verifyContactForm();
  }

  public removeContact(contactToRemove) {
    if (contactToRemove) {
      this.currentBuyer.Contact.splice(this.currentBuyer.Contact.indexOf(contactToRemove), 1);
      if (this.currentBuyer.Contact.length > 0) {
        if (contactToRemove.isDefault) {
          this.currentBuyer.Contact[0].isDefault = true;
        }
      }
      this.verifyContactForm();
    }
  }

  public clearContacts() {
    this.currentBuyer.Contact = [];
  }

  private verifyDefaultContactWasSet() {
    this.isThereADefaultContact = false;
    let count: number = 0;
    Object.values(this.currentBuyer.Contact).forEach((contact) => {
      if (contact.isDefault) {
        count++;
      }
    });
    if (count === 1) {
      this.isThereADefaultContact = true;
    }
  }

  public customerAuthorizedSuppliersFormIsValid() {
    const isValid: boolean = true;
    return isValid;
  }

  public customerContactFormIsValid() {
    let isValid: boolean = false;
    if (!this.verifyContactForm()) {
      this.notificationService.warningMsg('Further Contact information required');
    } else if (!this.isThereADefaultContact && this.currentBuyer.Contact.length > 0) {
      this.notificationService.warningMsg('Please assign a Default Contact');
    } else {
      isValid = true;
    }
    return isValid;
  }

  public verifyContactForm() {
    const complete = true;
    if (this.currentBuyer.Contact.length > 0) {
      this.verifyDefaultContactWasSet();
    }
    return complete;
  }

  public setDefaultContact(contactToUpdate){
    Object.values(this.currentBuyer.Contact).forEach((contact) => {
      if (contact !== contactToUpdate) {
        contact.isDefault = false;
      }
    });
  }

  public customerAddressFormIsValid() {
    let isValid: boolean = false;
    const isFormValid: boolean = this.verifyShippingAddressForm();
    if (!this.isThereAPrimaryShippingAddress && this.currentBuyer.Address.length > 0) {
      this.notificationService.warningMsg('Please define a Primary Address');
    } else if (!isFormValid) {
      this.notificationService.warningMsg('Further Address information required');
    } else {
      isValid = true;
    }
    return isValid;
  }

  public removeShippingAddress(addressToRemove: BuyerShippingAddress) {
    this.currentBuyer.Address.splice(this.currentBuyer.Address.indexOf(addressToRemove), 1);
    if (this.currentBuyer.Address.length > 0) {
      if (addressToRemove.isPrimary) {
        this.currentBuyer.Address[0].isPrimary = true;
      }
    }
  }
  private verifyPrimaryShippingAddressWasSet() {
    this.isThereAPrimaryShippingAddress = false;
    Object.values(this.currentBuyer.Address).forEach((address) => {
      if (address.isPrimary) {
        this.isThereAPrimaryShippingAddress = true;
        return;
      }
    });
  }

  public verifyShippingAddressForm() {
    let complete: boolean = true;
    if (this.currentBuyer.Address.length > 0) {
      this.verifyPrimaryShippingAddressWasSet();
      complete = this.isThereAPrimaryShippingAddress;
    }
    return complete;
  }

  public setPrimaryShippingAddress(addressToUpdate){
    Object.values(this.currentBuyer.Address).forEach((address) => {
      if (address !== addressToUpdate) {
        address.isPrimary = false;
      }
    });
  }

  public clearShippingAddresses() {
    this.currentBuyer.Address = [];
  }

  public addBuyerShippingAddress(address?: any) {
    if (this.currentBuyer.Address === undefined) {
      this.clearShippingAddresses();
    }
    if (this.currentBuyer.Address.length === 0) {
      const addr = new BuyerShippingAddress();
      addr.isPrimary = true;
      if (address) {
        addr.title = address.title;
      }
      this.currentBuyer.Address.push(addr);
    } else {
      // An empty contact is added by default. If one is added from the catalog clear out the empty one.
      if (this.currentBuyer.Address.length === 1) {
        const blankAddress = new BuyerShippingAddress();
        blankAddress.isPrimary = true;
        if (JSON.stringify(this.currentBuyer.Address[0]) === JSON.stringify(blankAddress)) {
          this.removeShippingAddress(this.currentBuyer.Address[0]);
        }
      }
      this.currentBuyer.Address.push(new BuyerShippingAddress(address));
    }

    this.verifyShippingAddressForm();
  }

  public saveBuyersShippingAddress(address: BuyerShippingAddress): Observable<Buyer> {
    return this.buyerApiService.saveBuyersShippingAddress(address);
  }

  public convertState(abbrev: string) {
    for (let i = 0; i < this.states.length; i++) {
      if (this.states[i].value === abbrev ) {
        return this.states[i].text;
      }
    }
    return '';
  }

  // ToDo: if we add userProfile back in, un-comment the following block
  // public removeUser(userToRemove:BuyerUserProfile) {
  //   console.log('called removeUser, lastName is: ' + userToRemove.lastName);
  //   this.currentBuyer.userProfiles.splice(this.currentBuyer.userProfiles.indexOf(userToRemove), 1);
  // }
  // public customerUserFormIsValid() {
  //   let isValid:boolean = false;
  //   if (!this.verifyUserForm()) {
  //     this.notificationService.warningMsg('Further User information required');
  //   } else {
  //     isValid = true;
  //   }
  //   return isValid;
  // }
  //
  // public verifyUserForm() {
  //   var complete = true;
  //   Object.values(this.currentBuyer.userProfiles).forEach((user) => {
  //     if (user.firstName == null || user.lastName == null || user.profileName == null) {
  //       complete = false;
  //       return;
  //     }
  //   });
  //   if (this.currentBuyer.userProfiles.length == 0) {
  //     complete = false;
  //   }
  //   this.isAccountUserFormCompleted = complete;
  //   return complete;
  // }
  // public clearUsers() {
  //   this.currentBuyer.userProfiles = [];
  // }
  //
  // public addUser(user?: any) {
  //   if (this.currentBuyer.userProfiles == undefined) {
  //     this.clearUsers();
  //   }
  //   if (this.currentBuyer.userProfiles.length == 0) {
  //     var usr = new BuyerUserProfile();
  //     if (user) {
  //       usr.id = user.id;
  //       usr.lastName = user.lastName;
  //       usr.firstName = user.firstName;
  //       usr.profileName = user.profileName;
  //     }
  //     this.currentBuyer.userProfiles.push(usr);
  //   }
  //   else {
  //     //An empty contact is added by default. If one is added from the catalog clear out the empty one.
  //     if (this.currentBuyer.userProfiles.length == 1) {
  //       var blankUser = new BuyerUserProfile();
  //       if (JSON.stringify(this.currentBuyer.userProfiles[0]) === JSON.stringify(blankUser)) {
  //         this.removeUser(this.currentBuyer.userProfiles[0]);
  //       }
  //     }
  //     // check to make sure the user profile is not already in the list
  //
  //     let found:boolean = false;
  //     Object.values(this.currentBuyer.userProfiles).forEach((userInList) => {
  //       if (userInList.id === user.id) {
  //         found = true;
  //       }
  //     });
  //     if (found) {
  //       this.notificationService.errorMsg('The User Profile (' + user.profileName + ') is already in the list.');
  //     } else {
  //       this.currentBuyer.userProfiles.push(new BuyerUserProfile(user));
  //     }
  //   }
  //
  //   this.verifyUserForm();
  // }
  //
  // public saveUser() {
  //   this.loadingUsers = true;
  //   this.save();
  // }

  public loadBuyerAccounts() {
    this.isAssociatedBuyerAccountsLoading = true;
    this.associatedBuyerSellerAccounts = [];
    this.buyerApiService.getBuyerSellerAccountListForOrganization(this.currentBuyer.organizationRef.id).subscribe((result) => {
          this.associatedBuyerSellerAccounts = result;
          if (this.supplierListWrapperComponent && this.supplierListWrapperComponent.populateDataList) {
            this.supplierListWrapperComponent.populateDataList(this.associatedBuyerSellerAccounts);
          }
          this.isAssociatedBuyerAccountsLoading = false;
        });
  }

  public saveCustomerInfo(destroy$: Subject<boolean>) {
    this.save(destroy$);
    this.informationSectionEditable = false;
  }

  public saveSuppliers(destroy$: Subject<boolean>) {
    if (this.customerAuthorizedSuppliersFormIsValid()) {
      this.save(destroy$);
    }
  }

  public saveContacts(destroy$: Subject<boolean>) {
    this.loadingContacts = true;
    if (this.customerContactFormIsValid()) {
      this.save(destroy$);
      this.contactSectionEditable = false;
    }
  }

  public saveShippingAddresses(destroy$: Subject<boolean>) {
    this.loadingShippingAddresses = true;
    if (this.customerAddressFormIsValid()) {
      this.save(destroy$);
      this.addressSectionEditable = false;
    }
  }

  public saveCustomerCodesInfo(destroy$: Subject<boolean>) {
    this.save(destroy$);
    this.customerCodesInfoSectionEditable = false;
  }

  private save(destroy$: Subject<boolean>) {
    // TODO this shouldn't be necessary
    this.logger.debug(`what is the current buyer order limit ${this.currentBuyer.maxOrderLimit}`);
    this.buyerApiService.saveBuyer(this.currentBuyer)
      .pipe(takeUntil(destroy$))
      .subscribe(sBuyer => {
        this.currentBuyer = new Buyer(sBuyer);
        this.loadingCustomer = false;
        this.loadingShippingAddresses = false;
        this.loadingContacts = false;
        this.loadingUsers = false;
        this.notificationService.successMsg('The Customer has been saved');
        this.refreshCustomerAccountsDataRequired$.next(true);
      });
  }

  public saveNew(destroy$: Subject<boolean>) {
    this.buyerApiService.saveBuyer(this.currentBuyer).pipe(takeUntil(destroy$)).subscribe((sBuyer) => {
      this.currentBuyer = new Buyer(sBuyer);
      this.loadingShippingAddresses = false;
      this.loadingContacts = false;
      this.loadingUsers = false;
      this.refreshCustomerAccountsDataRequired$.next(true);
      this.notificationService.successMsg('The Customer has been saved');
    });
  }

  public delete(destroy$: Subject<boolean>) {
    this.buyerApiService.deleteBuyer(this.currentBuyer.id).pipe(takeUntil(destroy$)).subscribe((result) => {
      this.currentBuyer = new Buyer(result);
      this.isDeleted = true;
      // this.currentBuyer._isDeleted = true;
    });
  }

  public shippingAddressClicked() {
  }
  public shippingAddressChanged() {
  }

  public deleteBuyerAccount(id: string) {
  }

  public copyPhoneNumbers(phoneNumbers: Array<PhoneNumber>): Array<PhoneNumber> {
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

  public getMobilePhone(contact: Contact) {
    return this.getPhoneNumber(contact, 'MOBILE');
  }

  public getWorkPhone(contact: Contact) {
    return this.getPhoneNumber(contact, 'WORK');
  }

  private getPhoneNumber(contact: Contact, type: string) {
    let phoneNumber = null;
    if (contact && contact.phoneNumbers && contact.phoneNumbers.length > 0) {
      for (let i = 0; i < contact.phoneNumbers.length; i++) {
        if (contact.phoneNumbers[i].phoneNumberType === type) {
          phoneNumber = contact.phoneNumbers[i].value;
          break;
        }
      }
    }
    return phoneNumber;
  }

  public setMobilePhone(contact: Contact, phoneNumber: string) {
    this.setPhoneNumber(contact, 'MOBILE', phoneNumber);
  }

  public setWorkPhone(contact: Contact, phoneNumber: string) {
    this.setPhoneNumber(contact, 'WORK', phoneNumber);
  }

  private setPhoneNumber(contact: Contact, type: string, phoneNumber: string) {
    if (contact && contact.phoneNumbers) {
      if (contact.phoneNumbers.length > 0) {
        let numberFound: boolean = false;
        for (let i = 0; i < contact.phoneNumbers.length; i++) {
          if (contact.phoneNumbers[i].phoneNumberType === type) {
            if (phoneNumber) {
              contact.phoneNumbers[i].value = phoneNumber;
            } else {
              contact.phoneNumbers.splice(i, 1);
            }
            numberFound = true;
            break;
          }
        }
        if (!numberFound) {
          this.addPhoneNumber(contact, type, phoneNumber);
        }
      } else {
        this.addPhoneNumber(contact, type, phoneNumber);
      }
    }
  }

  private addPhoneNumber(contact: Contact, type: string, phoneNumber: string) {
    if (phoneNumber) {
      const phoneNumberEntry: PhoneNumber = new PhoneNumber();
      phoneNumberEntry.value = phoneNumber;
      phoneNumberEntry.phoneNumberType = type;
      contact.phoneNumbers.push(phoneNumberEntry);
    }
  }

  public createChildNode(projectCenterId: string, newExpenseCenter: FundingNodeChild) {
    return this.buyerApiService.createFundingNodeChild(projectCenterId, newExpenseCenter);
  }
}
