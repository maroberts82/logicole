import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {ManageSiteRecordLinkageComponent} from './manage-site-record-linkage.component';
import {LcButtonComponent, LcDataWrapperComponent, LcSelectInputComponent, LcTextInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AbiToSiteRecordLinkManagerApiService} from '../../services/abi-to-site-record-link-manager-api.service';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AuthenticationService, NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {AuthenticationServiceMock} from '../../../../../services/core/authentication.service.mock';
import {AbiToSiteRecordLinkManagerApiServiceMock} from '../../services/abi-to-site-record-link-manager-api.service.mock';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('ManageSiteRecordLinkageComponent', () => {
  let component: ManageSiteRecordLinkageComponent;
  let fixture: ComponentFixture<ManageSiteRecordLinkageComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        NgxBootstrapModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        ManageSiteRecordLinkageComponent,
        LcSelectInputComponent,
        LcTextInputComponent,
        LcButtonComponent,
        LcDataWrapperComponent
      ],
      providers: [
        LoggerService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: AbiToSiteRecordLinkManagerApiService, useClass: AbiToSiteRecordLinkManagerApiServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ManageSiteRecordLinkageComponent);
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
