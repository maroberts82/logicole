import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {FormsModule, NgForm} from '@angular/forms';
import {LcSelectInputComponent, LcTextInputComponent} from '@lc-common-components';
import {LcExpandCollapseComponent} from 'app/common-components/lc-expand-collapse/lc-expand-collapse.component';
import {ItemService} from 'app/home/catalog/item-management/services/item.service';
import {StringListComponent} from 'app/home/jmlfdc-admin/abi-management/components/string-list/string-list.component';

import {LoggerService} from '@lc-logger-service';
import {DescriptiveAttributesComponent} from './descriptive-attributes.component';
import {PipesModule} from 'app/pipes/pipes.module';
import {NgxBootstrapModule} from 'app/common-components/ngx-bootstrap/ngx-bootstrap.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {AuthenticationService} from 'app/services/core/authentication.service';
import {AuthenticationServiceMock} from 'app/services/core/authentication.service.mock';
import {LoaderService} from 'app/services/loader.service';
import {UtilService} from 'app/services/util.service';
import {CurrencyPipe} from '@angular/common';
import {NotificationService} from 'app/services/core/notification.service';
import {NotificationServiceMock} from 'app/services/core/notification.service.mock';
import {Item} from 'app/home/catalog/models/item.model';
import {DropDownListsApiService} from '../../../../services/drop-down-lists-api/drop-down-lists-api.service';
import {DropDownListsApiServiceMock} from '../../../../services/drop-down-lists-api/drop-down-lists-api.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {StringListBuilderComponent} from '../../form-inputs/string-list-builder/string-list-builder.component';
import {ItemUpdateService} from '../../../../item-management/services/item-update.service';
import {LoginService} from '@lc-services/*';
import {LoginServiceMock} from '../../../../../../services/core/login.service.mock';

const itemMockData = {
  productComposition: ['Product Composition Value'],
  trademarkBrandnames: ['Trademark Brandnames Value'],
  age: 'Age Value',
  gender: 'Gender Value',
  sizeShape: 'Size Shape Value',
  color: 'Color Value',
  flavor: 'Flavor Value',
  fragrance: 'Fragrance Value',
  sterileNonsterile: 'Sterile Nonsterile Value',
  hazardCode: 'Hazard Code Value',
  latexCode: 'Latex Code Value',
  disposableReusable: 'Disposable Reusable Value',
  diameter: 'Diameter Value',
  volume: 'Volume Value',
  weight: 'Weight Value',
  lengthWidthHeight: 'Length Width Height Value',
  lengthWidthHeight2: 'Length Width Height2 Value',
  productProperties: ['Product Properties Value'],
  locations: ['Locations Value'],
  miscellaneous: ['Miscellaneous Value']
};

