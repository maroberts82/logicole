import {CurrencyPipe} from '@angular/common';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {FormsModule, NgForm} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {AuthenticationService, LoggerService, LoginService, NotificationService, ProfileApiService} from '@lc-services/*';
import {LcSelectInputComponent} from 'app/common-components/form-inputs/lc-select-input/lc-select-input.component';
import {LcTextAreaInputComponent} from 'app/common-components/form-inputs/lc-text-area-input/lc-text-area-input.component';
import {LcTextInputComponent} from 'app/common-components/form-inputs/lc-text-input/lc-text-input.component';
import {LcTypeaheadComponent} from 'app/common-components/form-other/lc-typeahead/lc-typeahead.component';
import {LcExpandCollapseComponent} from 'app/common-components/lc-expand-collapse/lc-expand-collapse.component';
import {NgxBootstrapModule} from 'app/common-components/ngx-bootstrap/ngx-bootstrap.module';
import {Item} from 'app/home/catalog/models/item.model';
import {FileUploadListComponent} from 'app/home/jmlfdc-admin/abi-management/components/file-upload-list/file-upload-list.component';
import {ProductIdentifierListComponent} from 'app/home/jmlfdc-admin/abi-management/components/product-identifier-list/product-identifier-list.component';
import {AbiRecordNavigationService} from 'app/home/jmlfdc-admin/abi-management/services/abi-record-navigation.service';
import {AbiTypeaheadApiService} from 'app/home/jmlfdc-admin/abi-management/services/abi-typeahead-api.service';
import {AbiTypeaheadServiceMock} from 'app/home/jmlfdc-admin/abi-management/services/abi-typeahead.service.mock';
import {EhrInternalApiServiceMock} from 'app/home/jmlfdc-admin/ehr/services/ehr-internal-api-service.mock';
import {EhrInternalApiService} from 'app/home/jmlfdc-admin/ehr/services/ehr-internal-api.service';
import {PipesModule} from 'app/pipes/pipes.module';
import {AuthenticationServiceMock} from 'app/services/core/authentication.service.mock';
import {NotificationServiceMock} from 'app/services/core/notification.service.mock';
import {ProfileApiServiceMock} from 'app/services/core/profile-api.service.mock';
import {LoaderService} from 'app/services/loader.service';
import {UtilService} from 'app/services/util.service';

import {BasicProductInformationComponent} from './basic-product-information.component';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {DropDownListsApiService} from '../../../../services/drop-down-lists-api/drop-down-lists-api.service';
import {DropDownListsApiServiceMock} from '../../../../services/drop-down-lists-api/drop-down-lists-api.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {ProductIdentifierListBuilderComponent} from '../../form-inputs/product-identifier-list-builder/product-identifier-list-builder.component';
import {ItemUpdateService} from '../../../../item-management/services/item-update.service';
import {LoginServiceMock} from '../../../../../../services/core/login.service.mock';
import {ItemServiceMock} from '../../../../item-management/services/item.service.mock';
import {ItemService} from '../../../../item-management/services/item.service';
import {LcDropdownComponent} from '../../../../../../common-components/form-inputs/lc-dropdown/lc-dropdown.component';
import {LcSwitchComponent} from '../../../../../../common-components/lc-switch/lc-switch.component';
import {BusinessApiServiceMock} from '../../../../services/business-api/business-api.service.mock';
import {BusinessApiService} from '../../../../services/business-api/business-api.service';

const itemMockData = {
  enterpriseProductIdentifier: 'Enterprise Product Identifier Value',
  enterpriseProductIdentifierType: 'Provisional Value',
  criticalItemCategoryRef: {
    id: '5e98bd175bb54dbd20fb11e2',
    name: 'Lab Testing_COVID-19 Control Value'
  },
  manufacturer: '3m Healthcare Infection Prevention Value',
  manufacturerCatalogNumber: 'Manufacturer Catalog Number Value',
  clinicalDescription: 'Clinical Description Value',
  longItemDescription: 'Long Item Description Value',
  shortItemDescription: 'Short Item Description Value',
  ndc: '11111111111',
  unspscCode: 11111111,
  productImages: [],
  productUrl: 'Product URL Value',
  productStatus: 'Active'
};

