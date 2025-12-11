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
import {EquipmentAttributesComponent} from './equipment-attributes.component';
import {ExpandCollapseEditService} from '../../form-controls/lc-expand-collapse-with-edit/services/expand-collapse-edit.service';
import {LcSwitchComponent} from '../../../../../../common-components/lc-switch/lc-switch.component';
import {LcDropdownComponent} from '../../../../../../common-components/form-inputs/lc-dropdown/lc-dropdown.component';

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

describe('EquipmentAttributesComponent', () => {
  let component: EquipmentAttributesComponent;
  let fixture: ComponentFixture<EquipmentAttributesComponent>;
  let logger: LoggerService;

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
        EquipmentAttributesComponent,
        LcExpandCollapseComponent,
        LcTextInputComponent,
        LcSelectInputComponent,
        LcDropdownComponent,
        LcTypeaheadComponent,
        ProductIdentifierListComponent,
        ProductIdentifierListBuilderComponent,
        FileUploadListComponent,
        LcTextAreaInputComponent,
        LcSwitchComponent,
      ],
      providers: [
        NgForm,
        LoggerService,
        LoaderService,
        UtilService,
        CurrencyPipe,
        AbiRecordNavigationService,
        ExpandCollapseEditService,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: AbiTypeaheadApiService, useClass: AbiTypeaheadServiceMock},
        {provide: ProfileApiService, useClass: ProfileApiServiceMock},
        {provide: DropDownListsApiService, useClass: DropDownListsApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: EhrInternalApiService, useClass: EhrInternalApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: ItemService, useClass: ItemServiceMock },
        ItemUpdateService,
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(EquipmentAttributesComponent);
    component = fixture.componentInstance;
    component.pageDisplayMode = 'catalog';
    component.item = new Item();
    component.isABiView = false;
    component.isReadOnly = false;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    a11yTests(fixture.nativeElement)
      .then((results) => {
        expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
      })
      .catch((error) => {
        logger.error(`${error}`);
      });
  }));
});