describe('DescriptiveAttributesComponent', () => {
  let component: DescriptiveAttributesComponent;
  let fixture: ComponentFixture<DescriptiveAttributesComponent>;
  let logger: LoggerService;

  function getElementById(id) {
    return fixture.debugElement.nativeElement.querySelector(`#${id}`);
  }

  function itemData() {
    component.item.productComposition = itemMockData.productComposition;
    component.item.trademarkBrandnames = itemMockData.trademarkBrandnames;
    component.item.age = itemMockData.age;
    component.item.gender = itemMockData.gender;
    component.item.sizeShape = itemMockData.sizeShape;
    component.item.color = itemMockData.color;
    component.item.flavor = itemMockData.flavor;
    component.item.fragrance = itemMockData.fragrance;
    component.item.sterileNonsterile = itemMockData.sterileNonsterile;
    component.item.hazardCode = itemMockData.hazardCode;
    component.item.latexCode = itemMockData.latexCode;
    component.item.disposableReusable = itemMockData.disposableReusable;
    component.item.diameter = itemMockData.diameter;
    component.item.volume = itemMockData.volume;
    component.item.weight = itemMockData.weight;
    component.item.lengthWidthHeight = itemMockData.lengthWidthHeight;
    component.item.lengthWidthHeight2 = itemMockData.lengthWidthHeight2;
    component.item.productProperties = itemMockData.productProperties;
    component.item.locations = itemMockData.locations;
    component.item.miscellaneous = itemMockData.miscellaneous;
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
        DescriptiveAttributesComponent,
        LcExpandCollapseComponent,
        LcTextInputComponent,
        StringListComponent,
        StringListBuilderComponent,
        LcSelectInputComponent],
      providers: [
        NgForm,
        ItemService,
        LoggerService,
        LoaderService,
        UtilService,
        CurrencyPipe,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: DropDownListsApiService, useClass: DropDownListsApiServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        ItemUpdateService,
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DescriptiveAttributesComponent);
    component = fixture.componentInstance;
    component.item = new Item();
    component.isReadOnly = false;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have form fields', () => {
    expect(getElementById('productComposition')).toBeTruthy();
    expect(getElementById('trademarkBrandnames')).toBeTruthy();
    expect(getElementById('age')).toBeTruthy();
    expect(getElementById('gender')).toBeTruthy();
    expect(getElementById('sizeShape')).toBeTruthy();
    expect(getElementById('color')).toBeTruthy();
    expect(getElementById('flavor')).toBeTruthy();
    expect(getElementById('fragrance')).toBeTruthy();
    expect(getElementById('sterileNonsterile')).toBeTruthy();
    expect(getElementById('hazardCode')).toBeTruthy();
    expect(getElementById('latexCode')).toBeTruthy();
    expect(getElementById('disposableReusable')).toBeTruthy();
    expect(getElementById('diameter')).toBeTruthy();
    expect(getElementById('volume')).toBeTruthy();
    expect(getElementById('weight')).toBeTruthy();
    expect(getElementById('primarylengthWidthHeight')).toBeTruthy();
    expect(getElementById('secondarylengthWidthHeight')).toBeTruthy();
    expect(getElementById('productProperties')).toBeTruthy();
    expect(getElementById('locations')).toBeTruthy();
    expect(getElementById('miscellaneous')).toBeTruthy();
  });

  it('should display read only fields with values', () => {
    component.isReadOnly = true;
    fixture.detectChanges();
    itemData();

    expect(getElementById('productComposition-readOnly').textContent).toContain(itemMockData.productComposition);
    expect(getElementById('trademarkBrandnames-readOnly').textContent).toContain(itemMockData.trademarkBrandnames);
    expect(getElementById('age-readOnly').textContent).toContain(itemMockData.age);
    expect(getElementById('gender-readOnly').textContent).toContain(itemMockData.gender);
    expect(getElementById('sizeShape-readOnly').textContent).toContain(itemMockData.sizeShape);
    expect(getElementById('color-readOnly').textContent).toContain(itemMockData.color);
    expect(getElementById('flavor-readOnly').textContent).toContain(itemMockData.flavor);
    expect(getElementById('fragrance-readOnly').textContent).toContain(itemMockData.fragrance);
    expect(getElementById('sterileNonsterile-readOnly').textContent).toContain(itemMockData.sterileNonsterile);
    expect(getElementById('hazardCode-readOnly').textContent).toContain(itemMockData.hazardCode);
    expect(getElementById('latexCode-readOnly').textContent).toContain(itemMockData.latexCode);
    expect(getElementById('disposableReusable-readOnly').textContent).toContain(itemMockData.disposableReusable);
    expect(getElementById('diameter-readOnly').textContent).toContain(itemMockData.diameter);
    expect(getElementById('volume-readOnly').textContent).toContain(itemMockData.volume);
    expect(getElementById('weight-readOnly').textContent).toContain(itemMockData.weight);
    expect(getElementById('lengthWidthHeight-readOnly').textContent).toContain(itemMockData.lengthWidthHeight);
    expect(getElementById('lengthWidthHeight2-readOnly').textContent).toContain(itemMockData.lengthWidthHeight2);
    expect(getElementById('productProperties-readOnly').textContent).toContain(itemMockData.productProperties);
    expect(getElementById('locations-readOnly').textContent).toContain(itemMockData.locations);
    expect(getElementById('miscellaneous-readOnly').textContent).toContain(itemMockData.miscellaneous);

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
