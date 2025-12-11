import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {SectionCoreTabPaneComponent} from './section-core-tab-pane.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '../../../../../accessibility';
import {NotificationService, StateNavigationService} from '../../../../../services/core';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {ArraySortPipePipe} from '../../../../../pipes/array-sort-pipe.pipe';
import {StringArrayCaseInsensitiveSortPipe} from '../../../../../pipes/string-array-case-insensitive-sort.pipe';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {SectionService} from '../../../services/section.service';
import {SectionServiceMock} from '../../../services/section.service.mock';
import {SectionApiService} from '../../../services/section-api.service';
import {SectionApiServiceMock} from '../../../services/section-api.service.mock';

describe('SectionCoreTabPaneComponent', () => {
  let component: SectionCoreTabPaneComponent;
  let fixture: ComponentFixture<SectionCoreTabPaneComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule],
      declarations: [SectionCoreTabPaneComponent],
      providers: [
        ArraySortPipePipe, LoggerService, StringArrayCaseInsensitiveSortPipe,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: SectionApiService, useClass: SectionApiServiceMock},
        {provide: SectionService, useClass: SectionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SectionCoreTabPaneComponent);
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
