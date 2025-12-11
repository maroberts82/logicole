import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LoggerService} from '@lc-logger-service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AssemblageNewComponent} from './assemblage-new.component';
import {AssemblageService} from '../../services/assemblage.service';
import {AssemblageServiceMock} from '../../services/assemblage.service.mock';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('AssemblageNewComponent', () => {
  let component: AssemblageNewComponent;
  let fixture: ComponentFixture<AssemblageNewComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      declarations: [AssemblageNewComponent],
      providers: [
        LoggerService,
        {provide: AssemblageService, useClass: AssemblageServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AssemblageNewComponent);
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
