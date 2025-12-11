import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {ManageDownloadsUtilityComponent} from './manage-downloads-utility.component';
import {LoggerService} from '@lc-logger-service';
import {LcDataWrapperComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {of} from 'rxjs';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {AbiRecordNavigationService} from '../../../services/abi-record-navigation.service';
import {AbiStagingManagementApiService} from '../../../services/abi-staging-management-api.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {AbiStagingManagementApiServiceMock} from '../../../services/abi-staging-management-api.service.mock';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('ManageDownloadsUtilityComponent', () => {
  let component: ManageDownloadsUtilityComponent;
  let fixture: ComponentFixture<ManageDownloadsUtilityComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxBootstrapModule.forRoot(),
        PipesModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        ManageDownloadsUtilityComponent,
        LcDataWrapperComponent
      ],
      providers: [
        {provide: AbiStagingManagementApiService, useClass: AbiStagingManagementApiServiceMock},
        AbiRecordNavigationService, LoggerService,
        {provide: NotificationService, useClass: NotificationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);

    const abiStagingManagementService = TestBed.inject(AbiStagingManagementApiService);
    const testFile = {
      fileType: 'test',
      filename: 'testname',
      fileDate: new Date(),
      fileSize: 1000
    };
    spyOn(abiStagingManagementService, 'getDownloadFiles').and.returnValue(of([testFile]));
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ManageDownloadsUtilityComponent);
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
