import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {FileUploadListComponent} from './file-upload-list.component';
import {LcAttachmentsComponent, LcButtonComponent, LcReadonlyLabelValueComponent, LcSortByComponent, LcTextInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FileManagerService} from '../../../../../services/file-manager.service';
import {FileManagerServiceMock} from '../../../../../services/file-manager.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {SectionFilterPipe} from '../../../../../common-components/file-management/lc-attachments/lc-section-filter.pipe';
import {AttachmentFilterPipe} from '../../../../../common-components/file-management/lc-attachments/lc-attachment-filter.pipe';
import {NotificationService, ProfileApiService} from '@lc-services/*';
import {ProfileApiServiceMock} from '../../../../../services/core/profile-api.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {NgxUploaderModule} from 'ngx-uploader';

describe('FileUploadListComponent', () => {
  let component: FileUploadListComponent;
  let fixture: ComponentFixture<FileUploadListComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule,
        NgxUploaderModule,
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        FileUploadListComponent,
        LcAttachmentsComponent,
        LcButtonComponent,
        LcReadonlyLabelValueComponent,
        LcTextInputComponent,
        LcSortByComponent,
        AttachmentFilterPipe,
        SectionFilterPipe
      ],
      providers: [
        LoggerService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: ProfileApiService, useClass: ProfileApiServiceMock},
        {provide: FileManagerService, useClass: FileManagerServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FileUploadListComponent);
    component = fixture.componentInstance;
    component.fulModel = [];
    component.fulId = 'test';
    component.fulLabel = 'test';
    fixture.detectChanges();
  });

  it('should create', waitForAsync(() => {
    expect(component).toBeTruthy();
  }));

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
