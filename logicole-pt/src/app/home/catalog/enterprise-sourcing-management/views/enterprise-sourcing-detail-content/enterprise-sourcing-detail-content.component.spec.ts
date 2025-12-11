import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {CommonComponentsModule} from '@lc-common-components';
import {HttpTestModule} from '@lc-test-modules';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {EnterpriseSourcingDetailContentComponent} from './enterprise-sourcing-detail-content.component';
import {CurrencyPipe} from '@angular/common';
import {DirectivesModule} from '../../../../../directives/directives.module';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {LoginService} from '@lc-services/*';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('EnterpriseSourcingDetailContentComponent', () => {
  let component: EnterpriseSourcingDetailContentComponent;
  let fixture: ComponentFixture<EnterpriseSourcingDetailContentComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        HttpTestModule.forRoot(),
        FormsModule,
        DirectivesModule
      ],
      declarations: [ EnterpriseSourcingDetailContentComponent ],
      providers: [
        LoggerService, CurrencyPipe,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(EnterpriseSourcingDetailContentComponent);
    component = fixture.componentInstance;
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
