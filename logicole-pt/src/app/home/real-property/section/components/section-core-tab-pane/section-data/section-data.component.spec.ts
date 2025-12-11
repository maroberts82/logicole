import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {SectionDataComponent} from './section-data.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {SectionApiService} from '../../../../services/section-api.service';
import {SectionApiServiceMock} from '../../../../services/section-api.service.mock';
import {SectionService} from '../../../../services/section.service';
import {SectionServiceMock} from '../../../../services/section.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {NotificationService} from '../../../../../../services/core';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '../../../../../../accessibility';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {DatePipe} from '@angular/common';
import {SectionsLookupService} from '../../../../services/sections-lookup.service';
import {SectionsLookupServiceMock} from '../../../../services/sections-lookup.service.mock';

describe('SectionDataComponent', () => {
  let component: SectionDataComponent;
  let fixture: ComponentFixture<SectionDataComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NavigationTestModule.forRoot(),
        ToastrModule.forRoot(),
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
      ],
      declarations: [
        SectionDataComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService,
        DatePipe,
        {provide: SectionsLookupService, useClass: SectionsLookupServiceMock},
        {provide: SectionApiService, useClass: SectionApiServiceMock},
        {provide: SectionService, useClass: SectionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SectionDataComponent);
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
