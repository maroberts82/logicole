import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {JoinProductDocumentationListPickerComponent} from './join-product-documentation-list-picker.component';
import {LoggerService} from '@lc-logger-service';
import {LcAttachmentsComponent, LcButtonComponent, LcTextInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FileManagerService} from '../../../../../services/file-manager.service';
import {FileManagerServiceMock} from '../../../../../services/file-manager.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AttachmentFilterPipe} from '../../../../../common-components/file-management/lc-attachments/lc-attachment-filter.pipe';
import {SectionFilterPipe} from '../../../../../common-components/file-management/lc-attachments/lc-section-filter.pipe';
import {UtilService} from '../../../../../services/util.service';
import {CurrencyPipe} from '@angular/common';
import {NgxUploaderModule} from 'ngx-uploader';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {DropDownListsApiServiceMock} from '../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service.mock';
import {DropDownListsApiService} from '../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service';

describe('JoinProductDocumentationListPickerComponent', () => {
  let component: JoinProductDocumentationListPickerComponent;
  let fixture: ComponentFixture<JoinProductDocumentationListPickerComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxUploaderModule,
        NgxBootstrapModule.forRoot(),
        PipesModule.forRoot()
      ],
      declarations: [
        JoinProductDocumentationListPickerComponent,
        LcAttachmentsComponent,
        LcTextInputComponent,
        LcButtonComponent,
        AttachmentFilterPipe,
        SectionFilterPipe
      ],
      providers: [
        LoggerService, UtilService, CurrencyPipe,
        {provide: DropDownListsApiService, useClass: DropDownListsApiServiceMock},
        {provide: FileManagerService, useClass: FileManagerServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(JoinProductDocumentationListPickerComponent);
    component = fixture.componentInstance;
    component.pdlpId = 'test';
    component.pdlpLabel = 'test';
    component.pdlpDestinationModel = {recordIdentifier: 'A', test: ['one']};
    component.pdlpPropertyName = 'test';
    component.pdlpSourceModelList = [{recordIdentifier: 'A', test: ['one']}, {recordIdentifier: 'B', test: ['two']}];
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
