import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {FormsModule} from '@angular/forms';
import {PipesModule} from 'app/pipes/pipes.module';
import {LcButtonComponent, LcDataWrapperComponent, LcSingleAttachmentComponent} from '@lc-common-components';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {StateNavigationServiceMock} from 'app/services/state-navigation.service.mock';
import {FloorPlanApiService} from '../../../../../services/floor-plan-api.service';
import {FloorPlanApiServiceMock} from '../../../../../services/floor-plan-api.service.mock';
import {DrawingBulkUploadComponent} from './drawing-bulk-upload.component';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {NgxUploaderModule} from 'ngx-uploader';
import {DrawingService} from '../../../services/drawing.service';
import {DrawingServiceMock} from '../../../services/drawing.service.mock';

describe('DrawingBulkUploadComponent', () => {
  let component: DrawingBulkUploadComponent;
  let fixture: ComponentFixture<DrawingBulkUploadComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BrowserAnimationsModule,
        FormsModule,
        NgxBootstrapModule.forRoot(),
        NgxUploaderModule,
        PipesModule.forRoot()
      ],
      declarations: [
        DrawingBulkUploadComponent,
        LcButtonComponent,
        LcDataWrapperComponent,
        LcSingleAttachmentComponent
      ],
      providers: [
        LoggerService,
        {provide: DrawingService, useClass: DrawingServiceMock},
        {provide: FloorPlanApiService, useClass: FloorPlanApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DrawingBulkUploadComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      a11yTests(fixture.nativeElement)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });

});