describe('BasicProductInformationComponent', () => {
  let component: BasicProductInformationComponent;
  let fixture: ComponentFixture<BasicProductInformationComponent>;
  let logger: LoggerService;

  function getElementById(id) {
    return fixture.debugElement.nativeElement.querySelector(`#${id}`);
  }

  function itemData() {
    component.item.enterpriseProductIdentifier = itemMockData.enterpriseProductIdentifier;
    component.item.manufacturer = itemMockData.manufacturer;
    component.item.manufacturerCatalogNumber = itemMockData.manufacturerCatalogNumber;
    component.item.ndc = itemMockData.ndc;
    component.item.productImages = itemMockData.productImages;
    component.item.productUrl = itemMockData.productUrl;
    component.item.unspscCode = itemMockData.unspscCode;
    component.item.criticalItemCategoryRef.name = itemMockData.criticalItemCategoryRef.name;
    component.item.shortItemDescription = itemMockData.shortItemDescription;
    component.item.longItemDescription = itemMockData.longItemDescription;
    component.item.productStatus = itemMockData.productStatus;
    component.item.enterpriseProductIdentifierType = itemMockData.enterpriseProductIdentifierType;
    component.item.hasExpirationDate = false;
    fixture.detectChanges();
  }

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpClientTestingModule,
        FormsModule,
        PipesModule.forRoot(),
        NgxBootstrapModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        BasicProductInformationComponent,
        LcExpandCollapseComponent,
        LcTextInputComponent,
        LcSelectInputComponent,
        LcDropdownComponent,
        LcTypeaheadComponent,
        LcSwitchComponent,
        ProductIdentifierListComponent,
        ProductIdentifierListBuilderComponent,
        FileUploadListComponent,
        LcTextAreaInputComponent,
      ],
      providers: [
        NgForm,
        LoggerService,
        LoaderService,
        UtilService,
        CurrencyPipe,
        AbiRecordNavigationService,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        // {provide: AbiTypeaheadApiService, useClass: AbiTypeaheadServiceMock},
        {provide: ProfileApiService, useClass: ProfileApiServiceMock},
        {provide: DropDownListsApiService, useClass: DropDownListsApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: EhrInternalApiService, useClass: EhrInternalApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: ItemService, useClass: ItemServiceMock },
        {provide: BusinessApiService, useClass: BusinessApiServiceMock},
        ItemUpdateService,
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(BasicProductInformationComponent);
    component = fixture.componentInstance;
    component.pageDisplayMode = 'item';
    component.item = new Item();
    component.isABiView = false;
    component.isReadOnly = false;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have form fields', () => {
    expect(getElementById('manufacturerCatalogNumber')).toBeTruthy();
    expect(getElementById('ndc')).toBeTruthy();
    expect(getElementById('secondaryProductIdentifiers')).toBeTruthy();
    expect(getElementById('productImages')).toBeTruthy();
    expect(getElementById('productUrl')).toBeTruthy();
    expect(getElementById('criticalItemCategory')).toBeTruthy();
    expect(getElementById('shortItemDescription')).toBeTruthy();
    expect(getElementById('longItemDescription')).toBeTruthy();
  });

  it('should have ABi form fields', () => {

    // ABi View is false
    expect(getElementById('enterpriseProductIdentifierType')).toBeFalsy();
    expect(getElementById('productStatus')).toBeFalsy();

    // ABi View is true
    component.isABiView = true;
    fixture.detectChanges();
    expect(getElementById('enterpriseProductIdentifierType')).toBeTruthy();
    expect(getElementById('productStatus')).toBeTruthy();
  });

  it('should display read only fields with values', () => {
    component.isReadOnly = true;
    fixture.detectChanges();
    itemData();

    expect(getElementById('enterpriseProductIdentifier-readOnly-basic').textContent).toContain(itemMockData.enterpriseProductIdentifier);
    expect(getElementById('manufacturer-readOnly').textContent).toContain(itemMockData.manufacturer);
    expect(getElementById('manufacturerCatalogNumber-readOnly').textContent).toContain(itemMockData.manufacturerCatalogNumber);
    expect(getElementById('ndc-readOnly').textContent).toContain(itemMockData.ndc);
    expect(getElementById('productUrl-readOnly').textContent).toContain(itemMockData.productUrl);
    expect(getElementById('criticalItemCategoryRef-readOnly').textContent).toContain(itemMockData.criticalItemCategoryRef.name);
    expect(getElementById('shortItemDescription-readOnly').textContent).toContain(itemMockData.shortItemDescription);
    expect(getElementById('longItemDescription-readOnly').textContent).toContain(itemMockData.longItemDescription);

    // abi only
    component.isABiView = true;
    fixture.detectChanges();
    expect(getElementById('enterpriseProductIdentifierType-readOnly').textContent).toContain(itemMockData.enterpriseProductIdentifierType);
    expect(getElementById('productStatus-readOnly').textContent).toContain(itemMockData.productStatus);

  });

  // TODO: Uncomment this when the manufacturer typeahead control is replaced
  // it('should have no a11y violations', waitForAsync(() => {
  //   a11yTests(fixture.nativeElement)
  //     .then((results) => {
  //       expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
  //     })
  //     .catch((error) => {
  //       logger.error(`${error}`);
  //     });
  // }));
});
