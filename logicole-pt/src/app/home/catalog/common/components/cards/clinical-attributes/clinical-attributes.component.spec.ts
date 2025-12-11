import {CurrencyPipe} from '@angular/common';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {FormsModule, NgForm} from '@angular/forms';
import {LcTextAreaInputComponent, LcTextInputComponent} from '@lc-common-components';
import {LcExpandCollapseComponent} from 'app/common-components/lc-expand-collapse/lc-expand-collapse.component';
import {LcSwitchComponent} from 'app/common-components/lc-switch/lc-switch.component';
import {Item} from 'app/home/catalog/models/item.model';
import {AuthenticationService} from 'app/services/core/authentication.service';
import {AuthenticationServiceMock} from 'app/services/core/authentication.service.mock';
import {LoaderService} from 'app/services/loader.service';
import {LoggerService} from 'app/services/logger/logger.service';
import {UtilService} from 'app/services/util.service';

import {ClinicalAttributesComponent} from './clinical-attributes.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {LoginService, NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {ItemService} from '../../../../item-management/services/item.service';
import {ItemServiceMock} from '../../../../item-management/services/item.service.mock';
import {ItemUpdateService} from '../../../../item-management/services/item-update.service';
import {LoginServiceMock} from '../../../../../../services/core/login.service.mock';

const itemMockData = {
  ehrIndicator: 'Yes',
  implant: 'Yes',
  chargeableIndicator: 'Yes',
  clinicalDescription: 'Clinical Description Value',
  hcpcsCode: 'hcpcs Code Value',
  hcpcsDescription: 'hcpcs Description Value'
};

describe('ClinicalAttributesComponent', () => {
  let component: ClinicalAttributesComponent;
  let fixture: ComponentFixture<ClinicalAttributesComponent>;
  let logger: LoggerService;

  function getElementById(id) {
    return fixture.debugElement.nativeElement.querySelector(`#${id}`);
  }

  function itemData() {
    component.item.ehrIndicator = itemMockData.ehrIndicator;
    component.item.implant = itemMockData.implant;
    component.item.chargeableIndicator = itemMockData.chargeableIndicator;
    component.item.clinicalDescription = itemMockData.clinicalDescription;
    component.item.hcpcsCode = itemMockData.hcpcsCode;
    component.item.hcpcsDescription = itemMockData.hcpcsDescription;
    fixture.detectChanges();
  }

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        HttpClientTestingModule
      ],
      declarations: [
        ClinicalAttributesComponent,
        LcExpandCollapseComponent,
        LcTextInputComponent,
        LcTextAreaInputComponent,
        LcSwitchComponent],
      providers: [
        NgForm,
        LoggerService,
        LoaderService,
        UtilService,
        CurrencyPipe,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: ItemService, useClass: ItemServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        ItemUpdateService,
      ],

      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ClinicalAttributesComponent);
    component = fixture.componentInstance;
    component.item = new Item();
    component.isReadOnly = false;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have form fields', () => {
    expect(getElementById('ehrFlag')).toBeTruthy();
    expect(getElementById('implant')).toBeTruthy();
    expect(getElementById('chargeableFlag')).toBeTruthy();
    expect(getElementById('clinicalDescription')).toBeTruthy();
    expect(getElementById('hcpcsCode')).toBeTruthy();
    expect(getElementById('hcpcsDescription')).toBeTruthy();
  });

  it('should display read only fields with values', () => {
    component.isReadOnly = true;
    itemData();
    fixture.detectChanges();

    // expect(getElementById('ehrIndicator-readOnly').textContent).toContain(itemMockData.ehrIndicator);
    // expect(getElementById('implant-readOnly').textContent).toContain(itemMockData.implant);
    // expect(getElementById('chargeableIndicator-readOnly').textContent).toContain(itemMockData.chargeableIndicator);
    expect(getElementById('clinicalDescription-readOnly').textContent).toContain(itemMockData.clinicalDescription);
    expect(getElementById('hcpcsCode-readOnly').textContent).toContain(itemMockData.hcpcsCode);
    expect(getElementById('hcpcsDescription-readOnly').textContent).toContain(itemMockData.hcpcsDescription);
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
