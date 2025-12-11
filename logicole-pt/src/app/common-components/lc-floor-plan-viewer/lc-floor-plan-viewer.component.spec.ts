import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcFloorPlanViewerComponent} from './lc-floor-plan-viewer.component';
import {LoggerService, NotificationService} from '@lc-services/*';
import {FormsModule} from '@angular/forms';
import {PipesModule} from 'app/pipes/pipes.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {HttpClientModule} from '@angular/common/http';
import {NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {ServicesModule} from 'app/services/services.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FileManagerServiceMock} from 'app/services/file-manager.service.mock';
import {NotificationServiceMock} from 'app/services/core/notification.service.mock';
import {FileManagerService} from 'app/services/file-manager.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('LcFloorPlanViewerComponent', () => {
  let component: LcFloorPlanViewerComponent;
  let fixture: ComponentFixture<LcFloorPlanViewerComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        BrowserAnimationsModule,
        HttpClientModule,
        NavigationTestModule.forRoot(),
        ToastrModule.forRoot(),
        ServicesModule.forRoot(),
      ],
      declarations: [LcFloorPlanViewerComponent],
      providers: [
        LoggerService,
        {provide: FileManagerService, useClass: FileManagerServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcFloorPlanViewerComponent);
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
