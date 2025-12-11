import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {ManageUploadsUtilityComponent} from './manage-uploads-utility.component';
import {LoggerService} from '@lc-logger-service';
import {LcDataWrapperComponent, LcFileUploadComponent, LcMessageBoxComponent, LcSelectInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {FileManagerService} from '../../../../../../services/file-manager.service';
import {FileManagerServiceMock} from '../../../../../../services/file-manager.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {NgFileDropDirective, NgFileSelectDirective} from 'ngx-uploader';
import {AbiFileManagerApiService} from '../../../services/abi-file-manager-api.service';
import {AbiTaskHistoryManagerApiService} from '../../../services/abi-task-history-manager-api.service';
import {AbiTaskHistoryManagerApiServiceMock} from '../../../services/abi-task-history-manager-api.service.mock';
import {AbiFileManagerApiServiceMock} from '../../../services/abi-file-manager-api.service.mock';
import {AuthenticationService, NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {AuthenticationServiceMock} from '../../../../../../services/core/authentication.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('ManageUploadsUtilityComponent', () => {
  let component: ManageUploadsUtilityComponent;
  let fixture: ComponentFixture<ManageUploadsUtilityComponent>;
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
        ManageUploadsUtilityComponent,
        LcSelectInputComponent,
        LcFileUploadComponent,
        LcDataWrapperComponent,
        LcMessageBoxComponent,
        NgFileDropDirective,
        NgFileSelectDirective,
      ],
      providers: [
        LoggerService,
        {provide: AbiFileManagerApiService, useClass: AbiFileManagerApiServiceMock},
        {provide: AbiTaskHistoryManagerApiService, useClass: AbiTaskHistoryManagerApiServiceMock},
        {provide: FileManagerService, useClass: FileManagerServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ManageUploadsUtilityComponent);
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
