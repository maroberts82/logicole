import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {SubcustodianViewComponent} from './subcustodian-view.component';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {CommonComponentsModule} from '@lc-common-components';
import {DirectivesModule} from '../../../../../directives/directives.module';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {NotificationService} from '@lc-services/*';
import {CustodianApiService} from '../../services/custodian-api.service';
import {CustodianApiServiceMock} from '../../services/custodian-api.service.mock';
import {CustodianService} from '../../services/custodian.service';
import {CustodianServiceMock} from '../../services/custodian.service.mock';

describe('SubcustodianViewComponent', () => {
  let component: SubcustodianViewComponent;
  let fixture: ComponentFixture<SubcustodianViewComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule,
        DirectivesModule
      ],
      declarations: [
        SubcustodianViewComponent
      ],
      providers: [
        LoggerService,
        {provide: CustodianApiService, useClass: CustodianApiServiceMock},
        {provide: CustodianService, useClass: CustodianServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SubcustodianViewComponent);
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
