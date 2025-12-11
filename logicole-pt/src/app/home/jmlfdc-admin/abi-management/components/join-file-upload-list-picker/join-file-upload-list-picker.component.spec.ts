import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {JoinFileUploadListPickerComponent} from './join-file-upload-list-picker.component';
import {LcAttachmentsComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FileManagerService} from '../../../../../services/file-manager.service';
import {FileManagerServiceMock} from '../../../../../services/file-manager.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AttachmentFilterPipe} from '../../../../../common-components/file-management/lc-attachments/lc-attachment-filter.pipe';
import {SectionFilterPipe} from '../../../../../common-components/file-management/lc-attachments/lc-section-filter.pipe';
import {UtilService} from '../../../../../services/util.service';
import {CurrencyPipe} from '@angular/common';
import {NgxUploaderModule} from 'ngx-uploader';

describe('JoinFileUploadListPickerComponent', () => {
  let component: JoinFileUploadListPickerComponent;
  let fixture: ComponentFixture<JoinFileUploadListPickerComponent>;
  let logger: LoggerService;


  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxUploaderModule,
        PipesModule.forRoot()
      ],
      declarations: [
        JoinFileUploadListPickerComponent,
        LcAttachmentsComponent,
        AttachmentFilterPipe,
        SectionFilterPipe
      ],
      providers: [
        LoggerService, UtilService, CurrencyPipe,
        {provide: FileManagerService, useClass: FileManagerServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(JoinFileUploadListPickerComponent);
    component = fixture.componentInstance;
    component.fulId = 'test';
    component.fulLabel = 'test';
    component.fulDestinationModel = {recordIdentifier: 'A', test: ['one']};
    component.fulPropertyName = 'test';
    component.fulSourceModelList = [{recordIdentifier: 'A', test: ['one']}, {recordIdentifier: 'B', test: ['two']}];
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
